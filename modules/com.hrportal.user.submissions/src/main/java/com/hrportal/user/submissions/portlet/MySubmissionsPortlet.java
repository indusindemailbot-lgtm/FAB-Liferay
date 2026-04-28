package com.hrportal.user.submissions.portlet;

import com.liferay.journal.model.JournalArticle;
import com.liferay.journal.service.JournalArticleLocalService;

import com.liferay.portal.kernel.portlet.bridges.mvc.MVCPortlet;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.kernel.xml.Document;
import com.liferay.portal.kernel.xml.Element;
import com.liferay.portal.kernel.xml.SAXReaderUtil;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        "javax.portlet.display-name=My Submissions",
        "javax.portlet.init-param.template-path=/",
        "javax.portlet.init-param.view-template=/view.jsp",
        "javax.portlet.name=com_hrportal_user_submissions_MySubmissionsPortlet",
        "javax.portlet.security-role-ref=power-user,user"
    },
    service = Portlet.class
)
public class MySubmissionsPortlet extends MVCPortlet {

    private static final Log _log = LogFactoryUtil.getLog(MySubmissionsPortlet.class);

    // HARD–CODED STRUCTURE KEYS (adjust if needed)
    private static final String APPRECIATION_STRUCTURE_KEY = "33101";
    private static final String RNR_STRUCTURE_KEY          = "44815";

    @Reference
    private JournalArticleLocalService _journalArticleLocalService;

    @Override
    public void doView(RenderRequest req, RenderResponse res)
            throws IOException, PortletException {

        ThemeDisplay td = (ThemeDisplay) req.getAttribute(WebKeys.THEME_DISPLAY);

        if (td == null || !td.isSignedIn()) {
            super.doView(req, res);
            return;
        }

        long groupId = td.getScopeGroupId();
        String currentScreenName = td.getUser().getScreenName();
        String currentScreenNameLower = (currentScreenName != null)
                ? currentScreenName.toLowerCase()
                : "";

        List<Map<String, Object>> rows = new ArrayList<>();

        try {
            List<JournalArticle> all = _journalArticleLocalService.getArticles(groupId);

            for (JournalArticle article : all) {

                String structureKey = article.getDDMStructureKey();

                // Only our two structures
                if (!APPRECIATION_STRUCTURE_KEY.equals(structureKey)
                        && !RNR_STRUCTURE_KEY.equals(structureKey)) {
                    continue;
                }

                int status = article.getStatus();
                if (!isSupportedStatus(status)) continue;

                // submitterScreenName field in both structures
                String submitter = readField(article, "submitterScreenName");
                if (Validator.isNull(submitter)) continue;

                if (!submitter.toLowerCase().equals(currentScreenNameLower)) continue;

                // Determine type via "nominationFor"
                boolean isRnr = Validator.isNotNull(readField(article, "nominationFor"));

                String employeeName;
                if (isRnr) {
                    employeeName = readField(article, "employeeName");
                } else {
                    employeeName = readField(article, "appreciationFor");
                    if (Validator.isNull(employeeName)) {
                        employeeName = readField(article, "employeeName");
                    }
                }

                Map<String, Object> row = new HashMap<>();
                row.put("employeeName", safe(employeeName));
                row.put("type", isRnr ? "RNR Nomination" : "Customer Appreciation");
                row.put("createdDate", article.getCreateDate());
                row.put("statusLabel", toStatusLabel(status));

                rows.add(row);
            }

        } catch (Exception e) {
            _log.error("[MySubmissionsPortlet] Error building list", e);
        }

        req.setAttribute("mySubmissionsRows", rows);
        req.setAttribute("currentScreenName", currentScreenName);

        super.doView(req, res);
    }

    // -------------------- Utils ---------------------

    private boolean isSupportedStatus(int s) {
        return s == WorkflowConstants.STATUS_APPROVED ||
               s == WorkflowConstants.STATUS_DENIED ||
               s == WorkflowConstants.STATUS_DRAFT ||
               s == WorkflowConstants.STATUS_PENDING;
    }

    private String toStatusLabel(int s) {
        if (s == WorkflowConstants.STATUS_APPROVED) return "Approved";
        if (s == WorkflowConstants.STATUS_DENIED)   return "Rejected";
        return "Pending"; // draft or pending or anything else
    }

    private String readField(JournalArticle article, String fieldRef) {
        try {
            String xml = article.getContentByLocale(article.getDefaultLanguageId());
            if (Validator.isNull(xml)) return "";

            Document doc = SAXReaderUtil.read(xml);
            Element root = doc.getRootElement();
            return search(root, fieldRef);
        } catch (Exception e) {
            _log.warn("Failed to read field '" + fieldRef +
                      "' from articleId=" + article.getArticleId(), e);
        }
        return "";
    }

    private String search(Element parent, String ref) {
        @SuppressWarnings("unchecked")
        List<Element> children = parent.elements("dynamic-element");
        for (Element child : children) {
            String fr = child.attributeValue("field-reference");
            if (ref.equals(fr)) {
                Element dc = child.element("dynamic-content");
                return dc != null ? dc.getText() : "";
            }
            String result = search(child, ref);
            if (result != null && !result.isEmpty()) return result;
        }
        return "";
    }

    private String safe(String s) { return s == null ? "" : s; }
}
