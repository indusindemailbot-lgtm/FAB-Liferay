package com.fab.notification.viewer.action;

import com.liferay.asset.kernel.model.AssetEntry;
import com.liferay.asset.kernel.service.AssetEntryLocalServiceUtil;
import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.json.JSONException;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.UserNotificationEvent;
import com.liferay.portal.kernel.portlet.bridges.mvc.BaseMVCResourceCommand;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCResourceCommand;
import com.liferay.portal.kernel.service.UserNotificationEventLocalService;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.kernel.util.Validator;

import java.io.PrintWriter;
import java.net.URLEncoder;
import java.util.Iterator;

import javax.portlet.ResourceRequest;
import javax.portlet.ResourceResponse;
import javax.servlet.http.HttpServletRequest;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * Open notification and return a redirect to the canonical Liferay workflow view URL:
 *   /manage/-/my_workflow_tasks/view/{workflowTaskId}?_com_liferay_portal_workflow_task_web_portlet_MyWorkflowTaskPortlet_workflowTaskId={workflowTaskId}
 *
 * This ensures the client receives a short direct URL (same behaviour as original code).
 */
@Component(
    property = {
        "javax.portlet.name=notifications_viewer_portlet",
        "mvc.command.name=/notifications/open"
    },
    service = MVCResourceCommand.class
)
public class NotificationsOpenMVCResourceCommand extends BaseMVCResourceCommand {

    private static final Log _log = LogFactoryUtil.getLog(NotificationsOpenMVCResourceCommand.class);

    @Reference
    private UserNotificationEventLocalService _userNotificationEventLocalService;

