package com.fab.employee.rnrnomination.action;

import com.fab.employee.rnrnomination.constants.RNRNominationPortletKeys;
import com.fab.employee.rnrnomination.service.DbLookupService;
import com.fab.employee.rnrnomination.service.EmailHelper;
import com.fab.employee.rnrnomination.service.JournalHelper;

import com.liferay.journal.model.JournalArticle;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;

import com.liferay.portal.kernel.portlet.bridges.mvc.MVCActionCommand;
import com.liferay.portal.kernel.servlet.SessionErrors;
import com.liferay.portal.kernel.servlet.SessionMessages;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;

import com.liferay.portal.kernel.service.ServiceContextFactory;
import com.liferay.portal.kernel.service.ServiceContext;

import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.kernel.workflow.WorkflowException;
import com.liferay.portal.kernel.workflow.WorkflowInstanceManagerUtil;

import com.liferay.portal.kernel.upload.UploadPortletRequest;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.MimeTypesUtil;

import com.liferay.document.library.kernel.service.DLAppLocalService;
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.repository.model.Folder;
import com.liferay.document.library.kernel.model.DLFolderConstants;

import java.io.File;
import java.io.Serializable;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import javax.portlet.ActionRequest;
import javax.portlet.ActionResponse;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * SubmitNominationMVCActionCommand
 *
 * Accepts optional uploaded employee photo (input logical name 'photoFile'),
 * stores it in Documents & Media folder "RNR Nominations Photos" (creates it if needed)
 * and stores a JSON reference {"groupId":..., "uuid":"..."} into the JournalArticle's photoUrl field.
 *
 * Logging is intentionally verbose to aid debugging.
 */
@Component(
    immediate = true,
    property = {
        "javax.portlet.name=" + RNRNominationPortletKeys.RNR_NOMINATION,
        "mvc.command.name=/rnr/submitNomination"
    },
    service = MVCActionCommand.class
)
public class SubmitNominationMVCActionCommand implements MVCActionCommand {

    private static final Log _log = LogFactoryUtil.getLog(SubmitNominationMVCActionCommand.class);

    @Reference private DbLookupService _db;
    @Reference private EmailHelper _email;      // used later by listener
    @Reference private JournalHelper _journal;
    @Reference private DLAppLocalService _dlAppLocalService;

    private static final String DM_FOLDER_NAME = "RNR Nominations Photos";
    private static final String UPLOAD_FIELD_NAME = "photoFile"; // logical name used in JSP (no namespace here)

