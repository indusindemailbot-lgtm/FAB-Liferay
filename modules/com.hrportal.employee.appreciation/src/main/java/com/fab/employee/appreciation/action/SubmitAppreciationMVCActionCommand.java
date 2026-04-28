package com.fab.employee.appreciation.action;

import com.fab.employee.appreciation.constants.AppreciationPortletKeys;
import com.fab.employee.appreciation.service.DbLookupService;
import com.fab.employee.appreciation.service.EmailHelper;
import com.fab.employee.appreciation.service.JournalHelper;

import com.liferay.portal.kernel.repository.model.Folder;
import com.liferay.document.library.kernel.service.DLAppLocalService;
import com.liferay.journal.model.JournalArticle;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCActionCommand;
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.service.ServiceContextFactory;
import com.liferay.portal.kernel.servlet.SessionErrors;
import com.liferay.portal.kernel.servlet.SessionMessages;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.upload.UploadPortletRequest;
import com.liferay.portal.kernel.util.HttpUtil;
import com.liferay.portal.kernel.util.MimeTypesUtil;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.kernel.workflow.WorkflowException;
import com.liferay.portal.kernel.workflow.WorkflowInstanceManagerUtil;

import java.io.File;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import javax.portlet.ActionRequest;
import javax.portlet.ActionResponse;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * SubmitAppreciationMVCActionCommand
 * - Saves (optional) attachments to DM
 * - Creates DRAFT JournalArticle with all fields (incl. attachment URLs/IDs)
 * - Starts workflow (same as before)
 */
@Component(
    immediate = true,
    property = {
        "javax.portlet.name=" + AppreciationPortletKeys.EMPLOYEE_APPRECIATION,
        "mvc.command.name=/appreciation/submit"
    },
    service = MVCActionCommand.class
)
public class SubmitAppreciationMVCActionCommand implements MVCActionCommand {

    private static final Log _log = LogFactoryUtil.getLog(SubmitAppreciationMVCActionCommand.class);

    @Reference private DbLookupService _db;
    @Reference private EmailHelper _email; // used by listener
    @Reference private JournalHelper _journal; 
    @Reference private DLAppLocalService _dlAppLocalService;

