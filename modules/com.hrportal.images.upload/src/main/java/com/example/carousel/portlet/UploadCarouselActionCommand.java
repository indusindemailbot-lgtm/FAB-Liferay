package com.example.carousel.portlet;

import com.liferay.document.library.kernel.exception.DuplicateFolderNameException;

import com.liferay.document.library.kernel.exception.NoSuchFolderException;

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

import java.awt.image.BufferedImage;

import java.io.File;

import java.io.FileOutputStream;

import java.text.SimpleDateFormat;

import java.util.ArrayList;

import java.util.Date;

import java.util.Enumeration;

import java.util.HashMap;

import java.util.Iterator;

import java.util.List;

import java.util.Locale;

import java.util.Map;

import javax.imageio.IIOImage;

import javax.imageio.ImageIO;

import javax.imageio.ImageWriteParam;

import javax.imageio.ImageWriter;

import javax.imageio.stream.ImageOutputStream;

import javax.portlet.ActionRequest;

import javax.portlet.ActionResponse;

import org.osgi.service.component.annotations.Component;

import org.osgi.service.component.annotations.Reference;

/**

 * UploadCarouselActionCommand

 *

 * - Uses DL exceptions from com.liferay.document.library.kernel.exception.*

 * - Robust DL folder creation by listing children first (avoids fragile persistence path)

 * - Builds JournalArticle XML strictly from DDMStructure so fields populate

 * - Saves slides and cover image as separate web content articles

 * - Compresses JPEG images before uploading to Document Library

 */

@Component(

    property = {

        "javax.portlet.name=com.test.image",

        "mvc.command.name=/carousel/upload_event"

    },

    service = MVCActionCommand.class

)

public class UploadCarouselActionCommand extends BaseMVCActionCommand {

    private static final Log _log = LogFactoryUtil.getLog(UploadCarouselActionCommand.class);

    // Update this to your DDM structure key exactly

    private static final String STRUCTURE_KEY = "37819";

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

        _log.info(">>> [Carousel] doProcessAction invoked");

        UploadPortletRequest uploadRequest = PortalUtil.getUploadPortletRequest(actionRequest);

        if (uploadRequest == null) {

            _log.error("[Carousel] uploadRequest is null — ensure form has enctype=\"multipart/form-data\""); 

            actionResponse.setRenderParameter("mvcPath", "/view.jsp");

            return;

        }

        ThemeDisplay themeDisplay = (ThemeDisplay) actionRequest.getAttribute(WebKeys.THEME_DISPLAY);

        long groupId = themeDisplay.getScopeGroupId();

        long userId = themeDisplay.getUserId();

        Locale locale = themeDisplay.getLocale();

        String eventName = ParamUtil.getString(uploadRequest, "eventName");

        String visibleUntilStr = ParamUtil.getString(uploadRequest, "visibleUntil");

        boolean allowDownloads = ParamUtil.getBoolean(uploadRequest, "allowDownloads");

        String visibleInMemoryLaneUntilStr = ParamUtil.getString(uploadRequest, "visibleInMemoryLaneUntil");

        _log.info("[Carousel] eventName=" + eventName + " visibleUntil=" + visibleUntilStr + " allowDownloads=" + allowDownloads);

        Date visibleUntil = null;

        if (Validator.isNotNull(visibleUntilStr) && !Validator.isBlank(visibleUntilStr)) {

            try {

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

                visibleUntil = sdf.parse(visibleUntilStr);

            } catch (Exception e) {

                _log.warn("[Carousel] visibleUntil parse failed: " + visibleUntilStr, e);

            }

        }

        Date visibleInMemoryLaneUntil = null;

        if (Validator.isNotNull(visibleInMemoryLaneUntilStr) && !Validator.isBlank(visibleInMemoryLaneUntilStr)) {

            try {

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

                visibleInMemoryLaneUntil = sdf.parse(visibleInMemoryLaneUntilStr);

            } catch (Exception e) {

                _log.warn("[Carousel] visibleInMemoryLaneUntil parse failed: " + visibleInMemoryLaneUntilStr, e);

            }

        }

        ServiceContext serviceContext = new ServiceContext();

