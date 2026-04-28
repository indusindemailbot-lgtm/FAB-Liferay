package com.hrportal.news.events.upload;

import com.liferay.document.library.kernel.model.DLFolder;
import com.liferay.document.library.kernel.model.DLFolderConstants;
import com.liferay.document.library.kernel.service.DLAppLocalService;
import com.liferay.document.library.kernel.service.DLFolderLocalService;
import com.liferay.dynamic.data.mapping.model.DDMForm;
import com.liferay.dynamic.data.mapping.model.DDMFormField;
import com.liferay.dynamic.data.mapping.model.DDMStructure;
import com.liferay.dynamic.data.mapping.service.DDMStructureLocalService;
import com.liferay.journal.model.JournalArticle;
import com.liferay.journal.service.JournalArticleLocalService;
import com.liferay.journal.service.JournalFolderLocalService;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.portlet.bridges.mvc.BaseMVCActionCommand;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCActionCommand;
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.upload.UploadPortletRequest;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.portlet.ActionRequest;
import javax.portlet.ActionResponse;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * UploadNewsActionCommand
 * - Structure key: 37753
 * - Fields: newsImage (image), newsTitle (text), newsText (text/rich)
 * - Saves image to DL in folder "News and Events" then references it in JournalArticle XML
 */
@Component(
    property = {
        "javax.portlet.name=com.hrportal.news.events.upload",
        "mvc.command.name=/news/upload_event"
    },
    service = MVCActionCommand.class
)
public class UploadNewsActionCommand extends BaseMVCActionCommand {

    private static final Log _log = LogFactoryUtil.getLog(UploadNewsActionCommand.class);

    private static final String STRUCTURE_KEY = "37753";
    private static final String PARENT_FOLDER_NAME = "News and Events";

    @Reference
    private DLAppLocalService _dlAppLocalService;

    @Reference
    private DLFolderLocalService _dlFolderLocalService;

    @Reference
    private JournalFolderLocalService _journalFolderLocalService;

    @Reference
    private JournalArticleLocalService _journalArticleLocalService;

    @Reference
    private DDMStructureLocalService _ddmStructureLocalService;