    @Override
    public boolean processAction(ActionRequest request, ActionResponse response) {

        _log.info("=== SubmitNominationMVCActionCommand START ===");

        // Log content type to check multipart presence
        try {
            _log.info("[REQUEST] contentType = " + request.getContentType());
        } catch (Throwable t) {
            _log.warn("[REQUEST] could not read request content type", t);
        }

        final String empId          = ParamUtil.getString(request, "employeeId");
        final String empName        = ParamUtil.getString(request, "employeeName");
        final String designation    = ParamUtil.getString(request, "designation");
        final String nominationFor  = ParamUtil.getString(request, "nominationFor");
        final String message        = ParamUtil.getString(request, "message");
        // fallback param: client could pass a JSON-ref or URL
        String photoUrl             = ParamUtil.getString(request, "photoUrl");

        final ThemeDisplay themeDisplay = (ThemeDisplay) request.getAttribute(WebKeys.THEME_DISPLAY);
        final long userId = (themeDisplay != null) ? themeDisplay.getUserId() : 0L;

        // NEW: capture submitter screen name (null-safe)
        String submitterScreenName = "";
        try {
            if (themeDisplay != null && themeDisplay.getUser() != null) {
                submitterScreenName = themeDisplay.getUser().getScreenName();
            }
        } catch (Exception e) {
            _log.warn("[SUBMITTER] Could not resolve submitter screen name", e);
        }

        _log.info(String.format("[FORM] empId=%s, empName=%s, designation=%s, nominationFor=%s, userId=%d, submitterScreenName=%s",
                empId, empName, designation, nominationFor, userId, submitterScreenName));

        // Validation
        if (Validator.isNull(empId) || Validator.isNull(empName)
                || Validator.isNull(designation) || Validator.isNull(nominationFor)
                || Validator.isNull(message)) {

            _log.warn("[VALIDATION] Missing required fields. empId=" + empId + ", empName present? " + (empName != null));
            SessionErrors.add(request, "rnr-submit-error");
            request.setAttribute("error", "Please fill all required fields.");
            _log.info("=== SubmitNominationMVCActionCommand END (validation fail) ===");
            return true;
        }

        try {
            Optional<DbLookupService.EmployeeRecord> empOpt = _db.findEmployeeById(empId);
            if (!empOpt.isPresent()) {
                _log.warn("[DB] Employee not found for ID: " + empId);
                SessionErrors.add(request, "rnr-submit-error");
                request.setAttribute("error", "Employee not found for ID: " + empId);
                _log.info("=== SubmitNominationMVCActionCommand END (employee not found) ===");
                return true;
            }

            DbLookupService.EmployeeRecord emp = empOpt.get();
            String employeeEmail = emp.email;
            String managerId = emp.managerId;
            _log.info(String.format("[DB] Found employee -> id=%s, name=%s, designation=%s, email=%s, managerId=%s",
                    emp.id, emp.name, emp.designation, (employeeEmail != null ? "[present]" : "[missing]"), managerId));

            if (Validator.isNull(employeeEmail)) {
                _log.warn("[DB] Employee email missing for id=" + empId);
                SessionErrors.add(request, "rnr-submit-error");
                request.setAttribute("error", "No email found for the selected employee.");
                _log.info("=== SubmitNominationMVCActionCommand END (missing email) ===");
                return true;
            }

            // ServiceContext for article creation (original style) + permissions
            ServiceContext sc = ServiceContextFactory.getInstance(request);
            sc.setWorkflowAction(WorkflowConstants.ACTION_SAVE_DRAFT);

            // NEW: Ensure Site Members and Guests get default perms (incl. VIEW) per portal config
            sc.setAddGroupPermissions(true);
            sc.setAddGuestPermissions(true);

            try {
                _log.info(String.format("[SERVICECONTEXT] companyId=%d, groupId=%d, userId=%d, locale=%s",
                        sc.getCompanyId(), sc.getScopeGroupId(), sc.getUserId(), sc.getLocale()));
            } catch (Throwable t) {
                _log.warn("[SERVICECONTEXT] unable to log some ServiceContext details", t);
            }

            // --- handle file upload through same technique as your appreciation module ---
            try {
                UploadPortletRequest upr = PortalUtil.getUploadPortletRequest(request);
                if (upr == null) {
                    _log.warn("[UPLOAD] PortalUtil.getUploadPortletRequest returned null -> form might not be multipart or upload performed via AJAX without FormData");
                } else {
                    _log.info("[UPLOAD] UploadPortletRequest obtained");

                    Attachment at = saveIfPresent(upr, UPLOAD_FIELD_NAME, userId, sc.getScopeGroupId(), sc, empId);

                    if (at != null) {
                        // Build the compact JSON reference {"groupId":..., "uuid":"..."} as you described earlier
                        String jsonRef = String.format("{\"groupId\":%d,\"uuid\":\"%s\"}", at.groupId, at.uuid);
                        photoUrl = jsonRef;
                        _log.info("[UPLOAD] Storing photo reference into article photoUrl: " + jsonRef);
                    } else {
                        _log.info("[UPLOAD] No file uploaded or file save failed; using fallback photoUrl param (if any)");
                    }
                }
            } catch (Throwable t) {
                _log.error("[UPLOAD] Unexpected error while processing upload - continuing without photo", t);
            }

            // --- Create JournalArticle (draft) ---
            String folderName = "RNR Nominations";
            String ddmStructureKey = "44815"; // replace if needed
            String ddmTemplateKey  = "";

            _log.info("[JOURNAL] createRnrNominationArticle START (emp=" + empId + ")");
            JournalArticle draftArticle = null;
            try {
                draftArticle = _journal.createRnrNominationArticle(
                        userId,
                        sc.getScopeGroupId(),
                        folderName,
                        ddmStructureKey,
                        ddmTemplateKey,
                        empId,
                        empName,
                        designation,
                        nominationFor,
                        message,
                        photoUrl,
                        employeeEmail,
                        managerId,
                        submitterScreenName, // NEW ARG
                        sc
                );
                _log.info("[JOURNAL] createRnrNominationArticle END -> articleId=" + (draftArticle != null ? draftArticle.getArticleId() : "[null]"));
            } catch (Throwable jaEx) {
                _log.error("[JOURNAL] Failed to create JournalArticle", jaEx);
                SessionErrors.add(request, "rnr-submit-error");
                request.setAttribute("error", "Failed to create article: " + jaEx.getMessage());
                _log.info("=== SubmitNominationMVCActionCommand END (journal create failed) ===");
                return true;
            }

            long articlePK = 0L;
            long resourcePrimKey = 0L;
            try {
                if (draftArticle != null) {
                    articlePK = draftArticle.getId();
                    resourcePrimKey = draftArticle.getResourcePrimKey();
                    _log.info("[JOURNAL] Article details -> id(PK)=" + articlePK + ", articleId=" + draftArticle.getArticleId() + ", resourcePrimKey=" + resourcePrimKey);

                    try {
                        String defLangId = draftArticle.getDefaultLanguageId();
                        String contentSnippet = draftArticle.getContentByLocale(defLangId);
                        if (contentSnippet != null && contentSnippet.length() > 0) {
                            _log.info("[JOURNAL] Stored content (first 400 chars): " + (contentSnippet.length() > 400 ? contentSnippet.substring(0, 400) + "..." : contentSnippet));
                        }
                    } catch (Throwable t) {
                        _log.warn("[JOURNAL] Could not read back stored content", t);
                    }
                }
            } catch (Throwable t) {
                _log.warn("[JOURNAL] Error while logging article ids", t);
            }

            // --- Build workflowContext and start workflow (same as original) ---
            Map<String, Serializable> workflowContext = new HashMap<>();
            workflowContext.put(WorkflowConstants.CONTEXT_COMPANY_ID, String.valueOf(sc.getCompanyId()));
            workflowContext.put(WorkflowConstants.CONTEXT_GROUP_ID, String.valueOf(sc.getScopeGroupId()));
            workflowContext.put(WorkflowConstants.CONTEXT_ENTRY_CLASS_NAME, JournalArticle.class.getName());
            workflowContext.put(WorkflowConstants.CONTEXT_ENTRY_CLASS_PK, String.valueOf(articlePK));
            workflowContext.put("entryClassPK", String.valueOf(articlePK));
            workflowContext.put("entryClassName", JournalArticle.class.getName());
            workflowContext.put("resourcePrimKey", String.valueOf(resourcePrimKey));
            workflowContext.put("managerScreenName", String.valueOf(managerId));
            workflowContext.put("rnrEntryType", "RNR_NOMINATION");
            workflowContext.put("userId", String.valueOf(userId));
            try {
                String userName = (themeDisplay != null && themeDisplay.getUser() != null) ? themeDisplay.getUser().getFullName() : "";
                workflowContext.put("userName", (userName != null) ? userName : "");
            } catch (Exception e) {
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
            } catch (Exception e) {
                workflowContext.put("entryTitle", "");
            }
            workflowContext.put("entryType", "RNR nomination entry");

            // Minimal serializable ServiceContext for workflow
            ServiceContext scForWorkflow = new ServiceContext();
            scForWorkflow.setCompanyId(sc.getCompanyId());
            scForWorkflow.setScopeGroupId(sc.getScopeGroupId());
            scForWorkflow.setUserId(userId);
            scForWorkflow.setAddGroupPermissions(true);
            scForWorkflow.setAddGuestPermissions(true);
            workflowContext.put(WorkflowConstants.CONTEXT_SERVICE_CONTEXT, scForWorkflow);

            // Start workflow (reflective resolution as earlier)
            try {
                String workflowDefinitionName = "RNR_Approval_Manager_HR";
                Integer workflowDefinitionVersion = null;

                try {
                    Class<?> wdlServiceClass = com.liferay.portal.kernel.service.WorkflowDefinitionLinkLocalServiceUtil.class;

                    java.lang.reflect.Method fetchMethod = null;
                    for (java.lang.reflect.Method m : wdlServiceClass.getMethods()) {
                        if ("fetchWorkflowDefinitionLink".equals(m.getName())) {
                            Class<?>[] params = m.getParameterTypes();
                            if (params.length == 3
                                    && params[0] == long.class
                                    && params[1] == long.class
                                    && params[2] == String.class) {
                                fetchMethod = m;
                                break;
                            }
                        }
                    }

                    if (fetchMethod != null) {
                        Object wdlObj = fetchMethod.invoke(null, sc.getCompanyId(), sc.getScopeGroupId(), JournalArticle.class.getName());
                        if (wdlObj != null) {
                            try {
                                java.lang.reflect.Method versionMethod = wdlObj.getClass().getMethod("getWorkflowDefinitionVersion");
                                Object verObj = versionMethod.invoke(wdlObj);
                                if (verObj instanceof Number) {
                                    workflowDefinitionVersion = Integer.valueOf(((Number) verObj).intValue());
                                } else if (verObj != null) {
                                    workflowDefinitionVersion = Integer.valueOf(verObj.toString());
                                }
                                if (workflowDefinitionVersion != null) {
                                    _log.info("[WORKFLOW] Resolved workflowDefinitionVersion via WorkflowDefinitionLink: " + workflowDefinitionVersion);
                                }
                            } catch (NoSuchMethodException nsme) {
                                _log.warn("[WORKFLOW] WorkflowDefinitionLink present but getWorkflowDefinitionVersion() not found", nsme);
                            }
                        } else {
                            _log.info("[WORKFLOW] No WorkflowDefinitionLink found for JournalArticle in this site (companyId=" + sc.getCompanyId() + ", groupId=" + sc.getScopeGroupId() + ")");
                        }
                    } else {
                        _log.warn("[WORKFLOW] Could not find fetchWorkflowDefinitionLink via reflection");
                    }
                } catch (Throwable t) {
                    _log.warn("[WORKFLOW] Reflection failed while fetching WorkflowDefinitionLink; will fallback to default version", t);
                }

                if (workflowDefinitionVersion == null) {
                    workflowDefinitionVersion = Integer.valueOf(1);
                    _log.info("[WORKFLOW] Falling back to workflow definition version=" + workflowDefinitionVersion);
                }

                WorkflowInstanceManagerUtil.startWorkflowInstance(
                        sc.getCompanyId(),
                        sc.getScopeGroupId(),
                        userId,
                        workflowDefinitionName,
                        workflowDefinitionVersion,
                        null,
                        workflowContext
                );

                _log.info("[WORKFLOW] Started workflow '" + workflowDefinitionName + "' v=" + workflowDefinitionVersion +
                        " for resourcePrimKey=" + resourcePrimKey + " (articlePK=" + articlePK + ")");

            } catch (WorkflowException we) {
                _log.error("[WORKFLOW] Failed to start workflow", we);
                SessionErrors.add(request, "rnr-submit-error");
                request.setAttribute("error", "Failed to start workflow: " + we.getMessage());
                _log.info("=== SubmitNominationMVCActionCommand END (workflow start failed) ===");
                return true;
            }

            SessionMessages.add(request, "rnr-submit-success");
            _log.info("=== SubmitNominationMVCActionCommand SUCCESS: articlePK=" + articlePK + " ===");
            return true;

        } catch (Exception e) {
            _log.error("[FATAL] Error submitting nomination", e);
            SessionErrors.add(request, "rnr-submit-error");
            request.setAttribute("error", "Something went wrong. Please check logs.");
            _log.info("=== SubmitNominationMVCActionCommand END (fatal) ===");
            return true;
        }
    }


