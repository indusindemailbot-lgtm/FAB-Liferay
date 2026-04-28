package com.hrportal.alerts.updates.upload;

import com.liferay.dynamic.data.mapping.model.DDMForm;
import com.liferay.dynamic.data.mapping.model.DDMFormField;
import com.liferay.dynamic.data.mapping.model.DDMStructure;
import com.liferay.dynamic.data.mapping.service.DDMStructureLocalService;
import com.liferay.dynamic.data.mapping.exception.StorageFieldRequiredException;
import com.liferay.journal.model.JournalArticle;
import com.liferay.journal.service.JournalArticleLocalService;
import com.liferay.journal.service.JournalFolderLocalService;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.exception.SystemException;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.portlet.bridges.mvc.BaseMVCActionCommand;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCActionCommand;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.servlet.SessionErrors;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.petra.string.StringPool;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.portlet.ActionRequest;
import javax.portlet.ActionResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component(
    property = {
        "javax.portlet.name=com.hrportal.alerts.upload",
        "mvc.command.name=/alerts/upload_event"
    },
    service = MVCActionCommand.class
)
public class UploadAlertsActionCommand extends BaseMVCActionCommand {

    private static final Log _log = LogFactoryUtil.getLog(UploadAlertsActionCommand.class);

    // exact structure key you provided
    private static final String STRUCTURE_KEY = "35079";

    private static final String PARENT_FOLDER_NAME = "Alerts and Updates";

    @Reference
    private JournalFolderLocalService _journalFolderLocalService;

    @Reference
    private JournalArticleLocalService _journalArticleLocalService;

    @Reference
    private DDMStructureLocalService _ddmStructureLocalService;

    @Override
    protected void doProcessAction(ActionRequest actionRequest, ActionResponse actionResponse) throws Exception {
        _log.info(">>> [NewsUpload] doProcessAction invoked");

        ThemeDisplay themeDisplay = (ThemeDisplay) actionRequest.getAttribute(WebKeys.THEME_DISPLAY);
        long groupId = themeDisplay.getScopeGroupId();
        long userId = themeDisplay.getUserId();
        Locale locale = themeDisplay.getLocale();

        // only these two fields (exactly as you said)
        String titleInput = ParamUtil.getString(actionRequest, "title").trim();
        String descriptionInput = ParamUtil.getString(actionRequest, "description");

        // Server-side validation: Title is required by your structure (avoid creating invalid article)
        if (Validator.isNull(titleInput)) {
            SessionErrors.add(actionRequest, "title-required");
            actionResponse.setRenderParameter("mvcPath", "/view.jsp");
            _log.warn("[NewsUpload] title is empty — rejecting request");
            return;
        }

        _log.info("[NewsUpload] title='" + titleInput + "'");

        ServiceContext serviceContext = new ServiceContext();
        serviceContext.setScopeGroupId(groupId);
        serviceContext.setUserId(userId);
        serviceContext.setAddGroupPermissions(true);
        serviceContext.setAddGuestPermissions(true);

        try {
            // ensure parent folder exists (auto-create if missing)
            long parentJournalFolderId = getOrCreateJournalFolder(groupId, 0L, PARENT_FOLDER_NAME, userId, serviceContext);

            // create the article under Alerts and Updates
            createArticleFromStructure(userId, groupId, parentJournalFolderId, titleInput, descriptionInput, locale, serviceContext);

            actionResponse.setRenderParameter("mvcPath", "/view.jsp");
        } catch (StorageFieldRequiredException sfre) {
            // Show friendly error and log details
            _log.error("[NewsUpload] StorageFieldRequiredException: missing required DDM field — " + sfre.getMessage(), sfre);

            // Log all DDM fields for debugging
            try {
                DDMStructure ddmStructure = _ddmStructureLocalService.fetchStructure(groupId, PortalUtil.getClassNameId(JournalArticle.class.getName()), STRUCTURE_KEY);
                if (ddmStructure != null) {
                    logDDMFormFields(ddmStructure.getDDMForm());
                } else {
                    _log.warn("[NewsUpload] Could not fetch DDMStructure to log fields.");
                }
            } catch (Throwable t) {
                _log.warn("[NewsUpload] Error while logging DDM form fields", t);
            }

            SessionErrors.add(actionRequest, "ddm-field-required");
            actionResponse.setRenderParameter("mvcPath", "/view.jsp");
            return;
        } catch (PortalException pe) {
            _log.error("[NewsUpload] Fatal error in upload flow", pe);
            SessionErrors.add(actionRequest, "upload-failed");
            actionResponse.setRenderParameter("mvcPath", "/view.jsp");
            throw pe;
        } catch (Exception e) {
            _log.error("[NewsUpload] Unexpected error", e);
            SessionErrors.add(actionRequest, "upload-failed");
            actionResponse.setRenderParameter("mvcPath", "/view.jsp");
            throw new SystemException(e);
        }
    }

    private long getOrCreateJournalFolder(long groupId, long parentFolderId, String folderName, long userId, ServiceContext sc) throws PortalException {
        List<com.liferay.journal.model.JournalFolder> folders = _journalFolderLocalService.getFolders(groupId, parentFolderId);
        for (com.liferay.journal.model.JournalFolder f : folders) {
            if (folderName.equals(f.getName())) {
                return f.getFolderId();
            }
        }
        com.liferay.journal.model.JournalFolder created = _journalFolderLocalService.addFolder(null, userId, groupId, parentFolderId, folderName, "Auto-created folder", sc);
        return created.getFolderId();
    }