    @Override
    public boolean processAction(ActionRequest actionRequest, ActionResponse actionResponse) {

        long t0 = System.currentTimeMillis();
        _log.info("==> /appreciation/submit: action START");

        try {
            final ThemeDisplay themeDisplay = (ThemeDisplay) actionRequest.getAttribute(WebKeys.THEME_DISPLAY);
            final long userId = themeDisplay.getUserId();

            // NEW: capture submitter screen name (null-safe)
            String submitterScreenName = "";
            try {
                if (themeDisplay.getUser() != null) {
                    submitterScreenName = themeDisplay.getUser().getScreenName();
                }
            } catch (Exception e) {
                _log.warn("Could not resolve submitter screen name", e);
            }

            // --- Dump params (helpful while stabilizing)
            try {
                java.util.Enumeration<String> en = actionRequest.getParameterNames();
                while (en.hasMoreElements()) {
                    String name = en.nextElement();
                    String[] vals = actionRequest.getParameterValues(name);
                    _log.info("[PARAM] " + name + " = " + java.util.Arrays.toString(vals));
                }
            } catch (Throwable t) {
                _log.warn("Could not dump params", t);
            }

            // --- Form fields
            final String employeeId   = ParamUtil.getString(actionRequest, "employeeId");
            final String employeeName = ParamUtil.getString(actionRequest, "employeeName");
            final String message      = ParamUtil.getString(actionRequest, "message");
            final String fromName     = ParamUtil.getString(actionRequest, "fromName");
            final String designation  = ParamUtil.getString(actionRequest, "designation"); // auto-filled in UI

            // --- Validation
            if (Validator.isNull(employeeId) || Validator.isNull(employeeName)
                || Validator.isNull(message) || Validator.isNull(fromName)) {
                SessionErrors.add(actionRequest, "appreciationError");
                actionRequest.setAttribute("appreciationErrorMessage", "Please fill all required fields.");
                return true;
            }

            // --- DB lookup (email + manager)
            _log.info("Looking up employee in DB: " + employeeId);
            Optional<DbLookupService.EmployeeRecord> empOpt = _db.findEmployeeById(employeeId);
            if (!empOpt.isPresent()) {
                SessionErrors.add(actionRequest, "appreciationError");
                actionRequest.setAttribute("appreciationErrorMessage", "Employee not found for ID: " + employeeId);
                return true;
            }
            DbLookupService.EmployeeRecord emp = empOpt.get();
            if (Validator.isNull(emp.email)) {
                SessionErrors.add(actionRequest, "appreciationError");
                actionRequest.setAttribute("appreciationErrorMessage", "Employee has no email on record.");
                return true;
            }

            // --- ServiceContext (+ draft action)
            ServiceContext sc = ServiceContextFactory.getInstance(actionRequest);
            sc.setWorkflowAction(WorkflowConstants.ACTION_SAVE_DRAFT);

            // --- (A) Ensure DM folder exists (DLAppLocalService layer)
            final long groupId = sc.getScopeGroupId();
            final long repositoryId = groupId; // site repository
            final long parentFolderId = 0L;

            Folder folder;
            try {
                folder = _dlAppLocalService.getFolder(repositoryId, parentFolderId, AppreciationPortletKeys.DM_ATTACHMENTS_FOLDER_NAME);
                _log.info("Found existing DM folder '" + AppreciationPortletKeys.DM_ATTACHMENTS_FOLDER_NAME + "' (folderId=" + folder.getFolderId() + ")");
            } catch (Exception nf) {
                folder = _dlAppLocalService.addFolder(
                    designation, userId, repositoryId, parentFolderId,
                    AppreciationPortletKeys.DM_ATTACHMENTS_FOLDER_NAME,
                    "Auto-created folder for appreciation attachments", sc
                );
                _log.info("Created DM folder '" + AppreciationPortletKeys.DM_ATTACHMENTS_FOLDER_NAME + "' (folderId=" + folder.getFolderId() + ")");
            }
            final long folderId = folder.getFolderId();

            // --- (B) Read uploads and persist to DM
            UploadPortletRequest upr = PortalUtil.getUploadPortletRequest(actionRequest);

            // Our input names in JSP: attachment1, attachment2 (second optional)
            Attachment a1 = saveIfPresent(upr, "attachment1", userId, repositoryId, folderId, sc);
            Attachment a2 = saveIfPresent(upr, "attachment2", userId, repositoryId, folderId, sc);

            _log.info(String.format("[FORM] employeeId='%s', employeeName='%s', designation='%s', fromName='%s', message.len=%d, uploadedFile1='%s', uploadedFile2='%s'",
                employeeId, employeeName, designation, fromName, (message != null ? message.length() : -1),
                (a1 != null ? a1.sourceFileName : ""), (a2 != null ? a2.sourceFileName : "")));

            // --- (C) Create DRAFT web content with all fields (including attachment URLs/IDs)
            JournalArticle draftArticle =
                _journal.createCustomerDelightArticle(
                    userId,
                    groupId,
                    AppreciationPortletKeys.JOURNAL_FOLDER_NAME,
                    AppreciationPortletKeys.DDM_STRUCTURE_KEY,
                    AppreciationPortletKeys.DDM_TEMPLATE_KEY,
                    employeeId,
                    employeeName,         // appreciationFor
                    message,
                    fromName,
                    emp.email,
                    emp.managerId,
                    designation,
                    submitterScreenName,  // <<< NEW ARGUMENT
                    // Attachments (null-safe)
                    (a1 != null ? a1.url  : ""),
                    (a1 != null ? a1.title: ""),
                    (a1 != null ? String.valueOf(a1.fileEntryId) : ""),
                    (a2 != null ? a2.url  : ""),
                    (a2 != null ? a2.title: ""),
                    (a2 != null ? String.valueOf(a2.fileEntryId) : ""),
                    sc
                );

            _log.info("Draft article created: articleId=" + draftArticle.getArticleId() + ", id(PK)=" + draftArticle.getId());

            // --- (D) Start workflow (same as earlier approach), but include assetEntry info in workflowContext
            try {
                String workflowDefinitionName = "workflow_appreciation";
                Integer workflowDefinitionVersion = resolveWorkflowDefinitionVersion(sc.getCompanyId(), groupId);
                if (workflowDefinitionVersion == null) workflowDefinitionVersion = 1;

                long articlePK = draftArticle.getId();
                long resourcePrimKey = draftArticle.getResourcePrimKey();

                Map<String, Serializable> workflowContext = new HashMap<>();
                workflowContext.put(WorkflowConstants.CONTEXT_COMPANY_ID, String.valueOf(sc.getCompanyId()));
                workflowContext.put(WorkflowConstants.CONTEXT_GROUP_ID, String.valueOf(groupId));
                workflowContext.put(WorkflowConstants.CONTEXT_ENTRY_CLASS_NAME, JournalArticle.class.getName());
                workflowContext.put(WorkflowConstants.CONTEXT_ENTRY_CLASS_PK, String.valueOf(articlePK));
                workflowContext.put("entryClassPK", String.valueOf(articlePK));
                workflowContext.put("entryClassName", JournalArticle.class.getName());
                workflowContext.put("resourcePrimKey", String.valueOf(resourcePrimKey));
                workflowContext.put("managerScreenName", String.valueOf(emp.managerId));
                workflowContext.put("appreciationEntryType", "CUSTOMER_APPRECIATION");
                workflowContext.put("entryType", "Customer Appreciation entry");

                workflowContext.put("userId", String.valueOf(userId));
                try {
                    String userName = (themeDisplay.getUser() != null) ? themeDisplay.getUser().getFullName() : "";
                    workflowContext.put("userName", (userName != null) ? userName : "");
                } catch (Exception ignore) {
                    workflowContext.put("userName", "");
                }
                try {
                    String entryTitle = "";
                    try {
                        entryTitle = draftArticle.getTitleMap().get(sc.getLocale());
                    } catch (Throwable tt) {
                        entryTitle = draftArticle.getArticleId();
                    }
                    workflowContext.put("entryTitle", (entryTitle != null) ? entryTitle : "");
                } catch (Exception ignore) {
                    workflowContext.put("entryTitle", "");
                }

                // AssetEntry info for preview, unchanged...
                try {
                    com.liferay.asset.kernel.model.AssetEntry assetEntry =
                        com.liferay.asset.kernel.service.AssetEntryLocalServiceUtil.fetchEntry(
                            JournalArticle.class.getName(), resourcePrimKey);

                    if (assetEntry != null) {
                        workflowContext.put("assetEntryId", String.valueOf(assetEntry.getEntryId()));
                        workflowContext.put("assetEntryClassPK", String.valueOf(assetEntry.getClassPK()));
                        workflowContext.put("assetEntryClassName", assetEntry.getClassName());
                        _log.info("Added assetEntry info to workflowContext: assetEntryId=" + assetEntry.getEntryId()
                            + ", classPK=" + assetEntry.getClassPK());
                    } else {
                        _log.warn("No AssetEntry found for JournalArticle resourcePrimKey=" + resourcePrimKey
                            + " — preview icon may not show for some users.");
                    }
                } catch (Throwable t) {
                    _log.warn("Failed to fetch/add AssetEntry info to workflowContext", t);
                }

                ServiceContext scForWorkflow = new ServiceContext();
                scForWorkflow.setCompanyId(sc.getCompanyId());
                scForWorkflow.setScopeGroupId(groupId);
                scForWorkflow.setUserId(userId);
                scForWorkflow.setAddGroupPermissions(true);
                scForWorkflow.setAddGuestPermissions(false);
                workflowContext.put(WorkflowConstants.CONTEXT_SERVICE_CONTEXT, scForWorkflow);

                WorkflowInstanceManagerUtil.startWorkflowInstance(
                    sc.getCompanyId(),
                    groupId,
                    userId,
                    workflowDefinitionName,
                    workflowDefinitionVersion,
                    null,
                    workflowContext
                );

                _log.info("Started workflow '" + workflowDefinitionName + "' v=" + workflowDefinitionVersion +
                    " for resourcePrimKey=" + resourcePrimKey + " (articlePK=" + articlePK + ")");

            } catch (WorkflowException we) {
                _log.error("Failed to start workflow", we);
                SessionErrors.add(actionRequest, "appreciationError");
                actionRequest.setAttribute("appreciationErrorMessage", "Failed to start workflow: " + we.getMessage());
                return true;
            }

            SessionMessages.add(actionRequest, "appreciationSubmitted");
            _log.info("<== /appreciation/submit: action END (ok) in " + (System.currentTimeMillis() - t0) + " ms");
            return true;

        } catch (Exception e) {
            _log.error("Unhandled error in /appreciation/submit", e);
            SessionErrors.add(actionRequest, "appreciationError");
            actionRequest.setAttribute("appreciationErrorMessage", "Unexpected error: " + e.getMessage());
            return true;
        }
    }