        serviceContext.setScopeGroupId(groupId);

        serviceContext.setUserId(userId);

        serviceContext.setAddGroupPermissions(true);

        serviceContext.setAddGuestPermissions(true);

        try {

            // --------------------------

            // Journal folders (unchanged)

            // --------------------------

            long parentJournalId = getOrCreateJournalFolder(groupId, 0L, "Home screen carousel", userId, serviceContext);

            long eventJournalId = getOrCreateJournalFolder(groupId, parentJournalId, eventName, userId, serviceContext);

            // ------------------------------------------------

            // Document & Media: ensure parent DL folder exists

            // then create the event folder under that parent

            // ------------------------------------------------

            long parentDLFolderId = getOrCreateDLFolderUsingDLApp(groupId, DLFolderConstants.DEFAULT_PARENT_FOLDER_ID,

                    "Home screen carousel", userId, serviceContext);

            long dlFolderId = getOrCreateDLFolderUsingDLApp(groupId, parentDLFolderId,

                    eventName, userId, serviceContext);

            _log.info("[Carousel] Using JournalFolderId=" + eventJournalId + " DLFolderId=" + dlFolderId);

            // Cover upload

            FileEntry coverFileEntry = null;

            File coverFile = uploadRequest.getFile("coverImage");

            String coverFileName = uploadRequest.getFileName("coverImage");

            if (coverFile != null && coverFile.exists() && coverFileName != null && !coverFileName.isEmpty()) {

                String mimeType = uploadRequest.getContentType("coverImage");

                String title = System.currentTimeMillis() + "_" + coverFileName;

                // COMPRESS IMAGE

                File optimizedCover = compressImage(coverFile, mimeType, coverFileName);

                coverFileEntry = _dlAppLocalService.addFileEntry(

                        userId, groupId, dlFolderId,

                        coverFileName, mimeType, title,

                        "Cover image", StringPool.BLANK,

                        optimizedCover, serviceContext);

                _log.info("[Carousel] Cover uploaded. FileEntryId=" + coverFileEntry.getFileEntryId());

                // Clean up the temporary compressed file to prevent server disk leaks

                if (optimizedCover != coverFile) {

                    optimizedCover.delete();

                }

            } else {

                _log.info("[Carousel] No cover uploaded");

            }

            // Slides upload

            List<FileEntry> slideEntries = new ArrayList<>();

            File[] uploadedFiles = uploadRequest.getFiles("images");

            String[] uploadedFileNames = uploadRequest.getFileNames("images");

            if (uploadedFiles != null && uploadedFiles.length > 0) {

                _log.info("[Carousel] Processing " + uploadedFiles.length + " slide files");

                for (int i = 0; i < uploadedFiles.length; i++) {

                    File f = uploadedFiles[i];

                    if (f == null || !f.exists()) {

                        _log.warn("[Carousel] skipping empty upload at index " + i);

                        continue;

                    }

                    String sourceName = (uploadedFileNames != null && i < uploadedFileNames.length && uploadedFileNames[i] != null)

                            ? uploadedFileNames[i] : f.getName();

                    String mimeType = uploadRequest.getContentType("images");

                    if (mimeType == null || mimeType.isEmpty()) {

                        try {

                            mimeType = com.liferay.portal.kernel.util.MimeTypesUtil.getContentType(f);

                        } catch (Exception ignore) {

                            mimeType = "application/octet-stream";

                        }

                    }

                    String title = System.currentTimeMillis() + "_" + sourceName;

                    // COMPRESS IMAGE

                    File optimizedSlide = compressImage(f, mimeType, sourceName);

                    FileEntry fe = _dlAppLocalService.addFileEntry(

                            userId, groupId, dlFolderId,

                            sourceName, mimeType, title,

                            "Carousel slide", StringPool.BLANK,

                            optimizedSlide, serviceContext);

                    slideEntries.add(fe);

                    _log.info("[Carousel] Slide uploaded: fileEntryId=" + fe.getFileEntryId());

                    // Clean up the temporary compressed file

                    if (optimizedSlide != f) {

                        optimizedSlide.delete();

                    }

                }

            } else {

                _log.info("[Carousel] No slide files found");

            }

            // Create JournalArticles (slides first)

            for (FileEntry fe : slideEntries) {

                createArticleFromStructure(userId, groupId, eventJournalId, eventName + " - SLIDE - " + fe.getTitle(),

                        fe, visibleUntil, visibleInMemoryLaneUntil,false, allowDownloads, locale, serviceContext);

            }

            // Create cover article

            if (coverFileEntry != null) {

                createArticleFromStructure(userId, groupId, eventJournalId, eventName + " - COVER - " + coverFileEntry.getTitle(),

                        coverFileEntry, visibleUntil, visibleInMemoryLaneUntil, true, allowDownloads, locale, serviceContext);

            }

            actionResponse.setRenderParameter("mvcPath", "/view.jsp");

        } catch (Exception e) {

            _log.error("[Carousel] Fatal error in upload flow", e);

            actionResponse.setRenderParameter("mvcPath", "/view.jsp");

            throw e;

        }

    }

    // ---------------- helpers ----------------

    /**

     * Compresses JPEG images to a specified quality to save disk space.

     * Returns a new temporary File, or the original file if compression isn't applicable.

     */

    private File compressImage(File inputFile, String mimeType, String originalName) {

        // Only attempt to compress JPEGs

        if (!"image/jpeg".equals(mimeType) && !"image/jpg".equals(mimeType)) {

            return inputFile;

        }

        try {

            BufferedImage image = ImageIO.read(inputFile);

            if (image == null) {

                return inputFile;

            }

            // Create a temp file for the compressed output

            File compressedFile = File.createTempFile("compressed_", "_" + originalName);

            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");

            if (!writers.hasNext()) {

                throw new IllegalStateException("No writers found for jpg");

            }

            ImageWriter writer = writers.next();

            try (FileOutputStream fos = new FileOutputStream(compressedFile);

                 ImageOutputStream ios = ImageIO.createImageOutputStream(fos)) {

                writer.setOutput(ios);

                ImageWriteParam param = writer.getDefaultWriteParam();

                if (param.canWriteCompressed()) {

                    param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);

                    // Set quality here: 0.7f is 70% quality (good balance of size and visuals)

                    param.setCompressionQuality(0.7f); 

                }

                writer.write(null, new IIOImage(image, null, null), param);

            } finally {

                writer.dispose();

            }

            return compressedFile;

        } catch (Exception e) {

            _log.error("[Carousel] Failed to compress image: " + originalName, e);

        }

        // Fallback to original file if compression fails

        return inputFile; 

    }

    /**

     * Robust DL folder getter/creator:

     * - list children via DLFolderLocalService.getFolders(repositoryId, parentFolderId)

     * - if not found, call DLAppLocalService.addFolder(...)

     * - if addFolder races, re-list and recover

     */

    private long getOrCreateDLFolderUsingDLApp(long repositoryId, long parentFolderId, String folderName, long userId, ServiceContext sc) throws PortalException {

        _log.debug("[Carousel] getOrCreateDLFolderUsingDLApp repo=" + repositoryId + " parent=" + parentFolderId + " name=" + folderName);

        try {

            List<DLFolder> dlFolders = _dlFolderLocalService.getFolders(repositoryId, parentFolderId);

            for (DLFolder df : dlFolders) {

                if (folderName.equals(df.getName())) {

                    _log.info("[Carousel] Found existing DL folder: id=" + df.getFolderId());

                    return df.getFolderId();

                }

            }

            _log.info("[Carousel] DL folder not found under parent; creating: " + folderName);

            com.liferay.portal.kernel.repository.model.Folder created;

            try {

                created = _dlAppLocalService.addFolder(

                        null, // externalReferenceCode

                        userId,

                        repositoryId,

                        parentFolderId,

                        folderName,

                        "Auto-created by Carousel upload",

                        sc);

            } catch (Exception addEx) {

                _log.warn("[Carousel] addFolder threw, attempting re-fetch (possible race): " + addEx.getMessage(), addEx);

                // re-list to see if folder was created by another thread

                List<DLFolder> dlFolders2 = _dlFolderLocalService.getFolders(repositoryId, parentFolderId);

                for (DLFolder df : dlFolders2) {

                    if (folderName.equals(df.getName())) {

                        _log.info("[Carousel] After race, found existing DL folder: id=" + df.getFolderId());

                        return df.getFolderId();

                    }

                }

                _log.error("[Carousel] Could not create or find DL folder after addFolder failure", addEx);

                throw new PortalException(addEx);

            }

            _log.info("[Carousel] Created DL folder id=" + created.getFolderId());

            return created.getFolderId();

        } catch (PortalException pe) {

            _log.error("[Carousel] PortalException while getting/creating DL folder", pe);

            throw pe;

        } catch (Throwable t) {

            _log.error("[Carousel] Unexpected error while creating/getting DL folder", t);

            throw new PortalException(t);

        }

    }

    private long getOrCreateJournalFolder(long groupId, long parentFolderId, String folderName, long userId, ServiceContext sc) throws PortalException {

        List<com.liferay.journal.model.JournalFolder> folders = _journalFolderLocalService.getFolders(groupId, parentFolderId);

        for (com.liferay.journal.model.JournalFolder f : folders) {

            if (folderName.equals(f.getName())) {

                _log.info("[Carousel] Found existing JournalFolder: id=" + f.getFolderId());

                return f.getFolderId();

            }

        }

        com.liferay.journal.model.JournalFolder created = _journalFolderLocalService.addFolder(null, userId, groupId, parentFolderId, folderName, "Auto-created folder", sc);

        _log.info("[Carousel] Created JournalFolder id=" + created.getFolderId());

        return created.getFolderId();

    }

    /**

     * Create a JournalArticle from DDMStructure-based XML so DDM fields are populated.

     */

    private void createArticleFromStructure(long userId, long groupId, long folderId, String title,

                                            FileEntry fe, Date visibleUntil,Date visibleInMemoryLaneUntil, boolean isCover, boolean allowDownloads,

                                            Locale locale, ServiceContext sc) throws PortalException {

        long classNameId = PortalUtil.getClassNameId(JournalArticle.class.getName());

        DDMStructure ddmStructure = _ddmStructureLocalService.fetchStructure(groupId, classNameId, STRUCTURE_KEY);

        if (ddmStructure == null) {

            _log.error("[Carousel] DDM structure not found for key: " + STRUCTURE_KEY);

            throw new PortalException("DDM Structure missing: " + STRUCTURE_KEY);

        }

        String contentXml = buildXmlFromStructure(ddmStructure.getDDMForm(), locale, fe, visibleUntil,visibleInMemoryLaneUntil, isCover, allowDownloads);

        Map<Locale, String> titleMap = new HashMap<>();

        titleMap.put(locale, title);

        Map<Locale, String> descMap = new HashMap<>();

        descMap.put(locale, "Carousel image");

        long ddmStructureId = ddmStructure.getStructureId();

        String ddmTemplateKey = "";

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

        _log.info("[Carousel] Journal Article created: " + title);

    }

    private String buildXmlFromStructure(DDMForm ddmForm, Locale locale, FileEntry fe, Date visibleUntil, Date visibleInMemoryLaneUntil, boolean isCover, boolean allowDownloads) {

        String defaultLangId = locale.toString();

        JSONObject jsonImg = JSONFactoryUtil.createJSONObject();

        jsonImg.put("groupId", fe.getGroupId());

        jsonImg.put("uuid", fe.getUuid());

        jsonImg.put("version", "1.0");

        Map<String, String> values = new HashMap<>();

        values.put("image", jsonImg.toString());

        values.put("visibleUntil", (visibleUntil != null) ? new SimpleDateFormat("yyyy-MM-dd").format(visibleUntil) : "");

        values.put("coverImage", isCover ? "true" : "false");

        values.put("allowDownloads", allowDownloads ? "true" : "false");

        values.put("VisibleInMemoryLaneUntil", (visibleInMemoryLaneUntil != null) ? new SimpleDateFormat("yyyy-MM-dd").format(visibleInMemoryLaneUntil) : "");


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

            String val = values.getOrDefault(ref, "");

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
 