    /**
     * Save the uploaded file if present. Returns Attachment with metadata, or null.
     * Mirrors the approach used in your appreciation module.
     */
    private Attachment saveIfPresent(
            UploadPortletRequest upr,
            String inputName,
            long userId,
            long repositoryId,
            ServiceContext sc,
            String identifierForExternalRef /* used as first addFolder param to match appreciation pattern */
    ) {
        try {
            File file = upr.getFile(inputName);
            String sourceFileName = upr.getFileName(inputName);

            if (Validator.isNull(sourceFileName) || file == null || file.length() <= 0) {
                _log.info("[UPLOAD] No file present for input '" + inputName + "'. sourceFileName=" + sourceFileName);
                return null;
            }

            _log.info("[UPLOAD] Found uploaded file: input='" + inputName + "', fileName='" + sourceFileName + "', size=" + file.length());

            // Use same folder-get/create technique as appreciation module
            final long parentFolderId = DLFolderConstants.DEFAULT_PARENT_FOLDER_ID;
            Folder folder = null;
            try {
                folder = _dlAppLocalService.getFolder(repositoryId, parentFolderId, DM_FOLDER_NAME);
                _log.info("[DL] Found existing DM folder '" + DM_FOLDER_NAME + "' (folderId=" + folder.getFolderId() + ")");
            } catch (Exception nf) {
                _log.info("[DL] DM folder '" + DM_FOLDER_NAME + "' not found; creating it now");
                // following the same signature used in the appreciation module (first arg some string, likely externalRef)
                folder = _dlAppLocalService.addFolder(
                    identifierForExternalRef, // externalReferenceCode / 1st param in your appreciation module
                    userId,
                    repositoryId,
                    parentFolderId,
                    DM_FOLDER_NAME,
                    "Auto-created by RNR module",
                    sc
                );
                _log.info("[DL] Created DM folder '" + DM_FOLDER_NAME + "' (folderId=" + folder.getFolderId() + ")");
            }

            long folderId = folder.getFolderId();

            // prepare file metadata
            String mimeType = MimeTypesUtil.getContentType(file);
            String title = System.currentTimeMillis() + "_" + sourceFileName; // readable unique title

            // Use same addFileEntry overload as appreciation module (deprecated-style but available)
            @SuppressWarnings("deprecation")
            FileEntry fe = _dlAppLocalService.addFileEntry(
                userId,
                repositoryId,
                folderId,
                sourceFileName,
                mimeType,
                title,
                "", // description
                "", // changeLog
                file,
                sc
            );

            if (fe == null) {
                _log.warn("[DL] addFileEntry returned null for uploaded file '" + sourceFileName + "'");
                return null;
            }

            // Build accessible URL similar to appreciation module
            String encodedTitle = URLEncoder.encode(fe.getTitle(), StandardCharsets.UTF_8.toString());
            String url = "/documents/" + fe.getGroupId() + "/" + fe.getFolderId()
                    + "/" + encodedTitle + "/" + fe.getUuid() + "?download=true";

            Attachment a = new Attachment();
            a.fileEntryId = fe.getFileEntryId();
            a.title = fe.getTitle();
            a.url = url;
            a.sourceFileName = sourceFileName;
            a.groupId = fe.getGroupId();
            a.uuid = fe.getUuid();

            _log.info("[DL] Saved uploaded file -> fileEntryId=" + a.fileEntryId + ", uuid=" + a.uuid + ", url=" + a.url);
            return a;

        } catch (Exception ex) {
            _log.warn("[UPLOAD] Failed to save uploaded file for input '" + inputName + "'", ex);
            return null;
        }
    }

    private static class Attachment {
        long fileEntryId;
        String title;
        String url;
        String sourceFileName;
        long groupId;
        String uuid;
    }
}