    private void createArticleFromStructure(long userId, long groupId, long folderId, String title,
                                            String description, Locale locale, ServiceContext sc) throws PortalException {

        long classNameId = PortalUtil.getClassNameId(JournalArticle.class.getName());
        DDMStructure ddmStructure = _ddmStructureLocalService.fetchStructure(groupId, classNameId, STRUCTURE_KEY);

        if (ddmStructure == null) {
            _log.error("[NewsUpload] DDM structure not found for key: " + STRUCTURE_KEY);
            throw new PortalException("DDM Structure missing: " + STRUCTURE_KEY);
        }

        // Build only Title & Description values keyed by exact field-reference names you provided
        Map<String, String> values = new HashMap<>();
        values.put("Title", title == null ? "" : title);
        values.put("Description", description == null ? "" : description);

        String contentXml = buildXmlFromStructure(ddmStructure.getDDMForm(), locale, values);

        Map<Locale, String> titleMap = new HashMap<>();
        titleMap.put(locale, title);

        Map<Locale, String> descMap = new HashMap<>();
        descMap.put(locale, description == null ? "" : description);

        long ddmStructureId = ddmStructure.getStructureId();
        String ddmTemplateKey = StringPool.BLANK;

        _journalArticleLocalService.addArticle(
                null,
                userId,
                groupId,
                folderId,
                titleMap,
                descMap,
                contentXml,
                ddmStructureId,
                ddmTemplateKey,
                sc
        );

        _log.info("[NewsUpload] Journal Article created: " + titleMap.get(locale));
    }

    private String buildXmlFromStructure(DDMForm ddmForm, Locale locale, Map<String, String> values) {
        String defaultLangId = locale.toString();

        StringBuilder sb = new StringBuilder(1024);
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        sb.append("<root available-locales=\"").append(defaultLangId).append("\" default-locale=\"").append(defaultLangId).append("\">");

        List<DDMFormField> roots = ddmForm.getDDMFormFields();
        for (DDMFormField root : roots) {
            writeFieldRecursive(sb, root, defaultLangId, values);
        }

        sb.append("</root>");
        return sb.toString();
    }

    private void writeFieldRecursive(StringBuilder sb, DDMFormField field, String langId, Map<String, String> values) {
        String name = field.getName();
        String ref = field.getFieldReference();
        if (Validator.isNull(ref)) {
            ref = name;
        }
        String type = Validator.isNotNull(field.getType()) ? field.getType() : "text";
        String instanceId = java.util.UUID.randomUUID().toString().substring(0, 8);

        sb.append("<dynamic-element");
        sb.append(" name=\"").append(escapeXml(name)).append("\"");
        sb.append(" field-reference=\"").append(escapeXml(ref)).append("\"");
        sb.append(" type=\"").append(escapeXml(type)).append("\"");
        sb.append(" instance-id=\"").append(escapeXml(instanceId)).append("\">");

        List<DDMFormField> children = field.getNestedDDMFormFields();
        boolean isLeaf = (children == null || children.isEmpty());

        if (isLeaf) {
            // Only populate Title or Description when their field-reference/name matches
            String val = "";
            if ("Title".equals(ref) || "Title".equals(name)) {
                val = values.getOrDefault("Title", "");
            } else if ("Description".equals(ref) || "Description".equals(name)) {
                val = values.getOrDefault("Description", "");
            } else {
                val = "";
            }

            sb.append("<dynamic-content language-id=\"").append(langId).append("\"><![CDATA[");
            sb.append(val == null ? "" : val);
            sb.append("]]></dynamic-content>");
        } else {
            for (DDMFormField child : children) {
                writeFieldRecursive(sb, child, langId, values);
            }
        }

        sb.append("</dynamic-element>");
    }

    private static String escapeXml(String in) {
        if (in == null) return "";
        return in.replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /**
     * Log DDM form fields (name, field-reference, required) to help debugging when Liferay complains.
     * Uses DDMFormField.isRequired() if available.
     */
    private void logDDMFormFields(DDMForm ddmForm) {
        try {
            List<DDMFormField> roots = ddmForm.getDDMFormFields();
            _log.info("[NewsUpload] DDM form fields for structure " + STRUCTURE_KEY + ":");
            for (DDMFormField f : roots) {
                boolean required = false;
                try {
                    // Many Liferay versions have isRequired(); guard in case it's absent
                    required = (boolean) DDMFormField.class.getMethod("isRequired").invoke(f);
                } catch (NoSuchMethodException nsme) {
                    // fallback: check property "required"
                    Object prop = f.getProperty("required");
                    if (prop instanceof Boolean) {
                        required = (Boolean) prop;
                    }
                } catch (Exception e) {
                    // ignore reflection errors; we'll still log name/ref
                }

                _log.info("  field name='" + f.getName() + "' fieldReference='" + f.getFieldReference() + "' type='" + f.getType() + "' required=" + required);
            }
        } catch (Throwable t) {
            _log.warn("[NewsUpload] Failed to log DDM fields", t);
        }
    }
}