    @Override
    protected void doProcessAction(ActionRequest actionRequest, ActionResponse actionResponse) throws Exception {
        _log.info(">>> [NewsUpload] doProcessAction invoked");

        UploadPortletRequest uploadRequest = PortalUtil.getUploadPortletRequest(actionRequest);
        if (uploadRequest == null) {
            _log.error("[NewsUpload] uploadRequest is null — ensure form has enctype=\"multipart/form-data\"");
            actionResponse.setRenderParameter("mvcPath", "/view.jsp");
            return;
        }

        ThemeDisplay themeDisplay = (ThemeDisplay) actionRequest.getAttribute(WebKeys.THEME_DISPLAY);
        long groupId = themeDisplay.getScopeGroupId();
        long userId = themeDisplay.getUserId();
        Locale locale = themeDisplay.getLocale();

        // Debug param dump (helpful)
        try {
            _log.info("[NewsUpload] uploadRequest.getFileNames(\"newsImage\") => " + java.util.Arrays.toString(uploadRequest.getFileNames("newsImage")));
        } catch (Throwable t) {
            _log.warn("[NewsUpload] Could not read getFileNames(newsImage)", t);
        }
        try {
            Enumeration<String> names = uploadRequest.getParameterNames();
            while (names.hasMoreElements()) {
                String n = names.nextElement();
                _log.debug("Param: " + n + " = " + uploadRequest.getParameter(n));
            }
        } catch (Throwable t) {
            // ignore
        }

        String newsTitle = ParamUtil.getString(uploadRequest, "newsTitle").trim();
        String newsText = ParamUtil.getString(uploadRequest, "newsText");

        // simple server-side validation
        if (Validator.isNull(newsTitle)) {
            // You can show a SessionError if desired; here we just log and return.
            _log.warn("[NewsUpload] newsTitle is empty — rejecting request");
            actionResponse.setRenderParameter("mvcPath", "/view.jsp");
            return;
        }

        ServiceContext serviceContext = new ServiceContext();
        serviceContext.setScopeGroupId(groupId);
        serviceContext.setUserId(userId);
        serviceContext.setAddGroupPermissions(true);
        serviceContext.setAddGuestPermissions(true);

        try {
            // Ensure Journal folder exists
            long parentJournalFolderId = getOrCreateJournalFolder(groupId, 0L, PARENT_FOLDER_NAME, userId, serviceContext);

            // Ensure DL parent folder exists and create per-item folder (optional). We'll store files under parent -> eventTitle folder.
            long parentDLFolderId = getOrCreateDLFolderUsingDLApp(groupId, DLFolderConstants.DEFAULT_PARENT_FOLDER_ID, PARENT_FOLDER_NAME, userId, serviceContext);

            // Create a per-item folder named with timestamp + sanitized title to avoid collisions
            String safeTitle = newsTitle.replaceAll("[^a-zA-Z0-9_\\- ]", "_");
            long itemDLFolderId = getOrCreateDLFolderUsingDLApp(groupId, parentDLFolderId, safeTitle + "_" + System.currentTimeMillis(), userId, serviceContext);

            // Handle newsImage upload (single)
            FileEntry imageFileEntry = null;
            File imageFile = uploadRequest.getFile("newsImage");
            String imageFileName = uploadRequest.getFileName("newsImage");
            if (imageFile != null && imageFile.exists() && imageFileName != null && !imageFileName.isEmpty()) {
                String mimeType = uploadRequest.getContentType("newsImage");
                if (mimeType == null || mimeType.isEmpty()) {
                    try {
                        mimeType = com.liferay.portal.kernel.util.MimeTypesUtil.getContentType(imageFile);
                    } catch (Exception ignore) {
                        mimeType = "application/octet-stream";
                    }
                }

                String title = System.currentTimeMillis() + "_" + imageFileName;

                imageFileEntry = _dlAppLocalService.addFileEntry(
                        userId, groupId, itemDLFolderId,
                        imageFileName, mimeType, title,
                        "News image", StringPool.BLANK,
                        imageFile, serviceContext);

                _log.info("[NewsUpload] image uploaded. fileEntryId=" + imageFileEntry.getFileEntryId());
            } else {
                _log.info("[NewsUpload] no image uploaded for news item");
            }

            // Build JournalArticle(s) — single article in parentJournalFolderId
            createArticleFromStructure(userId, groupId, parentJournalFolderId, newsTitle, newsText, imageFileEntry, locale, serviceContext);

            actionResponse.setRenderParameter("mvcPath", "/view.jsp");

        } catch (Exception e) {
            _log.error("[NewsUpload] Fatal error in upload flow", e);
            actionResponse.setRenderParameter("mvcPath", "/view.jsp");
            throw e;
        }
    }

    // ---------------- helpers ----------------

    private long getOrCreateDLFolderUsingDLApp(long repositoryId, long parentFolderId, String folderName, long userId, ServiceContext sc) throws PortalException {
        _log.debug("[NewsUpload] getOrCreateDLFolderUsingDLApp repo=" + repositoryId + " parent=" + parentFolderId + " name=" + folderName);

        try {
            List<DLFolder> dlFolders = _dlFolderLocalService.getFolders(repositoryId, parentFolderId);
            for (DLFolder df : dlFolders) {
                if (folderName.equals(df.getName())) {
                    _log.info("[NewsUpload] Found existing DL folder: id=" + df.getFolderId());
                    return df.getFolderId();
                }
            }

            _log.info("[NewsUpload] DL folder not found under parent; creating: " + folderName);

            com.liferay.portal.kernel.repository.model.Folder created;
            try {
                created = _dlAppLocalService.addFolder(
                        null, // externalReferenceCode
                        userId,
                        repositoryId,
                        parentFolderId,
                        folderName,
                        "Auto-created by News upload",
                        sc);
            } catch (Exception addEx) {
                _log.warn("[NewsUpload] addFolder threw, attempting re-fetch (possible race): " + addEx.getMessage(), addEx);
                // re-list to see if folder was created by another thread
                List<DLFolder> dlFolders2 = _dlFolderLocalService.getFolders(repositoryId, parentFolderId);
                for (DLFolder df : dlFolders2) {
                    if (folderName.equals(df.getName())) {
                        _log.info("[NewsUpload] After race, found existing DL folder: id=" + df.getFolderId());
                        return df.getFolderId();
                    }
                }
                _log.error("[NewsUpload] Could not create or find DL folder after addFolder failure", addEx);
                throw new PortalException(addEx);
            }

            _log.info("[NewsUpload] Created DL folder id=" + created.getFolderId());
            return created.getFolderId();

        } catch (PortalException pe) {
            _log.error("[NewsUpload] PortalException while getting/creating DL folder", pe);
            throw pe;
        } catch (Throwable t) {
            _log.error("[NewsUpload] Unexpected error while creating/getting DL folder", t);
            throw new PortalException(t);
        }
    }

