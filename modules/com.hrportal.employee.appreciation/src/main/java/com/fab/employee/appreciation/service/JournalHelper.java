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

import com.liferay.portal.kernel.service.UserLocalService;

import com.liferay.portal.kernel.model.User;

import com.liferay.portal.kernel.util.LocaleUtil;

import com.liferay.portal.kernel.util.PortalUtil;

import com.liferay.portal.kernel.util.Validator;

import com.liferay.portal.kernel.uuid.PortalUUIDUtil;

import com.liferay.portal.kernel.workflow.WorkflowConstants;

import com.liferay.portal.kernel.xml.Document;

import com.liferay.portal.kernel.xml.Element;

import com.liferay.portal.kernel.xml.SAXReaderUtil;

import java.util.HashMap;

import java.util.List;

import java.util.Locale;

import java.util.Map;

import java.util.Optional;

import org.osgi.service.component.annotations.Component;

import org.osgi.service.component.annotations.Reference;

@Component(service = JournalHelper.class, immediate = true)

public class JournalHelper {

    private static final Log _log = LogFactoryUtil.getLog(JournalHelper.class);

    @Reference

    private JournalFolderLocalService journalFolderLocalService;

    @Reference

    private JournalArticleService journalArticleService;

    @Reference

    private DDMStructureLocalService ddmStructureLocalService;

    @Reference

    private UserLocalService _userLocalService;

    @Reference

    private DbLookupService _db;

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

            String submitterScreenName,

            String attachment1Url,

            String attachment1Name,

            String attachment1FileEntryId,

            String attachment2Url,

            String attachment2Name,

            String attachment2FileEntryId,

