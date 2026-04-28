package com.fab.notification.viewer.action;

import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.UserNotificationEvent;
import com.liferay.portal.kernel.portlet.bridges.mvc.BaseMVCResourceCommand;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCResourceCommand;
import com.liferay.portal.kernel.service.UserLocalServiceUtil;
import com.liferay.portal.kernel.service.UserNotificationEventLocalService;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;

import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import javax.portlet.ResourceRequest;
import javax.portlet.ResourceResponse;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * Notifications fetch with extra debug logging to show what payload/fields look like.
 * Now also exposes a simple "nvStatus" field: pending/approved/rejected.
 */
@Component(
    property = {
        "javax.portlet.name=notifications_viewer_portlet",
        "mvc.command.name=/notifications/fetch"
    },
    service = MVCResourceCommand.class
)
public class NotificationsFetchMVCResourceCommand extends BaseMVCResourceCommand {

    @Reference
    private UserNotificationEventLocalService _userNotificationEventLocalService;

    private static final Log _log = LogFactoryUtil.getLog(NotificationsFetchMVCResourceCommand.class);

    @Override
    protected void doServeResource(ResourceRequest resourceRequest, ResourceResponse resourceResponse) throws Exception {

        ThemeDisplay themeDisplay = (ThemeDisplay) resourceRequest.getAttribute(WebKeys.THEME_DISPLAY);
        long userId = themeDisplay.getUserId();

        List<UserNotificationEvent> events =
            _userNotificationEventLocalService.getUserNotificationEvents(userId);

        JSONObject debugAll = JSONFactoryUtil.createJSONObject();
        debugAll.put("userId", userId);
        debugAll.put("eventsCount", events != null ? events.size() : 0);
        _log.info("[Fetch] /notifications/fetch invoked for user=" + userId + ", events=" + (events != null ? events.size() : 0));

        com.liferay.portal.kernel.json.JSONArray jsonArray = JSONFactoryUtil.createJSONArray();

        SimpleDateFormat isoFmt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        isoFmt.setTimeZone(TimeZone.getTimeZone("UTC"));

        for (UserNotificationEvent event : events) {
            try {
                JSONObject item = JSONFactoryUtil.createJSONObject();

                item.put("eventId", event.getUserNotificationEventId());
                item.put("type", event.getType());
                item.put("archived", event.isArchived());

                // timestamp
                try {
                    long ts = event.getTimestamp();
                    Date d = new Date(ts);
                    item.put("timestamp", ts);
                    item.put("timestampIso", isoFmt.format(d));
                } catch (Throwable t) {
                    item.put("timestamp", 0);
                    item.put("timestampIso", "");
                }

                String title = "";
                String inferredType = "";
                long workflowTaskId = 0L; // NEW: expose workflow task id if found
                String nvStatus = "";      // NEW: approved / rejected / pending

                try {
                    JSONObject payload = null;
                    String rawPayloadString = event.getPayload();
                    try {
                        payload = JSONFactoryUtil.createJSONObject(rawPayloadString);
                    } catch (Exception je) {
                        // not JSON
                    }

                    String entryType = "";
                    String assetType = "";
                    String notificationType = "";

                    if (payload != null) {
                        notificationType = payload.getString("notificationType", "");
                        entryType = payload.getString("entryType", "");
                        assetType = payload.getString("assetType", "");
                        title = payload.getString("title", "");
                        if (Validator.isNull(title)) {
                            title = payload.getString("assetTitle", "");
                        }

                        if (Validator.isNotNull(notificationType)) {
                            inferredType = notificationType;
                        } else if (Validator.isNotNull(entryType)) {
                            inferredType = entryType;
                        } else if (Validator.isNotNull(assetType)) {
                            inferredType = assetType;
                        }

                        // --- NEW: nvStatus from payload (set by PerformWorkflowAction) ---
                        nvStatus = payload.getString("nvStatus", "");
                        // ---------------------------------------------------------------

                        // --- try to extract workflowTaskId from payload / workflowContext ---
                        workflowTaskId = payload.getLong("workflowTaskId", payload.getLong("workflowtaskid", 0L));
                        if (workflowTaskId == 0L) {
                            try {
                                Object wcObj = payload.opt("workflowContext");
                                if (wcObj != null) {
                                    JSONObject wc = null;
                                    if (wcObj instanceof JSONObject) {
                                        wc = (JSONObject) wcObj;
                                    } else {
                                        try {
                                            wc = JSONFactoryUtil.createJSONObject(String.valueOf(wcObj));
                                        } catch (Exception ignore) {
                                            wc = null;
                                        }
                                    }
                                    if (wc != null) {
                                        workflowTaskId = wc.getLong(
                                            "workflowTaskId",
                                            wc.getLong("workflowtaskid", wc.getLong("kaleoTaskInstanceTokenId", 0L))
                                        );
                                    }
                                }
                            } catch (Exception ignore) {}
                        }
                        // --- END workflowTaskId lookup ---

                        // minimal title construction (same as earlier)
                        String actorName = firstNonEmpty(
                            payload.getString("userFullName", ""),
                            payload.getString("userName", ""),
                            payload.getString("notificationUserName", ""),
                            payload.getString("creatorName", ""),
                            payload.getString("fromUserName", ""),
                            payload.getString("initiator", ""),
                            payload.getString("initiatorName", "")
                        );

                        if (Validator.isNull(actorName)) {
                            try {
                                Object wcObj = payload.opt("workflowContext");
                                if (wcObj != null) {
                                    JSONObject wc = null;
                                    if (wcObj instanceof JSONObject) wc = (JSONObject) wcObj;
                                    else {
                                        try { wc = JSONFactoryUtil.createJSONObject(String.valueOf(wcObj)); } catch (Exception ignore) { wc = null; }
                                    }
                                    if (wc != null) {
                                        actorName = firstNonEmpty(
                                            wc.getString("userFullName", ""),
                                            wc.getString("userName", ""),
                                            wc.getString("initiator", ""),
                                            wc.getString("initiatorName", ""),
                                            wc.getString("creatorName", "")
                                        );
                                        if (Validator.isNull(actorName)) {
                                            long uid = wc.getLong("userId", 0);
                                            if (uid <= 0) uid = wc.getLong("creatorUserId", 0);
                                            if (uid > 0) {
                                                actorName = getUserFullNameSafe(uid);
                                            }
                                        }
                                    }
                                }
                            } catch (Exception ignore) {}
                        }

                        if (Validator.isNull(actorName)) {
                            long uid = payload.getLong("userId", 0);
                            if (uid <= 0) uid = payload.getLong("creatorUserId", 0);
                            if (uid > 0) actorName = getUserFullNameSafe(uid);
                        }

                        if (Validator.isNull(actorName)) {
                            Iterator<String> keys = payload.keys();
                            while (keys.hasNext() && Validator.isNull(actorName)) {
                                String key = keys.next();
                                String kl = key.toLowerCase();
                                if (kl.contains("user") && !kl.contains("id")) {
                                    try {
                                        String cand = payload.getString(key, "");
                                        if (Validator.isNotNull(cand)) {
                                            actorName = cand;
                                            break;
                                        }
                                    } catch (Exception ignore) {}
                                }
                            }
                        }

                        boolean hasActor = Validator.isNotNull(actorName);
                        boolean hasEntryType = Validator.isNotNull(entryType);

                        boolean titleMissingOrShort = false;
                        if (Validator.isNull(title)) {
                            titleMissingOrShort = true;
                        } else {
                            String tl = title.trim().toLowerCase();
                            if ((Validator.isNotNull(entryType) && tl.equals(entryType.trim().toLowerCase())) || tl.length() < 20) {
                                titleMissingOrShort = true;
                            }
                        }

                        if (titleMissingOrShort && hasActor && hasEntryType) {
                            title = actorName + " submitted a " + entryType + " for review";
                        } else if (titleMissingOrShort && hasEntryType && !hasActor) {
                            title = entryType;
                        }

                        item.put("payload", payload);
                    } else {
                        item.put("payload", rawPayloadString != null ? rawPayloadString : "");
                    }
                } catch (Exception ex) {
                    try {
                        item.put("payload", event.getPayload() != null ? event.getPayload() : "");
                    } catch (Exception ignore) {}
                }

                // infer type if still empty
                if (Validator.isNull(inferredType) && Validator.isNotNull(title)) {
                    String tl = title.toLowerCase();
                    if (tl.contains("rnr") || tl.contains("nomination")) {
                        inferredType = "RNR";
                    } else if (tl.contains("customer") || tl.contains("appreciation")) {
                        inferredType = "CUSTOMER";
                    } else {
                        inferredType = "OTHER";
                    }
                }

                // --- normalize nvStatus for UI ---
                String nvNorm = (nvStatus != null) ? nvStatus.trim().toLowerCase() : "";
                if ("approved".equals(nvNorm) || "approve".equals(nvNorm)) {
                    nvStatus = "approved";
                } else if ("rejected".equals(nvNorm) || "reject".equals(nvNorm)) {
                    nvStatus = "rejected";
                } else {
                    // default: pending (also covers notifications not touched by our panel yet)
                    nvStatus = "pending";
                }
                // ---------------------------------

                item.put("title", title);
                item.put("inferredType", inferredType);
                item.put("workflowTaskId", workflowTaskId);
                item.put("nvStatus", nvStatus);   // <<< NEW field back to UI

                // Debug logs for each event processed
                _log.debug("[Fetch] eventId=" + event.getUserNotificationEventId()
                    + ", type=" + event.getType()
                    + ", archived=" + event.isArchived()
                    + ", workflowTaskId=" + workflowTaskId
                    + ", nvStatus=" + nvStatus);
                try {
                    Object payloadObj = item.get("payload");
                    if (payloadObj != null && _log.isTraceEnabled()) {
                        String sample = String.valueOf(payloadObj).replaceAll("\\s+", " ");
                        sample = sample.substring(0, Math.min(800, sample.length()));
                        _log.trace("[Fetch] payloadSample(eventId=" + event.getUserNotificationEventId() + ")=" + sample);
                    }
                } catch (Exception t) { /* ignore logging errors */ }

                jsonArray.put(item);
            } catch (Throwable outer) {
                _log.error("[Fetch] failed to process event", outer);
            }
        }

        resourceResponse.setContentType("application/json");
        try (PrintWriter writer = resourceResponse.getWriter()) {
            writer.print(jsonArray.toString());
        }
    }

    private String getUserFullNameSafe(long userId) {
        if (userId <= 0) {
            return "";
        }
        try {
            User u = UserLocalServiceUtil.getUser(userId);
            if (u != null) {
                return u.getFullName();
            }
        } catch (Exception e) {
            // ignore
        }
        return "";
    }

    private static String firstNonEmpty(String... values) {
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
}
