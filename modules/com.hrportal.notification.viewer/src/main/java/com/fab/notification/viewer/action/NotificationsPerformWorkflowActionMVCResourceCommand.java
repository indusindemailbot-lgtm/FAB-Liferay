package com.fab.notification.viewer.action;

import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.UserNotificationEvent;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCResourceCommand;
import com.liferay.portal.kernel.service.UserNotificationEventLocalService;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.kernel.workflow.WorkflowException;
import com.liferay.portal.kernel.workflow.WorkflowTaskManager;

import java.io.PrintWriter;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Date;

import javax.portlet.ResourceRequest;
import javax.portlet.ResourceResponse;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * Performs a quick workflow action (approve/reject) for a given notification -> workflowTaskId.
 *
 * 1) Try to assign the workflow task to the current user (assignWorkflowTaskToUser)
 * 2) Complete the task with the given transition (completeWorkflowTask)
 * 3) Mark notification as archived AND store nvStatus (approved/rejected) in payload
 */
@Component(
    immediate = true,
    property = {
        "javax.portlet.name=notifications_viewer_portlet",
        "mvc.command.name=/notifications/performWorkflowAction"
    },
    service = MVCResourceCommand.class
)
public class NotificationsPerformWorkflowActionMVCResourceCommand implements MVCResourceCommand {

    private static final Log _log = LogFactoryUtil.getLog(NotificationsPerformWorkflowActionMVCResourceCommand.class);

    @Reference
    private WorkflowTaskManager _workflowTaskManager;

    @Reference
    private UserNotificationEventLocalService _userNotificationEventLocalService;

    @Override
    public boolean serveResource(ResourceRequest resourceRequest, ResourceResponse resourceResponse) {

        JSONObject jsonResponse = JSONFactoryUtil.createJSONObject();

        ThemeDisplay themeDisplay = (ThemeDisplay) resourceRequest.getAttribute(WebKeys.THEME_DISPLAY);
        long companyId = themeDisplay.getCompanyId();
        User user = themeDisplay.getUser();

        long eventId = ParamUtil.getLong(resourceRequest, "eventId", 0L);
        long workflowTaskId = ParamUtil.getLong(resourceRequest, "workflowTaskId", 0L);
        String transition = ParamUtil.getString(resourceRequest, "transition", "").trim();

        if (workflowTaskId <= 0 || eventId <= 0 || transition.isEmpty()) {
            jsonResponse.put("status", "error");
            jsonResponse.put("message", "missing parameters (eventId, workflowTaskId, transition required)");
            writeJson(resourceResponse, jsonResponse);
            return true;
        }

        _log.info(
            "[WorkflowAction] eventId=" + eventId +
            ", workflowTaskId=" + workflowTaskId +
            ", transition=" + transition +
            ", userId=" + user.getUserId()
        );

        try {
            Map<String, Serializable> workflowContext = new HashMap<>();

            // --- STEP 1: Try to assign task to current user (like "Assign to me") ---
            try {
                _log.info("[WorkflowAction] Attempting assignWorkflowTaskToUser("
                    + "companyId=" + companyId
                    + ", actingUserId=" + user.getUserId()
                    + ", workflowTaskId=" + workflowTaskId
                    + ", assigneeUserId=" + user.getUserId()
                    + ")");

                _workflowTaskManager.assignWorkflowTaskToUser(
                    companyId,
                    user.getUserId(),   // acting user
                    workflowTaskId,
                    user.getUserId(),   // assign to self
                    "Assigned via Notifications panel",
                    (Date) null,
                    workflowContext
                );

                _log.info("[WorkflowAction] Task " + workflowTaskId + " assigned to user " + user.getUserId());
            } catch (WorkflowException we) {
                _log.warn(
                    "[WorkflowAction] assignWorkflowTaskToUser failed (may be already assigned or no assign needed): "
                    + we.getMessage(), we);
                // continue to completion
            } catch (Throwable t) {
                _log.warn(
                    "[WorkflowAction] Unexpected error during assignWorkflowTaskToUser; continuing to complete: "
                    + t.getMessage(), t);
            }

            // --- STEP 2: Complete the workflow task with the given transition ---
            _log.info("[WorkflowAction] Completing task: workflowTaskId=" + workflowTaskId + ", transition=" + transition);

            _workflowTaskManager.completeWorkflowTask(
                companyId,
                user.getUserId(),
                workflowTaskId,
                transition,
                "Completed via Notifications panel (" + transition + ")",
                workflowContext
            );

            _log.info("[WorkflowAction] Task " + workflowTaskId + " completed with transition '" + transition + "'");

            // --- STEP 3: Archive notification + store nvStatus in payload ---
            try {
                UserNotificationEvent ev =
                    _userNotificationEventLocalService.fetchUserNotificationEvent(eventId);

                if (ev != null) {
                    try {
                        String payloadStr = ev.getPayload();
                        JSONObject payloadJson = JSONFactoryUtil.createJSONObject(payloadStr);

                        String norm = transition.toLowerCase();
                        String nvStatus = "pending";
                        if (norm.contains("approve")) {
                            nvStatus = "approved";
                        } else if (norm.contains("reject")) {
                            nvStatus = "rejected";
                        }

                        payloadJson.put("nvStatus", nvStatus);
                        ev.setPayload(payloadJson.toString());

                        _log.info("[WorkflowAction] Stored nvStatus='" + nvStatus + "' into notification payload for eventId=" + eventId);
                    } catch (Exception pex) {
                        _log.warn("[WorkflowAction] Could not update nvStatus in payload for eventId=" + eventId, pex);
                    }

                    if (!ev.isArchived()) {
                        ev.setArchived(true);
                    }
                    _userNotificationEventLocalService.updateUserNotificationEvent(ev);
                    _log.info("[WorkflowAction] Notification " + eventId + " archived after completion.");
                } else {
                    _log.warn("[WorkflowAction] Notification event not found for eventId=" + eventId);
                }
            } catch (Throwable t) {
                _log.warn("[WorkflowAction] Failed to archive/update notification event: " + eventId, t);
            }

            jsonResponse.put("status", "success");
            jsonResponse.put("message", "Transition '" + transition + "' applied to workflowTaskId " + workflowTaskId);
        } catch (WorkflowException we) {
            _log.error("[WorkflowAction] WorkflowException while completing task " + workflowTaskId, we);
            jsonResponse.put("status", "error");
            jsonResponse.put("message", "workflow error: " + we.getMessage());
        } catch (Throwable t) {
            _log.error("[WorkflowAction] Error while performing workflow action", t);
            jsonResponse.put("status", "error");
            jsonResponse.put("message", "error: " + t.getMessage());
        }

        writeJson(resourceResponse, jsonResponse);
        return true;
    }

    private void writeJson(ResourceResponse resourceResponse, JSONObject json) {
        resourceResponse.setContentType("application/json");
        try (PrintWriter writer = resourceResponse.getWriter()) {
            writer.print(json.toString());
        } catch (Exception e) {
            _log.error("Error writing json response", e);
        }
    }
}