            ServiceContext sc) throws PortalException {

        _log.info("createCustomerDelightArticle START (emp=" + employeeId + ")");

        long folderId = getOrCreateFolder(userId, groupId, folderName, sc);

        long classNameId = PortalUtil.getClassNameId(JournalArticle.class.getName());

        DDMStructure structure =

                ddmStructureLocalService.fetchStructure(groupId, classNameId, ddmStructureKey);

        if (structure == null) {

            throw new PortalException("DDM Structure not found: " + ddmStructureKey);

        }

        Locale defaultLocale = (sc.getLocale() != null) ? sc.getLocale() : LocaleUtil.getDefault();

        String defaultLangId = LocaleUtil.toLanguageId(defaultLocale);

        Map<String, String> values = new HashMap<>();

        values.put("employeeId", safe(employeeId));

        values.put("employeeName", safe(appreciationFor));

        values.put("appreciationFor", safe(appreciationFor));

        values.put("description", safe(description));

        values.put("from", safe(fromName));

        values.put("designation", safe(designation));

        values.put("employeeEmail", safe(employeeEmail));

        values.put("managerId", safe(managerId));

        values.put("submitterScreenName", safe(submitterScreenName));

        values.put("attachment1Url", safe(attachment1Url));

        values.put("attachment1Name", safe(attachment1Name));

        values.put("attachment1FileEntryId", safe(attachment1FileEntryId));

        values.put("attachment2Url", safe(attachment2Url));

        values.put("attachment2Name", safe(attachment2Name));

        values.put("attachment2FileEntryId", safe(attachment2FileEntryId));


        /*

         * ============================================

         * CHECK IF SUBMITTER IS THE EMPLOYEE'S MANAGER

         * ============================================

         */

        boolean isManagerSubmission = false;

        try {

           Optional<DbLookupService.EmployeeRecord> empRec =
            _db.findEmployeeById(employeeId);
            if (empRec.isPresent()) {
               String managerEmployeeId = empRec.get().managerId;
               _log.info("Manager employee code from DB = " + managerEmployeeId);
               _log.info("Submitting user's screenName = " + submitterScreenName);
               if (managerEmployeeId != null &&
                   managerEmployeeId.equals(submitterScreenName)) {
                   _log.info("Submitter is the employee's manager");
                   isManagerSubmission = true;
               }
            }  

        } catch (Exception e) {

            _log.error("Error determining manager submission", e);

        }


        /*

         * ============================================

         * SET WORKFLOW ACTION

         * ============================================

         */

        if (isManagerSubmission) {

            _log.info("Submission by manager → skipping workflow");

            sc.setWorkflowAction(WorkflowConstants.ACTION_PUBLISH);

        } else {

            _log.info("Submission by non-manager → sending to HR workflow");

            sc.setWorkflowAction(WorkflowConstants.ACTION_SAVE_DRAFT);

        }


        String contentXml =

                buildXmlFromStructure(structure.getDDMForm(), defaultLangId, values);


        Map<Locale, String> titleMap = new HashMap<>();

        titleMap.put(

                defaultLocale,

                "Appreciation – " + safe(appreciationFor) + " – " + safe(fromName));


        Map<Locale, String> descMap = new HashMap<>();

        descMap.put(defaultLocale, "Customer Delight appreciation item");


        String templateKey = (ddmTemplateKey == null) ? "" : ddmTemplateKey;


        JournalArticle article =

                journalArticleService.addArticle(

                        null,

                        groupId,

                        folderId,

                        titleMap,

                        descMap,

                        contentXml,

                        structure.getStructureId(),

                        templateKey,

                        sc);


        _log.info("createCustomerDelightArticle END → articleId=" + article.getArticleId());

        return article;

    }


    private String buildXmlFromStructure(

            DDMForm form, String langId, Map<String, String> values) {

        StringBuilder sb = new StringBuilder(2048);

        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");

        sb.append("<root available-locales=\"")

                .append(langId)

                .append("\" default-locale=\"")

                .append(langId)

                .append("\">");

        List<DDMFormField> roots = form.getDDMFormFields();

        for (DDMFormField root : roots) {

            writeFieldRecursive(sb, root, langId, values);

        }

        sb.append("</root>");

        return sb.toString();

    }


    private void writeFieldRecursive(

            StringBuilder sb,

            DDMFormField field,

            String langId,

            Map<String, String> values) {

        String name = field.getName();

        String ref = field.getFieldReference();

        if (Validator.isNull(ref)) {

            ref = name;

        }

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

            sb.append("<dynamic-content language-id=\"")

                    .append(langId)

                    .append("\"><![CDATA[")

                    .append(val)

                    .append("]]></dynamic-content>");

        } else {

            for (DDMFormField child : children) {

                writeFieldRecursive(sb, child, langId, values);

            }

        }

        sb.append("</dynamic-element>");

    }


    private long getOrCreateFolder(

            long userId,

            long groupId,

            String folderName,

            ServiceContext sc) throws PortalException {

        JournalFolder folder =

                journalFolderLocalService.fetchFolder(groupId, 0, folderName);

        if (folder != null) {

            return folder.getFolderId();

        }

        JournalFolder newFolder =

                journalFolderLocalService.addFolder(

                        null,

                        userId,

                        groupId,

                        0,

                        folderName,

                        "Auto-created by Appreciation module",

                        sc);

        return newFolder.getFolderId();

    }


    private static String escapeXml(String in) {

        if (in == null) {

            return "";

        }

        return in.replace("&", "&amp;")

                .replace("\"", "&quot;")

                .replace("<", "&lt;")

                .replace(">", "&gt;");

    }


    private static String safe(String s) {

        return Validator.isNotNull(s) ? s : "";

    }
    
    public String readFieldFromArticle(

    	    JournalArticle article, String fieldReference) {

    	    try {

    	        String defaultLanguageId = article.getDefaultLanguageId();

    	        String xml = article.getContentByLocale(defaultLanguageId);

    	        if (xml == null || xml.isEmpty()) {

    	            return "";

    	        }

    	        Document doc = SAXReaderUtil.read(xml);

    	        Element root = doc.getRootElement();

    	        List<Element> dynElems = root.elements("dynamic-element");

    	        for (Element de : dynElems) {

    	            String fr = de.attributeValue("field-reference");

    	            if (fieldReference.equals(fr)) {

    	                Element dc = de.element("dynamic-content");

    	                return (dc != null) ? dc.getText() : "";

    	            }

    	            String found =

    	                searchDynamicElementRecursive(de, fieldReference);

    	            if (found != null) {

    	                return found;

    	            }

    	        }

    	    } catch (Exception e) {

    	        _log.warn(

    	            "readFieldFromArticle parse failed for articleId=" +

    	            article.getArticleId(), e);

    	    }

    	    return "";

    	}


    	private String searchDynamicElementRecursive(

    	    Element parent, String fieldReference) {

    	    List<Element> children = parent.elements("dynamic-element");

    	    for (Element child : children) {

    	        String fr = child.attributeValue("field-reference");

    	        if (fieldReference.equals(fr)) {

    	            Element dc = child.element("dynamic-content");

    	            return (dc != null) ? dc.getText() : "";

    	        }

    	        String found =

    	            searchDynamicElementRecursive(child, fieldReference);

    	        if (found != null) {

    	            return found;

    	        }

    	    }

    	    return null;

    	}
    	 

}
 