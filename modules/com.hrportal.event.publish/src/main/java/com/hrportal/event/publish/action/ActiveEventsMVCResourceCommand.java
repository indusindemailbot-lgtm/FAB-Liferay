package com.hrportal.event.publish.action;

import com.hrportal.event.publish.constants.EventPublishPortletKeys;
import com.hrportal.event.entity.service.model.Event;
import com.hrportal.event.entity.service.service.EventLocalService;

import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCResourceCommand;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.kernel.dao.orm.QueryUtil;

import javax.portlet.ResourceRequest;
import javax.portlet.ResourceResponse;

import java.io.PrintWriter;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

@Component(
    immediate = true,
    property = {
        "javax.portlet.name=" + EventPublishPortletKeys.EVENT_PUBLISH,
        "mvc.command.name=/event/activeEvents"
    },
    service = MVCResourceCommand.class
)
public class ActiveEventsMVCResourceCommand implements MVCResourceCommand {

    private static final Log _log = LogFactoryUtil.getLog(ActiveEventsMVCResourceCommand.class);

    @Reference
    private EventLocalService _eventLocalService;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public boolean serveResource(ResourceRequest resourceRequest, ResourceResponse resourceResponse) {

        PrintWriter pw = null;
        try {
            resourceResponse.setContentType("application/json");
            pw = resourceResponse.getWriter();

            ThemeDisplay themeDisplay = (ThemeDisplay) resourceRequest.getAttribute(WebKeys.THEME_DISPLAY);
            ZoneId zoneId = (themeDisplay != null && themeDisplay.getTimeZone() != null)
                    ? themeDisplay.getTimeZone().toZoneId()
                    : ZoneId.systemDefault();

            LocalDate today = LocalDate.now(zoneId);

            // Fetch all events (adjust if you have a finder)
            List<Event> events = _eventLocalService.getEvents(QueryUtil.ALL_POS, QueryUtil.ALL_POS);

            JSONArray arr = JSONFactoryUtil.createJSONArray();

            if (events != null && !events.isEmpty()) {
                for (Event ev : events) {
                    try {
                        Date startDate = ev.getStartDate();
                        Date endDate = ev.getEndDate();

                        if (startDate == null || endDate == null) {
                            continue;
                        }

                        LocalDate startLocal = Instant.ofEpochMilli(startDate.getTime()).atZone(zoneId).toLocalDate();
                        LocalDate endLocal = Instant.ofEpochMilli(endDate.getTime()).atZone(zoneId).toLocalDate();

                        if (!today.isBefore(startLocal) && !today.isAfter(endLocal)) {
                            JSONObject jo = JSONFactoryUtil.createJSONObject();
                            jo.put("name", ev.getName());
                            jo.put("endDate", endLocal.format(FORMATTER));
                            arr.put(jo);
                        }
                    } catch (Exception inner) {
                        _log.warn("Skipping event due to inner error for eventId=" + ev.getEventId(), inner);
                    }
                }
            } else {
                _log.debug("No events returned by EventLocalService.getEvents()");
            }

            String result = arr.toString();
            // ensure we never send null or empty body
            if (result == null || result.trim().isEmpty()) {
                result = "[]";
            }

            pw.write(result);
            pw.flush();

            return true;
        } catch (Exception e) {
            _log.error("Error serving active events", e);
            try {
                if (pw != null) {
                    pw.write("[]");
                    pw.flush();
                }
            } catch (Exception ex) {
                _log.error("Failed to write fallback empty JSON", ex);
            }
            return true;
        }
    }
}