    /**
     * Save file if present and return attachment metadata (URL, title, id).
     */
    private Attachment saveIfPresent(
        UploadPortletRequest upr, String inputName,
        long userId, long repositoryId, long folderId,
        ServiceContext sc
    ) {
        try {
            File file = upr.getFile(inputName);
            String sourceFileName = upr.getFileName(inputName);

            if (Validator.isNull(sourceFileName) || file == null || file.length() <= 0) {
                return null;
            }

            String mimeType = MimeTypesUtil.getContentType(file);
            // Keep a readable title but avoid clashes (prefix time)
            String title = System.currentTimeMillis() + "_" + sourceFileName;

            @SuppressWarnings("deprecation")
			FileEntry fe = _dlAppLocalService.addFileEntry(
                userId, repositoryId, folderId,
                sourceFileName, mimeType, title,
                "", "", file, sc
            );

            String encodedTitle = java.net.URLEncoder.encode(fe.getTitle(), java.nio.charset.StandardCharsets.UTF_8.toString());
            String url = "/documents/" + fe.getGroupId() + "/" + fe.getFolderId()
                + "/" + encodedTitle + "/" + fe.getUuid() + "?download=true";

            Attachment a = new Attachment();
            a.fileEntryId = fe.getFileEntryId();
            a.title = fe.getTitle();
            a.url = url;
            a.sourceFileName = sourceFileName;

            _log.info("Saved attachment (" + inputName + ") FE=" + a.fileEntryId + " url=" + a.url);
            return a;

        } catch (Exception ex) {
            _log.warn("Failed to save attachment input '" + inputName + "'", ex);
            return null;
        }
    }

