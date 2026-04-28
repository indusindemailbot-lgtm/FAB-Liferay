package com.fab.notification.viewer.action;

import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.UserNotificationEvent;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCResourceCommand;
import com.liferay.portal.kernel.service.UserNotificationEventLocalService;
import com.liferay.portal.kernel.util.ParamUtil;

import java.io.PrintWriter;

import javax.portlet.ResourceRequest;
import javax.portlet.ResourceResponse;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

@Component(
    immediate = true,
    property = {
        "javax.portlet.name=notifications_viewer_portlet", // NOTE: REPLACE with your custom portlet's name key
        "mvc.command.name=/notifications/markRead"
    },
    service = MVCResourceCommand.class
)
public class NotificationsMarkReadMVCResourceCommand implements MVCResourceCommand {

    private static final Log _log = LogFactoryUtil.getLog(NotificationsMarkReadMVCResourceCommand.class);

    @Reference
    private UserNotificationEventLocalService _userNotificationEventLocalService;

    @Override
    public boolean serveResource(ResourceRequest resourceRequest, ResourceResponse resourceResponse) {

        long eventId = ParamUtil.getLong(resourceRequest, "eventId");
        JSONObject jsonResponse = JSONFactoryUtil.createJSONObject();

        if (eventId > 0) {
            try {
                // *** UNIVERSAL FIX: Fetch the object, set the archived flag, and update the object ***
                UserNotificationEvent event =
                    _userNotificationEventLocalService.fetchUserNotificationEvent(eventId);

                if (event != null && !event.isArchived()) {
                    event.setArchived(true);
                    _userNotificationEventLocalService.updateUserNotificationEvent(event);

                    jsonResponse.put("status", "success");
                    jsonResponse.put("message", "Notification ID " + eventId + " marked as read (archived).");
                    _log.info("Marked notification ID " + eventId + " as read (archived).");
                } else if (event == null) {
                    jsonResponse.put("status", "error");
                    jsonResponse.put("message", "Notification ID " + eventId + " not found.");
                } else {
                    jsonResponse.put("status", "success");
                    jsonResponse.put("message", "Notification ID " + eventId + " already archived.");
                }
            } catch (Exception e) {
                _log.error("Error marking notification ID " + eventId + " as read.", e);
                jsonResponse.put("status", "error");
                jsonResponse.put("message", "Failed to mark as read: " + e.getMessage());
            }
        } else {
            jsonResponse.put("status", "error");
            jsonResponse.put("message", "Invalid eventId parameter.");
        }

        try (PrintWriter writer = resourceResponse.getWriter()) {
            writer.print(jsonResponse.toString());
        } catch (Exception e) {
            _log.error("Error writing JSON response", e);
        }

        return true;
    }
}
