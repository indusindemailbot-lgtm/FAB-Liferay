package com.hrportal.event.publish.action;

import com.hrportal.event.publish.constants.EventPublishPortletKeys;
import com.hrportal.event.entity.service.model.Event;
import com.hrportal.event.entity.service.service.EventLocalService;

import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCActionCommand;
import com.liferay.portal.kernel.servlet.SessionErrors;
import com.liferay.portal.kernel.servlet.SessionMessages;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.kernel.util.Validator;

import java.text.SimpleDateFormat;
import java.util.Date;

import javax.portlet.ActionRequest;
import javax.portlet.ActionResponse;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

@Component(
    immediate = true,
    property = {
        "javax.portlet.name=" + EventPublishPortletKeys.EVENT_PUBLISH,
        "mvc.command.name=/event/addEvent"
    },
    service = MVCActionCommand.class
)
public class SubmitEventMVCActionCommand implements MVCActionCommand {

    private static final Log _log = LogFactoryUtil.getLog(SubmitEventMVCActionCommand.class);

    @Reference
    private EventLocalService _eventLocalService;

    @Override
    public boolean processAction(ActionRequest request, ActionResponse response) {

        try {
            String name = ParamUtil.getString(request, "name");
            String startDateStr = ParamUtil.getString(request, "startDate");
            String endDateStr = ParamUtil.getString(request, "endDate");

            _log.info("[EVENT-PUBLISH] Received create request: name=" + name + ", startDate=" + startDateStr + ", endDate=" + endDateStr);

            // Basic validation
            if (Validator.isNull(name) || Validator.isNull(startDateStr) || Validator.isNull(endDateStr)) {
                SessionErrors.add(request, "validation-error");
                request.setAttribute("error", "Please fill required fields.");
                return true;
            }

            Date startDate = parseDate(startDateStr);
            Date endDate = parseDate(endDateStr);

            if (startDate == null || endDate == null) {
                SessionErrors.add(request, "validation-error");
                request.setAttribute("error", "Invalid dates provided.");
                return true;
            }

            if (endDate.before(startDate)) {
                SessionErrors.add(request, "validation-error");
                request.setAttribute("error", "End date must be on/after start date.");
                return true;
            }

            ThemeDisplay td = (ThemeDisplay) request.getAttribute(WebKeys.THEME_DISPLAY);
            long userId = (td != null) ? td.getUserId() : 0L;

            // We removed description and active from the form; keep them default here.
            String description = "";
            boolean active = true;

            Event created = _eventLocalService.addEvent(name.trim(), description, startDate, endDate, active, userId);

            if (created != null) {
                SessionMessages.add(request, "event-create-success");
                _log.info("[EVENT-PUBLISH] Created eventId=" + created.getEventId() + " name=" + created.getName());
            } else {
                SessionErrors.add(request, "event-create-error");
                _log.error("[EVENT-PUBLISH] addEvent returned null for name=" + name);
            }
        } catch (Exception e) {
            _log.error("[EVENT-PUBLISH] Error while creating event", e);
            SessionErrors.add(request, "event-create-error");
            request.setAttribute("error", "Internal error. See logs.");
        }

        return true;
    }

    private Date parseDate(String s) {
        if (s == null) return null;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            sdf.setLenient(false);
            return sdf.parse(s);
        } catch (Exception e) {
            _log.warn("Failed to parse date: " + s, e);
            return null;
        }
    }
}