    private long getOrCreateJournalFolder(long groupId, long parentFolderId, String folderName, long userId, ServiceContext sc) throws PortalException {
        List<com.liferay.journal.model.JournalFolder> folders = _journalFolderLocalService.getFolders(groupId, parentFolderId);
        for (com.liferay.journal.model.JournalFolder f : folders) {
            if (folderName.equals(f.getName())) {
                _log.info("[NewsUpload] Found existing JournalFolder: id=" + f.getFolderId());
                return f.getFolderId();
            }
        }
        com.liferay.journal.model.JournalFolder created = _journalFolderLocalService.addFolder(null, userId, groupId, parentFolderId, folderName, "Auto-created folder", sc);
        _log.info("[NewsUpload] Created JournalFolder id=" + created.getFolderId());
        return created.getFolderId();
    }

    /**
     * Create a JournalArticle from DDMStructure-based XML so DDM fields are populated.
     * Maps field-references exactly:
     *   - newsImage  -> image JSON object (groupId, uuid, version)
     *   - newsTitle  -> plain text
     *   - newsText   -> text/rich content (HTML allowed)
     */
    private void createArticleFromStructure(long userId, long groupId, long folderId, String title,
                                            String text, FileEntry imageFileEntry, Locale locale, ServiceContext sc) throws PortalException {

        long classNameId = PortalUtil.getClassNameId(JournalArticle.class.getName());
        DDMStructure ddmStructure = _ddmStructureLocalService.fetchStructure(groupId, classNameId, STRUCTURE_KEY);

        if (ddmStructure == null) {
            _log.error("[NewsUpload] DDM structure not found for key: " + STRUCTURE_KEY);
            throw new PortalException("DDM Structure missing: " + STRUCTURE_KEY);
        }

        Map<String, String> values = new HashMap<>();

        // Map textual fields exactly
        values.put("newsTitle", title == null ? "" : title);
        values.put("newsText", text == null ? "" : text);

        if (imageFileEntry != null) {
            JSONObject jsonImg = JSONFactoryUtil.createJSONObject();
            jsonImg.put("groupId", imageFileEntry.getGroupId());
            jsonImg.put("uuid", imageFileEntry.getUuid());
            jsonImg.put("version", "1.0"); // typical default
            values.put("newsImage", jsonImg.toString());
        } else {
            values.put("newsImage", "");
        }

        String contentXml = buildXmlFromStructure(ddmStructure.getDDMForm(), locale, values);

        Map<Locale, String> titleMap = new HashMap<>();
        titleMap.put(locale, (title == null || title.isEmpty()) ? "News - " + System.currentTimeMillis() : title);

        Map<Locale, String> descMap = new HashMap<>();
        // Often Description/summary is optional; we leave description empty or use newsText first few chars
        descMap.put(locale, (text == null ? "" : (text.length() > 120 ? text.substring(0, 120) : text)));

        long ddmStructureId = ddmStructure.getStructureId();
        String ddmTemplateKey = StringPool.BLANK;

        _journalArticleLocalService.addArticle(
                null, // externalReferenceCode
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

        StringBuilder sb = new StringBuilder(2048);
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
            String val = "";
            // Populate only the known fields; leave everything else empty
            if ("newsImage".equals(ref) || "newsImage".equals(name)) {
                val = values.getOrDefault("newsImage", "");
            } else if ("newsTitle".equals(ref) || "newsTitle".equals(name)) {
                val = values.getOrDefault("newsTitle", "");
            } else if ("newsText".equals(ref) || "newsText".equals(name)) {
                val = values.getOrDefault("newsText", "");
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
}