    @Override
    protected void doServeResource(ResourceRequest resourceRequest, ResourceResponse resourceResponse) throws Exception {

        ThemeDisplay themeDisplay = (ThemeDisplay) resourceRequest.getAttribute(WebKeys.THEME_DISPLAY);

        String eventIdParam = ParamUtil.getString(resourceRequest, "eventId");

        if (Validator.isNull(eventIdParam)) {
            JSONObject debug = JSONFactoryUtil.createJSONObject();
            debug.put("error", "missing eventId (failed namespacing/ParamUtil)");
            try {
                HttpServletRequest httpReq = PortalUtil.getHttpServletRequest(resourceRequest);
                if (httpReq != null) {
                    debug.put("queryString", String.valueOf(httpReq.getQueryString()));
                }
            } catch (Exception ignored) {
            }
            writeJson(resourceResponse, debug);
            return;
        }

        long eventId = 0L;
        try {
            eventId = Long.parseLong(eventIdParam);
        } catch (Exception e) {
            JSONObject debug = JSONFactoryUtil.createJSONObject();
            debug.put("error", "invalid eventId format");
            debug.put("eventIdParam", eventIdParam);
            writeJson(resourceResponse, debug);
            return;
        }

        UserNotificationEvent event = _userNotificationEventLocalService.fetchUserNotificationEvent(eventId);

        if (event == null) {
            JSONObject debug = JSONFactoryUtil.createJSONObject();
            debug.put("error", "event-not-found");
            debug.put("eventId", eventId);
            writeJson(resourceResponse, debug);
            return;
        }

        String payloadStr = event.getPayload();
        String workflowTaskId = null;
        String foundKey = null;
        long assetEntryId = 0L;
        long assetEntryClassPK = 0L;
        long resourcePrimKey = 0L;

        if (Validator.isNotNull(payloadStr)) {
            try {
                JSONObject payload = JSONFactoryUtil.createJSONObject(payloadStr);

                // Primary: explicit key(s)
                workflowTaskId = firstNonEmpty(
                    payload.getString("workflowTaskId", ""),
                    payload.getString("workflowtaskid", "")
                );
                if (Validator.isNotNull(workflowTaskId)) {
                    foundKey = workflowTaskId.equals(payload.getString("workflowTaskId", "")) ? "workflowTaskId" : "workflowtaskid";
                }

                assetEntryId = payload.getLong("assetEntryId", 0L);
                assetEntryClassPK = payload.getLong("assetEntryClassPK", 0L);
                resourcePrimKey = payload.getLong("resourcePrimKey", payload.getLong("resourcePrimkey", payload.getLong("classPK", 0L)));
                if (assetEntryClassPK == 0L) assetEntryClassPK = payload.getLong("entryClassPK", assetEntryClassPK);

                // If workflowTaskId still missing, scan keys for numeric-looking workflow/task values
                if (Validator.isNull(workflowTaskId)) {
                    Iterator<String> keys = payload.keys();
                    while (keys.hasNext()) {
                        String key = keys.next();
                        Object val = payload.get(key);

                        if (val != null && !(val instanceof JSONObject) && !(val instanceof JSONArray)) {
                            String sval = String.valueOf(val).trim();
                            String kl = key.toLowerCase();
                            if ((kl.contains("workflow") || kl.contains("task")) && looksLikeNumeric(sval)) {
                                workflowTaskId = sval;
                                foundKey = key;
                                break;
                            }
                        }
                    }
                }

                // Try to derive assetEntryId/classPK from entryClassName/entryClassPK or resourcePrimKey
                if ((assetEntryId == 0L || assetEntryClassPK == 0L)) {
                    String entryClass = payload.getString("entryClassName", payload.getString("entryClass", ""));
                    long entryClassPK = payload.getLong("entryClassPK", 0L);
                    long rpKey = payload.getLong("resourcePrimKey", resourcePrimKey);
                    if (entryClassPK > 0 && Validator.isNotNull(entryClass)) {
                        try {
                            AssetEntry ae = AssetEntryLocalServiceUtil.fetchEntry(entryClass, entryClassPK);
                            if (ae != null) {
                                assetEntryId = ae.getEntryId();
                                assetEntryClassPK = ae.getClassPK();
                            }
                        } catch (Throwable t) {
                            _log.warn("AssetEntry lookup failed for " + entryClass + " / " + entryClassPK, t);
                        }
                    } else if (rpKey > 0) {
                        try {
                            AssetEntry ae = AssetEntryLocalServiceUtil.fetchEntry("com.liferay.journal.model.JournalArticle", rpKey);
                            if (ae != null) {
                                assetEntryId = ae.getEntryId();
                                assetEntryClassPK = ae.getClassPK();
                            }
                        } catch (Throwable t) {
                            _log.warn("AssetEntry lookup by resourcePrimKey failed: " + rpKey, t);
                        }
                    }
                }

            } catch (JSONException ignore) {
                _log.warn("Payload is not a valid JSON string for eventId: " + eventId);
            } catch (Exception e) {
                _log.error("Error parsing payload for eventId: " + eventId, e);
            }
        }

        if (Validator.isNotNull(workflowTaskId)) {

            // mark archived (read) safely
            try {
                if (!event.isArchived()) {
                    event.setArchived(true);
                    _userNotificationEventLocalService.updateUserNotificationEvent(event);
                }
            } catch (Exception e) {
                _log.error("Failed to mark notification ID " + eventId + " as archived upon opening.", e);
            }

            String portalURL = themeDisplay.getPortalURL();

            // --- IMPORTANT CHANGE: return the canonical short Liferay workflow view URL ---
            // e.g. https://host:port/manage/-/my_workflow_tasks/view/{workflowTaskId}?_com_liferay_portal_workflow_task_web_portlet_MyWorkflowTaskPortlet_workflowTaskId={workflowTaskId}
            StringBuilder redirectTarget = new StringBuilder();
            redirectTarget.append(portalURL);
            if (!portalURL.endsWith("/")) {
                // ensure single slash before path
                redirectTarget.append("");
            }
            redirectTarget.append("/manage/-/my_workflow_tasks/view/");
            redirectTarget.append(URLEncoder.encode(workflowTaskId, "UTF-8"));
            redirectTarget.append("?_com_liferay_portal_workflow_task_web_portlet_MyWorkflowTaskPortlet_workflowTaskId=");
            redirectTarget.append(URLEncoder.encode(workflowTaskId, "UTF-8"));

            JSONObject ok = JSONFactoryUtil.createJSONObject();
            ok.put("redirect", redirectTarget.toString());
            ok.put("workflowTaskId", workflowTaskId);
            ok.put("foundKey", foundKey != null ? foundKey : "");
            ok.put("assetEntryId", assetEntryId);
            ok.put("assetEntryClassPK", assetEntryClassPK);

            writeJson(resourceResponse, ok);
            return;
        }

        JSONObject debug = JSONFactoryUtil.createJSONObject();
        debug.put("error", "workflowTaskId-not-found");
        debug.put("eventId", eventId);
        debug.put("payloadSample", payloadStr != null ? payloadStr : "");
        writeJson(resourceResponse, debug);
    }

    private boolean looksLikeNumeric(String s) {
        if (s == null) return false;
        String t = s.trim();
        return t.matches("^[0-9]{3,18}$");
    }

    private String firstNonEmpty(String... values) {
        if (values == null) return "";
        for (String v : values) {
            if (v != null) {
                String t = v.trim();
                if (!t.isEmpty()) {
                    return t;
                }
            }
        }
        return "";
    }

    private void writeJson(ResourceResponse resourceResponse, JSONObject json) throws Exception {
        resourceResponse.setContentType("application/json");
        PrintWriter writer = resourceResponse.getWriter();
        writer.print(json.toString());
    }
}
