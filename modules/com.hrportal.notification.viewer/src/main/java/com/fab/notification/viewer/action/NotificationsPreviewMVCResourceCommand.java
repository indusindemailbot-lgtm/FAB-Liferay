package com.fab.notification.viewer.action;

import com.liferay.asset.kernel.model.AssetEntry;
import com.liferay.asset.kernel.service.AssetEntryLocalServiceUtil;
import com.liferay.journal.model.JournalArticle;
import com.liferay.journal.service.JournalArticleLocalServiceUtil;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.UserNotificationEvent;
import com.liferay.portal.kernel.portlet.bridges.mvc.BaseMVCResourceCommand;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCResourceCommand;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.service.UserNotificationEventLocalService;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.kernel.xml.Document;
import com.liferay.portal.kernel.xml.Element;
import com.liferay.portal.kernel.xml.SAXReaderUtil;

import java.io.PrintWriter;
import java.util.List;

import javax.portlet.ResourceRequest;
import javax.portlet.ResourceResponse;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * Preview endpoint for notifications:
 *  - Finds the related JournalArticle
 *  - Parses article XML and returns a fields map
 *  - Logs dynamic-element mappings so JS can map RNR/Appreciation fields cleanly
 */
@Component(
    property = {
        "javax.portlet.name=notifications_viewer_portlet",
        "mvc.command.name=/notifications/preview"
    },
    service = MVCResourceCommand.class
)
public class NotificationsPreviewMVCResourceCommand extends BaseMVCResourceCommand {

    private static final Log _log = LogFactoryUtil.getLog(NotificationsPreviewMVCResourceCommand.class);

    @Reference
    private UserNotificationEventLocalService _userNotificationEventLocalService;

