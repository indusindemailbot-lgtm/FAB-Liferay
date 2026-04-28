package com.fab.employee.appreciation.service;

import com.liferay.dynamic.data.mapping.model.DDMForm;
import com.liferay.dynamic.data.mapping.model.DDMFormField;
import com.liferay.dynamic.data.mapping.model.DDMStructure;
import com.liferay.dynamic.data.mapping.service.DDMStructureLocalService;
import com.liferay.journal.model.JournalArticle;
import com.liferay.journal.model.JournalFolder;
import com.liferay.journal.service.JournalArticleService;
import com.liferay.journal.service.JournalFolderLocalService;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.uuid.PortalUUIDUtil;
import com.liferay.portal.kernel.xml.Document;
import com.liferay.portal.kernel.xml.Element;
import com.liferay.portal.kernel.xml.SAXReaderUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

@Component(service = JournalHelper.class, immediate = true)
public class JournalHelper {

    private static final Log _log = LogFactoryUtil.getLog(JournalHelper.class);

    @Reference private JournalFolderLocalService journalFolderLocalService;
    @Reference private JournalArticleService journalArticleService;
    @Reference private DDMStructureLocalService ddmStructureLocalService;

    /**
     * Create Customer Delight (Appreciation) article.
     * Stores designation + attachment URLs/IDs so ADT can render without services.
     */
    public JournalArticle createCustomerDelightArticle(
        long userId,
        long groupId,
        String folderName,
        String ddmStructureKey,
        String ddmTemplateKey,
        String employeeId,
        String appreciationFor,
        String description,
        String fromName,
        String employeeEmail,
        String managerId,
        String designation,
        // attachments
        String attachment1Url, String attachment1Name, String attachment1FileEntryId,
        String attachment2Url, String attachment2Name, String attachment2FileEntryId,
        ServiceContext sc
    ) throws PortalException {

        _log.info("createCustomerDelightArticle START (emp=" + employeeId + ")");

        long folderId = getOrCreateFolder(userId, groupId, folderName, sc);

        long classNameId = PortalUtil.getClassNameId(JournalArticle.class.getName());
        DDMStructure structure = ddmStructureLocalService.fetchStructure(groupId, classNameId, ddmStructureKey);
        if (structure == null) {
            throw new PortalException("DDM Structure not found: " + ddmStructureKey);
        }

        Locale defaultLocale = (sc.getLocale() != null) ? sc.getLocale() : LocaleUtil.getDefault();
        String defaultLangId = LocaleUtil.toLanguageId(defaultLocale);
        _log.info("Using defaultLangId=" + defaultLangId);

        Map<String, String> values = new HashMap<>();
        values.put("employeeId",          safe(employeeId));
        values.put("employeeName",        safe(appreciationFor)); // keep for compatibility
        values.put("appreciationFor",     safe(appreciationFor));
        values.put("description",         safe(description));
        values.put("from",                safe(fromName));
        values.put("designation",         safe(designation));
        values.put("employeeEmail",       safe(employeeEmail));
        values.put("managerId",           safe(managerId));

        // Attachment meta saved as simple text fields
        values.put("attachment1Url",         safe(attachment1Url));
        values.put("attachment1Name",        safe(attachment1Name));
        values.put("attachment1FileEntryId", safe(attachment1FileEntryId));

        values.put("attachment2Url",         safe(attachment2Url));
        values.put("attachment2Name",        safe(attachment2Name));
        values.put("attachment2FileEntryId", safe(attachment2FileEntryId));

        String contentXml = buildXmlFromStructure(structure.getDDMForm(), defaultLangId, values);

        if (_log.isInfoEnabled()) {
            _log.info("[JOURNAL-OUT] XML to store:\n" + contentXml);
        }

        Map<Locale, String> titleMap = new HashMap<>();
        titleMap.put(defaultLocale, "Appreciation – " + safe(appreciationFor) + " – " + safe(fromName));

        Map<Locale, String> descMap = new HashMap<>();
        descMap.put(defaultLocale, "Customer Delight appreciation item");

        String templateKey = (ddmTemplateKey == null) ? "" : ddmTemplateKey;

        JournalArticle article = journalArticleService.addArticle(
            null, groupId, folderId, titleMap, descMap,
            contentXml, structure.getStructureId(), templateKey, sc
        );

        try {
            String stored = article.getContentByLocale(defaultLangId);
            _log.info("[JOURNAL-IN] XML stored by Liferay:\n" + stored);
        } catch (Throwable t) {
            _log.warn("Could not read back stored content", t);
        }

        _log.info("createCustomerDelightArticle END → articleId=" + article.getArticleId());
        return article;
    }

