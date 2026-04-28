package com.hrportal.document.center.upload.action;
import com.liferay.document.library.kernel.model.DLFolderConstants;
import com.liferay.document.library.kernel.service.DLAppLocalService;
import com.liferay.dynamic.data.mapping.model.DDMForm;
import com.liferay.dynamic.data.mapping.model.DDMFormField;
import com.liferay.dynamic.data.mapping.model.DDMStructure;
import com.liferay.dynamic.data.mapping.service.DDMStructureLocalService;
import com.liferay.journal.model.JournalArticle;
import com.liferay.journal.service.JournalArticleLocalService;
import com.liferay.journal.service.JournalFolderLocalService;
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
import com.liferay.portal.kernel.util.*;
import java.io.File;
import java.util.*;
import javax.portlet.ActionRequest;
import javax.portlet.ActionResponse;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
@Component(
   property = {
       "javax.portlet.name=com_hrportal_document_center_upload",
       "mvc.command.name=/document/upload"
   },
   service = MVCActionCommand.class
)
public class UploadDocumentActionCommand extends BaseMVCActionCommand {
   private static final Log _log = LogFactoryUtil.getLog(UploadDocumentActionCommand.class);
   private static final String STRUCTURE_KEY = "221424";
   @Reference
   private DLAppLocalService dlAppLocalService;
   @Reference
   private JournalArticleLocalService journalArticleLocalService;
   @Reference
   private JournalFolderLocalService journalFolderLocalService;
   @Reference
   private DDMStructureLocalService ddmStructureLocalService;
   @Override
   protected void doProcessAction(ActionRequest request, ActionResponse response) throws Exception {
       _log.info(">>> Document Upload START");
       UploadPortletRequest uploadRequest = PortalUtil.getUploadPortletRequest(request);
       ThemeDisplay themeDisplay = (ThemeDisplay) request.getAttribute(WebKeys.THEME_DISPLAY);
       long groupId = themeDisplay.getScopeGroupId();
       long userId = themeDisplay.getUserId();
       Locale locale = themeDisplay.getLocale();
       String title = ParamUtil.getString(uploadRequest, "title");
       boolean downloadable = ParamUtil.getBoolean(uploadRequest, "downloadable");
       File file = uploadRequest.getFile("file");
       String fileName = uploadRequest.getFileName("file");
       ServiceContext sc = new ServiceContext();
       sc.setScopeGroupId(groupId);
       sc.setUserId(userId);
       sc.setAddGroupPermissions(true);
       sc.setAddGuestPermissions(true);
       // =========================
       // 1. Upload File
       // =========================
       String mimeType = MimeTypesUtil.getContentType(file);
       FileEntry fileEntry = dlAppLocalService.addFileEntry(
               userId,
               groupId,
               DLFolderConstants.DEFAULT_PARENT_FOLDER_ID,
               fileName,
               mimeType,
               UUID.randomUUID() + "_" + fileName,
               "",
               "",
               file,
               sc
       );
       // =========================
       // 2. Folder
       // =========================
       long folderId = getOrCreateJournalFolder(groupId, 0L, "Document Center", userId, sc);
       // =========================
       // 3. Structure
       // =========================
       long classNameId = PortalUtil.getClassNameId(JournalArticle.class.getName());
       DDMStructure ddmStructure = ddmStructureLocalService.fetchStructure(
               groupId,
               classNameId,
               STRUCTURE_KEY
       );
       if (ddmStructure == null) {
           throw new Exception("Structure not found");
       }
       // =========================
       // 4. XML using DDMForm (KEY FIX 🔥)
       // =========================
       String xml = buildXmlFromStructure(ddmStructure.getDDMForm(), locale, fileEntry, title, downloadable);
       // =========================
       // 5. Create Article
       // =========================
       Map<Locale, String> titleMap = new HashMap<>();
       titleMap.put(locale, title);
       journalArticleLocalService.addArticle(
               null,
               userId,
               groupId,
               folderId,
               titleMap,
               titleMap,
               xml,
               ddmStructure.getStructureId(),
               "",
               sc
       );
       _log.info(">>> Document Created SUCCESS");
   }
   // =========================
   // Folder Helper
   // =========================
   private long getOrCreateJournalFolder(long groupId, long parentFolderId, String name, long userId, ServiceContext sc) throws Exception {
       List<com.liferay.journal.model.JournalFolder> folders =
               journalFolderLocalService.getFolders(groupId, parentFolderId);
       for (com.liferay.journal.model.JournalFolder f : folders) {
           if (name.equals(f.getName())) {
               return f.getFolderId();
           }
       }
       return journalFolderLocalService.addFolder(
               null,
               userId,
               groupId,
               parentFolderId,
               name,
               "Auto created",
               sc
       ).getFolderId();
   }
   // =========================
   // XML Builder (MATCHES STRUCTURE)
   // =========================
   private String buildXmlFromStructure(DDMForm ddmForm, Locale locale,
                                        FileEntry fileEntry, String title, boolean downloadable) {
       String lang = locale.toString();
       JSONObject json = JSONFactoryUtil.createJSONObject();
       json.put("groupId", fileEntry.getGroupId());
       json.put("uuid", fileEntry.getUuid());
       json.put("version", "1.0");
       Map<String, String> values = new HashMap<>();
       values.put("Title", title);
       values.put("Upload", json.toString());
       values.put("Downloadable", downloadable ? "true" : "false");
       StringBuilder sb = new StringBuilder();
       sb.append("<?xml version=\"1.0\"?>");
       sb.append("<root available-locales=\"").append(lang).append("\" default-locale=\"").append(lang).append("\">");
       for (DDMFormField field : ddmForm.getDDMFormFields()) {
           writeField(sb, field, lang, values);
       }
       sb.append("</root>");
       return sb.toString();
   }
   private void writeField(StringBuilder sb, DDMFormField field, String lang, Map<String, String> values) {
       String ref = field.getFieldReference();
       if (Validator.isNull(ref)) {
           ref = field.getName();
       }
       String value = values.getOrDefault(ref, "");
       sb.append("<dynamic-element field-reference=\"").append(ref).append("\" name=\"")
               .append(field.getName()).append("\" type=\"").append(field.getType()).append("\" instance-id=\"")
               .append(UUID.randomUUID().toString().substring(0, 8)).append("\">");
       sb.append("<dynamic-content language-id=\"").append(lang).append("\"><![CDATA[")
               .append(value)
               .append("]]></dynamic-content>");
       sb.append("</dynamic-element>");
   }
}