    @Override
    protected void doServeResource(ResourceRequest resourceRequest, ResourceResponse resourceResponse) throws Exception {

        ThemeDisplay themeDisplay = (ThemeDisplay) resourceRequest.getAttribute(WebKeys.THEME_DISPLAY);
        long eventId = ParamUtil.getLong(resourceRequest, "eventId", 0L);

        JSONObject result = JSONFactoryUtil.createJSONObject();

        try {
            if (eventId <= 0) {
                result.put("ok", false);
                result.put("error", "missing-eventId");
                writeJson(resourceResponse, result);
                return;
            }

            UserNotificationEvent event =
                _userNotificationEventLocalService.fetchUserNotificationEvent(eventId);

            if (event == null) {
                _log.warn("[Preview] event not found for eventId=" + eventId);
                result.put("ok", false);
                result.put("error", "event-not-found");
                writeJson(resourceResponse, result);
                return;
            }

            if (event.getUserId() != themeDisplay.getUserId()) {
                _log.warn("[Preview] user " + themeDisplay.getUserId()
                    + " attempted to preview eventId=" + eventId
                    + " which belongs to userId=" + event.getUserId());
                result.put("ok", false);
                result.put("error", "unauthorized");
                writeJson(resourceResponse, result);
                return;
            }

            String payloadStr = event.getPayload();
            if (Validator.isNull(payloadStr)) {
                _log.warn("[Preview] empty payload for eventId=" + eventId);
                result.put("ok", false);
                result.put("error", "empty-payload");
                writeJson(resourceResponse, result);
                return;
            }

            JSONObject payload = JSONFactoryUtil.createJSONObject(payloadStr);

            // ---- workflowTaskId (for 3-dot menu) ----
            long workflowTaskId = payload.getLong("workflowTaskId", payload.getLong("workflowtaskid", 0L));
            if (workflowTaskId == 0 && payload.has("workflowContext")) {
                try {
                    Object wcObj = payload.get("workflowContext");
                    JSONObject wc = null;
                    if (wcObj instanceof JSONObject) {
                        wc = (JSONObject) wcObj;
                    } else {
                        wc = JSONFactoryUtil.createJSONObject(String.valueOf(wcObj));
                    }
                    workflowTaskId = wc.getLong("workflowTaskId", wc.getLong("workflowtaskid", 0L));
                } catch (Exception e) {
                    _log.warn("[Preview] failed to parse nested workflowContext for eventId=" + eventId, e);
                }
            }
            result.put("workflowTaskId", workflowTaskId);

            // ---- ARTICLE LOOKUP ----
            long classPK = payload.getLong("classPK", 0L);
            long entryClassPK = payload.getLong("entryClassPK", 0L);
            long resourcePrimKey = payload.getLong(
                "resourcePrimKey",
                payload.getLong("resourcePrimkey", 0L)
            );
            String entryClassName = payload.getString("entryClassName", payload.getString("entryClass", ""));

            _log.info("[Preview] invoked. eventId=" + eventId
                    + ", classPK=" + classPK
                    + ", entryClassPK=" + entryClassPK
                    + ", resourcePrimKey=" + resourcePrimKey
                    + ", entryClassName=" + entryClassName
                    + ", user=" + themeDisplay.getUserId());

            JournalArticle article = null;

            // 1) Treat entryClassPK as JournalArticle primary key (ID)
            if (entryClassPK > 0) {
                try {
                    article = JournalArticleLocalServiceUtil.fetchArticle(entryClassPK);
                    if (article != null) {
                        _log.info("[Preview] article found via entryClassPK as PK="
                                + entryClassPK + " => articleId=" + article.getArticleId()
                                + ", id(PK)=" + article.getId()
                                + ", resourcePrimKey=" + article.getResourcePrimKey());
                    } else {
                        _log.warn("[Preview] fetchArticle(entryClassPK as PK=" + entryClassPK + ") returned null");
                    }
                } catch (Exception e) {
                    _log.warn("[Preview] fetchArticle(entryClassPK as PK=" + entryClassPK + ") threw exception", e);
                }
            }

            // 2) If still null, treat classPK as primary key
            if (article == null && classPK > 0) {
                try {
                    article = JournalArticleLocalServiceUtil.fetchArticle(classPK);
                    if (article != null) {
                        _log.info("[Preview] article found via classPK as PK="
                                + classPK + " => articleId=" + article.getArticleId()
                                + ", id(PK)=" + article.getId()
                                + ", resourcePrimKey=" + article.getResourcePrimKey());
                    } else {
                        _log.warn("[Preview] fetchArticle(classPK as PK=" + classPK + ") returned null");
                    }
                } catch (Exception e) {
                    _log.warn("[Preview] fetchArticle(classPK as PK=" + classPK + ") threw exception", e);
                }
            }

            // 3) Fallback: treat resourcePrimKey as the classic JournalArticle resourcePrimKey
            if (article == null && resourcePrimKey > 0) {
                try {
                    article = JournalArticleLocalServiceUtil.fetchLatestArticle(resourcePrimKey);
                    if (article != null) {
                        _log.info("[Preview] article found via resourcePrimKey="
                                + resourcePrimKey + " => articleId=" + article.getArticleId()
                                + ", id(PK)=" + article.getId()
                                + ", resourcePrimKey=" + article.getResourcePrimKey());
                    } else {
                        _log.warn("[Preview] fetchLatestArticle(resourcePrimKey="
                                + resourcePrimKey + ") returned null");
                    }
                } catch (Exception e) {
                    _log.warn("[Preview] getLatestArticle(resourcePrimKey="
                            + resourcePrimKey + ") failed", e);
                }
            }

            // 4) (Optional) last-resort: if entryClassName == JournalArticle, try AssetEntry lookups
            if (article == null && Validator.isNotNull(entryClassName)
                    && entryClassName.contains("JournalArticle") && entryClassPK > 0) {
                try {
                    AssetEntry ae = AssetEntryLocalServiceUtil.fetchEntry(entryClassName, entryClassPK);
                    if (ae != null) {
                        long aeClassPK = ae.getClassPK();
                        _log.info("[Preview] AssetEntry found for entryClassPK="
                                + entryClassPK + ", ae.classPK=" + aeClassPK);
                        article = JournalArticleLocalServiceUtil.fetchArticle(aeClassPK);
                        if (article != null) {
                            _log.info("[Preview] article found via AssetEntry.classPK="
                                    + aeClassPK + " => articleId=" + article.getArticleId()
                                    + ", id(PK)=" + article.getId()
                                    + ", resourcePrimKey=" + article.getResourcePrimKey());
                        } else {
                            _log.warn("[Preview] fetchArticle(ae.classPK=" + aeClassPK + ") returned null");
                        }
                    } else {
                        _log.warn("[Preview] AssetEntryLocalServiceUtil.fetchEntry("
                                + entryClassName + ", " + entryClassPK + ") returned null");
                    }
                } catch (Exception e) {
                    _log.warn("[Preview] AssetEntry-based lookup failed", e);
                }
            }

            // If still nothing, bail out with debugging info
            if (article == null) {
                _log.error("[Preview] FINAL FAIL: no article found. classPK="
                    + classPK + ", entryClassPK=" + entryClassPK
                    + ", resourcePrimKey=" + resourcePrimKey
                    + ", entryClassName=" + entryClassName);
                result.put("ok", false);
                result.put("error", "article-not-found");
                result.put("classPK", String.valueOf(classPK));
                result.put("entryClassPK", String.valueOf(entryClassPK));
                result.put("resourcePrimKey", String.valueOf(resourcePrimKey));
                writeJson(resourceResponse, result);
                return;
            }

            // ---- PERMISSION CHECK ----
            PermissionChecker permissionChecker = themeDisplay.getPermissionChecker();
            boolean hasView = false;
            try {
                hasView = permissionChecker.hasPermission(
                    article.getGroupId(),
                    JournalArticle.class.getName(),
                    String.valueOf(article.getResourcePrimKey()),
                    ActionKeys.VIEW
                );
            } catch (Throwable t) {
                _log.warn("[Preview] Permission check failed; denying by default", t);
                hasView = false;
            }

            if (!hasView) {
                _log.warn("[Preview] forbidden: userId=" + themeDisplay.getUserId()
                    + " cannot VIEW articleId=" + article.getArticleId()
                    + " (resourcePrimKey=" + article.getResourcePrimKey() + ")");
                result.put("ok", false);
                result.put("error", "forbidden");
                writeJson(resourceResponse, result);
                return;
            }

            // ---- BUILD RESPONSE ----
            String title;
            try {
                title = article.getTitle(themeDisplay.getLocale());
            } catch (Exception e) {
                title = article.getArticleId();
            }

            result.put("ok", true);
            result.put("title", title);
            result.put("articleId", article.getArticleId());
            result.put("resourcePrimKey", article.getResourcePrimKey());
            result.put("status", article.getStatus());

            String xml = article.getContent();
            JSONObject fieldsJson = JSONFactoryUtil.createJSONObject();

            if (Validator.isNotNull(xml)) {
                try {
                    Document doc = SAXReaderUtil.read(xml);
                    Element root = doc.getRootElement();

                    @SuppressWarnings("unchecked")
                    List<Element> dynElems = root.elements("dynamic-element");

                    _log.info("[Preview] dynamic-element count=" + (dynElems != null ? dynElems.size() : 0));

                    JSONObject jsMapSuggestion = JSONFactoryUtil.createJSONObject();
                    JSONObject jsSamples = JSONFactoryUtil.createJSONObject();

                    if (dynElems != null) {
                        for (Element el : dynElems) {
                            String name = el.attributeValue("name");
                            String fieldRef = el.attributeValue("field-reference");
                            if (Validator.isNull(fieldRef)) {
                                fieldRef = name;
                            }

                            Element dc = el.element("dynamic-content");
                            String value = (dc != null) ? dc.getTextTrim() : "";

                            _log.info("[Preview-FIELD] name=" + name
                                + " | fieldRef=" + fieldRef
                                + " | value=" + value);

                            if (Validator.isNotNull(value)) {
                                // expose both ref and raw name for JS
                                fieldsJson.put(fieldRef, value);
                                fieldsJson.put(name, value);

                                jsMapSuggestion.put(name, fieldRef);
                                if (!jsSamples.has(fieldRef)) {
                                    jsSamples.put(fieldRef, value);
                                }
                            }
                        }
                    }

                    _log.info("[Preview-FIELDS] JS-friendly fieldMap suggestion: "
                            + jsMapSuggestion.toString());
                    _log.info("[Preview-FIELDS] Field samples (fieldReference -> sampleValue): "
                            + jsSamples.toString());

                } catch (Throwable t) {
                    _log.warn("[Preview] Failed to parse JournalArticle XML for articleId="
                        + article.getArticleId(), t);
                    fieldsJson.put("rawContent", xml);
                }
            }

            result.put("fields", fieldsJson);

            _log.info("[Preview] success for articleId=" + article.getArticleId()
                + " (resourcePrimKey=" + article.getResourcePrimKey() + ")");

            writeJson(resourceResponse, result);

        } catch (Throwable t) {
            _log.error("[Preview] internal error", t);
            try {
                result.put("ok", false);
                result.put("error", "internal");
                result.put("message", t.getMessage());
                writeJson(resourceResponse, result);
            } catch (Exception ignored) {}
        }
    }

    private void writeJson(ResourceResponse resourceResponse, JSONObject json) throws Exception {
        resourceResponse.setContentType("application/json");
        try (PrintWriter writer = resourceResponse.getWriter()) {
            writer.print(json.toString());
        }
    }
}
