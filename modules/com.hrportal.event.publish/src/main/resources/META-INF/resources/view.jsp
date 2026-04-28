package com.fab.employee.mysubmissions.portlet;

import com.fab.employee.appreciation.constants.AppreciationPortletKeys;
import com.fab.employee.rnrnomination.constants.RNRNominationPortletKeys;

import com.liferay.journal.model.JournalArticle;
import com.liferay.journal.service.JournalArticleLocalService;

import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.PortletConstants;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCPortlet;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.kernel.xml.Document;
import com.liferay.portal.kernel.xml.Element;
import com.liferay.portal.kernel.xml.SAXReaderUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.portlet.Portlet;
import javax.portlet.PortletException;
import javax.portlet.RenderRequest;
import javax.portlet.RenderResponse;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

@Component(
    immediate = true,
    property = {
        "com.liferay.portlet.display-category=category.sample",
        "com.liferay.portlet.instanceable=true",
        "javax.portlet.display-name=My Appreciations & RNR",
        "javax.portlet.init-param.template-path=/",
        "javax.portlet.init-param.view-template=/view.jsp",
        "javax.portlet.name=com_fab_employee_mysubmissions_MySubmissionsPortlet",
        "javax.portlet.security-role-ref=power-user,user"
    },
    service = Portlet.class
)
public class MySubmissionsPortlet extends MVCPortlet {

    private static final Log _log = LogFactoryUtil.getLog(MySubmissionsPortlet.class);

    // Adjust this if you add a constant for RNR DDM structure key
    private static final String RNR_DDM_STRUCTURE_KEY = "44815"; // same as used in RNR createRnrNominationArticle

    @Reference
    private JournalArticleLocalService _journalArticleLocalService;

    @Override
    public void doView(RenderRequest renderRequest, RenderResponse renderResponse)
            throws IOException, PortletException {

        ThemeDisplay themeDisplay = (ThemeDisplay) renderRequest.getAttribute(WebKeys.THEME_DISPLAY);

        if (themeDisplay == null || !themeDisplay.isSignedIn()) {
            // just let view.jsp handle "not signed in" message
            super.doView(renderRequest, renderResponse);
            return;
        }

        long groupId = themeDisplay.getScopeGroupId();
        String currentScreenName = themeDisplay.getUser().getScreenName();
        String currentScreenNameLower = currentScreenName != null
                ? currentScreenName.toLowerCase()
                : "";

        if (_log.isInfoEnabled()) {
            _log.info("[MySubmissionsPortlet] groupId=" + groupId
                    + ", currentScreenName=" + currentScreenName);
        }

        List<SubmissionRow> rows = new ArrayList<>();

        try {
            // Fetch all articles in this site. For more performance, you can switch to DynamicQuery
            List<JournalArticle> allArticles =
                    _journalArticleLocalService.getArticles(groupId);

            for (JournalArticle article : allArticles) {
                int status = article.getStatus();

                // Only consider known workflow statuses
                if (!isSupportedStatus(status)) {
                    continue;
                }

                String ddmStructureKey = article.getDDMStructureKey();

                // Filter by our two structures only
                if (!AppreciationPortletKeys.DDM_STRUCTURE_KEY.equals(ddmStructureKey)
                        && !RNR_DDM_STRUCTURE_KEY.equals(ddmStructureKey)) {
                    continue;
                }

                // Read submitterScreenName from the article XML
                String submitter = readFieldFromArticle(article, "submitterScreenName");

                if (Validator.isNull(submitter)) {
                    // If needed, you can add fallback on article.getUserId() here
                    continue;
                }

                if (!currentScreenNameLower.equals(submitter.toLowerCase())) {
                    continue; // not submitted by current user
                }

                // Now we know: this article belongs to current user & right structure

                // Determine type: if "nominationFor" present => RNR, else Appreciation
                String nominationFor = readFieldFromArticle(article, "nominationFor");
                boolean isRnr = Validator.isNotNull(nominationFor);

                String typeLabel = isRnr ? "RNR Nomination" : "Customer Appreciation";

                // Employee Name:
                //  - RNR: employeeName
                //  - Appreciation: appreciationFor
                String employeeName = null;
                if (isRnr) {
                    employeeName = readFieldFromArticle(article, "employeeName");
                } else {
                    employeeName = readFieldFromArticle(article, "appreciationFor");
                    if (Validator.isNull(employeeName)) {
                        // fallback if old structure used "employeeName"
                        employeeName = readFieldFromArticle(article, "employeeName");
                    }
                }

                // Date of submission
                Date createdDate = article.getCreateDate();

                // Status label
                String statusLabel = toStatusLabel(status);

                rows.add(new SubmissionRow(
                        safe(employeeName),
                        typeLabel,
                        createdDate,
                        statusLabel
                ));
            }

        } catch (Exception e) {
            _log.error("[MySubmissionsPortlet] Error while building submissions list", e);
        }

        renderRequest.setAttribute("mySubmissionsRows", rows);
        renderRequest.setAttribute("currentScreenName", currentScreenName);

        super.doView(renderRequest, renderResponse);
    }

    private boolean isSupportedStatus(int status) {
        return status == WorkflowConstants.STATUS_APPROVED
                || status == WorkflowConstants.STATUS_DENIED
                || status == WorkflowConstants.STATUS_DRAFT
                || status == WorkflowConstants.STATUS_PENDING;
    }

    private String toStatusLabel(int status) {
        if (status == WorkflowConstants.STATUS_APPROVED) {
            return "Approved";
        } else if (status == WorkflowConstants.STATUS_DENIED) {
            return "Rejected";
        } else if (status == WorkflowConstants.STATUS_DRAFT
                || status == WorkflowConstants.STATUS_PENDING) {
            return "Pending";
        }
        // default / safety net
        return "Pending";
    }

    /**
     * Utility: read a field value from a JournalArticle's content XML by field-reference.
     * Returns empty string if not found or on error.
     */
    private String readFieldFromArticle(JournalArticle article, String fieldReference) {
        try {
            String defaultLanguageId = article.getDefaultLanguageId();
            String xml = article.getContentByLocale(defaultLanguageId);

            if (xml == null || xml.isEmpty()) {
                return "";
            }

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
                if (found != null) {
                    return found;
                }
            }
        } catch (Exception e) {
            _log.warn("readFieldFromArticle parse failed for articleId=" + article.getArticleId()
                    + ", fieldReference=" + fieldReference, e);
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

    private String safe(String s) {
        return (s != null) ? s : "";
    }

    // Simple DTO for the table
    public static class SubmissionRow {
        private final String employeeName;
        private final String type;
        private final Date createdDate;
        private final String statusLabel;

        public SubmissionRow(String employeeName, String type, Date createdDate, String statusLabel) {
            this.employeeName = employeeName;
            this.type = type;
            this.createdDate = createdDate;
            this.statusLabel = statusLabel;
        }

        public String getEmployeeName() {
            return employeeName;
        }

        public String getType() {
            return type;
        }

        public Date getCreatedDate() {
            return createdDate;
        }

        public String getStatusLabel() {
            return statusLabel;
        }
    }
}