    // Build XML strictly following the structure’s field tree
    private String buildXmlFromStructure(DDMForm form, String langId, Map<String, String> values) {
        StringBuilder sb = new StringBuilder(2048);
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        sb.append("<root available-locales=\"").append(langId)
          .append("\" default-locale=\"").append(langId).append("\">");

        List<DDMFormField> roots = form.getDDMFormFields();
        for (DDMFormField root : roots) {
            writeFieldRecursive(sb, root, langId, values);
        }

        sb.append("</root>");
        return sb.toString();
    }

    private void writeFieldRecursive(StringBuilder sb, DDMFormField field, String langId, Map<String, String> values) {
        String name = field.getName();                    // auto-generated name (Text123...)
        String ref  = field.getFieldReference();          // logical ref ("appreciationFor")
        if (Validator.isNull(ref)) ref = name;
        String type = Validator.isNotNull(field.getType()) ? field.getType() : "text";
        String instanceId = PortalUUIDUtil.generate().substring(0, 8);

        sb.append("<dynamic-element")
          .append(" name=\"").append(escapeXml(name)).append("\"")
          .append(" field-reference=\"").append(escapeXml(ref)).append("\"")
          .append(" type=\"").append(escapeXml(type)).append("\"")
          .append(" instance-id=\"").append(instanceId).append("\">");

        List<DDMFormField> children = field.getNestedDDMFormFields();
        boolean isLeaf = (children == null || children.isEmpty());

        if (isLeaf) {
            String val = values.getOrDefault(ref, "");
            sb.append("<dynamic-content language-id=\"").append(langId).append("\"><![CDATA[")
              .append(val)
              .append("]]></dynamic-content>");
        } else {
            for (DDMFormField child : children) {
                writeFieldRecursive(sb, child, langId, values);
            }
        }

        sb.append("</dynamic-element>");
    }

    private long getOrCreateFolder(long userId, long groupId, String folderName, ServiceContext sc)
        throws PortalException {

        JournalFolder folder = journalFolderLocalService.fetchFolder(groupId, 0, folderName);
        if (folder != null) return folder.getFolderId();

        JournalFolder newFolder = journalFolderLocalService.addFolder(
            null, userId, groupId, 0, folderName,
            "Auto-created by Appreciation module", sc);
        return newFolder.getFolderId();
    }

    private static String escapeXml(String in) {
        if (in == null) return "";
        return in.replace("&", "&amp;").replace("\"", "&quot;")
                 .replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String safe(String s) {
        return Validator.isNotNull(s) ? s : "";
    }

    /** Utility: read by field-reference (used by listeners if needed) */
    public String readFieldFromArticle(JournalArticle article, String fieldReference) {
        try {
            String defaultLanguageId = article.getDefaultLanguageId();
            String xml = article.getContentByLocale(defaultLanguageId);
            if (xml == null || xml.isEmpty()) return "";
            Document doc = SAXReaderUtil.read(xml);
            Element root = doc.getRootElement();

            @SuppressWarnings("unchecked")
            List<Element> dynElems = root.elements("dynamic-element");
            for (Element de : dynElems) {
                String fr = de.attributeValue("field-reference");
                if (fieldReference.equals(fr)) {
                    Element dc = de.element("dynamic-content");
                    return (dc != null) ? dc.getText() : "";
                }
                String found = searchDynamicElementRecursive(de, fieldReference);
                if (found != null) return found;
            }
        } catch (Exception e) {
            _log.warn("readFieldFromArticle parse failed for articleId=" + article.getArticleId(), e);
        }
        return "";
    }

    private String searchDynamicElementRecursive(Element parent, String fieldReference) {
        @SuppressWarnings("unchecked")
        List<Element> children = parent.elements("dynamic-element");
        for (Element child : children) {
            String fr = child.attributeValue("field-reference");
            if (fieldReference.equals(fr)) {
                Element dc = child.element("dynamic-content");
                return (dc != null) ? dc.getText() : "";
            }
            String found = searchDynamicElementRecursive(child, fieldReference);
            if (found != null) return found;
        }
        return null;
    }
}