    private static class Attachment {
        long fileEntryId;
        String title;
        String url;
        String sourceFileName;
    }

    private Integer resolveWorkflowDefinitionVersion(long companyId, long groupId) {
        try {
            Class<?> svc = com.liferay.portal.kernel.service.WorkflowDefinitionLinkLocalServiceUtil.class;
            java.lang.reflect.Method fetch = null;
            for (java.lang.reflect.Method m : svc.getMethods()) {
                if ("fetchWorkflowDefinitionLink".equals(m.getName())) {
                    Class<?>[] p = m.getParameterTypes();
                    if (p.length == 3 && p[0] == long.class && p[1] == long.class && p[2] == String.class) {
                        fetch = m; break;
                    }
                }
            }
            if (fetch != null) {
                Object wdl = fetch.invoke(null, companyId, groupId, JournalArticle.class.getName());
                if (wdl != null) {
                    try {
                        java.lang.reflect.Method ver = wdl.getClass().getMethod("getWorkflowDefinitionVersion");
                        Object v = ver.invoke(wdl);
                        if (v instanceof Number) return ((Number) v).intValue();
                        if (v != null) return Integer.valueOf(v.toString());
                    } catch (NoSuchMethodException ignore) {
                        _log.warn("WorkflowDefinitionLink present but getWorkflowDefinitionVersion() not found");
                    }
                } else {
                    _log.info("No WorkflowDefinitionLink found for JournalArticle (companyId=" + companyId + ", groupId=" + groupId + ")");
                }
            } else {
                _log.warn("Could not find fetchWorkflowDefinitionLink(long,long,String) reflectively");
            }
        } catch (Throwable t) {
            _log.warn("Reflection failed while fetching WorkflowDefinitionLink; will fallback", t);
        }
        return 1;
    }
}
