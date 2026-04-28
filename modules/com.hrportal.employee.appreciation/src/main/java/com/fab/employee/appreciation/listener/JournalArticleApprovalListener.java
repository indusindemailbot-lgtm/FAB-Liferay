package com.fab.employee.appreciation.listener;

import com.fab.employee.appreciation.constants.AppreciationPortletKeys;
import com.fab.employee.appreciation.service.DbLookupService;
import com.fab.employee.appreciation.service.EmailHelper;
import com.fab.employee.appreciation.service.JournalHelper;

import com.liferay.journal.model.JournalArticle;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.ModelListener;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.service.UserNotificationEventLocalService;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;

import java.util.Optional;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

@Component(
    immediate = true,
    service = ModelListener.class
)
public class JournalArticleApprovalListener extends BaseModelListener<JournalArticle> {

    private static final Log _log = LogFactoryUtil.getLog(JournalArticleApprovalListener.class);

    @Reference private EmailHelper _email;
    @Reference private DbLookupService _db;
    @Reference private JournalHelper _journal;

    // For creating user notifications
    @Reference private UserLocalService _userLocalService;
    @Reference private UserNotificationEventLocalService _userNotificationEventLocalService;

    @Override
    public void onAfterUpdate(JournalArticle original, JournalArticle updated) {
        try {
            int oldStatus = original.getStatus();
            int newStatus = updated.getStatus();

            if (oldStatus != WorkflowConstants.STATUS_APPROVED && newStatus == WorkflowConstants.STATUS_APPROVED) {
                _log.info("[APPRECIATION] Article approved: articleId=" + updated.getArticleId()
                        + ", id(PK)=" + updated.getId() + ", resourcePrimKey=" + updated.getResourcePrimKey());

                // Read fields from article (now guaranteed to exist by JournalHelper)
                String employeeId = safe(_journal.readFieldFromArticle(updated, "employeeId"));
                String appreciatedName = safe(_journal.readFieldFromArticle(updated, "appreciationFor"));
                String description = safe(_journal.readFieldFromArticle(updated, "description"));
                String fromName = safe(_journal.readFieldFromArticle(updated, "from"));

                String employeeEmail = safe(_journal.readFieldFromArticle(updated, "employeeEmail"));
                String managerId = safe(_journal.readFieldFromArticle(updated, "managerId"));

                _log.info("Listener: employeeId='" + employeeId + "', managerId(from-article)='" + managerId + "', employeeEmail='" + employeeEmail + "'");

                // Try lookup manager email by managerId if needed (Fallback logic is still present)
                String managerEmail = null;
                if (isNotEmpty(managerId)) {
                    Optional<String> mgrEmailOpt = _db.findEmailByEmployeeId(managerId);
                    if (mgrEmailOpt.isPresent()) {
                        managerEmail = mgrEmailOpt.get();
                    } else {
                        _log.warn("Manager email not found in DB for managerId=" + managerId);
                    }
                } else {
                    _log.info("managerId not present in article; attempting DB fallback via employeeId");
                    if (isNotEmpty(employeeId)) {
                        try {
                            Optional<DbLookupService.EmployeeRecord> empRecOpt = _db.findEmployeeById(employeeId);
                            if (empRecOpt.isPresent()) {
                                DbLookupService.EmployeeRecord rec = empRecOpt.get();
                                String mgrFromDb = rec.managerId;
                                _log.info("Fallback: managerId from DB for employeeId=" + employeeId + " -> '" + mgrFromDb + "'");
                                if (isNotEmpty(mgrFromDb)) {
                                    Optional<String> mgrEmailOpt2 = _db.findEmailByEmployeeId(mgrFromDb);
                                    if (mgrEmailOpt2.isPresent()) {
                                        managerEmail = mgrEmailOpt2.get();
                                        managerId = mgrFromDb;
                                    } else {
                                        _log.warn("Manager email not found in DB for managerId (from fallback) = " + mgrFromDb);
                                    }
                                } else {
                                    _log.warn("Fallback: managerId is empty in DB record for employeeId=" + employeeId);
                                }
                            } else {
                                _log.warn("Fallback: no DB record found for employeeId=" + employeeId);
                            }
                        } catch (Throwable tb) {
                            _log.error("Error during DB fallback for employeeId=" + employeeId, tb);
                        }
                    } else {
                        _log.warn("Cannot fallback to DB for managerId because employeeId is empty");
                    }
                }

                // Send emails & create user notification
                try {
                    if (isNotEmpty(employeeEmail)) {
                        String empMsg = String.format(
                            "Hi %s,\n\nCongratulations! You’ve received an appreciation.\n\nMessage: %s\n\n— From: %s",
                            (isNotEmpty(appreciatedName) ? appreciatedName : ""), description, fromName
                        );
                        _email.sendAppreciationMail(employeeEmail, (isNotEmpty(appreciatedName) ? appreciatedName : ""), empMsg, fromName);
                        _log.info("Sent appreciation email to employee: " + employeeEmail);
                    } else {
                        _log.warn("Employee email not found in article for employeeId=" + employeeId);
                    }

                    if (isNotEmpty(managerEmail)) {
                        String mgrMsg = String.format(
                            "%s (%s) has been appreciated.\n\nMessage: %s\n\n— %s",
                            (isNotEmpty(appreciatedName) ? appreciatedName : ""), "[appreciation entry]", description, fromName
                        );
                        _email.sendManagerNotification(managerEmail, (isNotEmpty(appreciatedName) ? appreciatedName : ""), description, fromName);
                        _log.info("Sent manager notification to managerEmail=" + managerEmail + " (managerId=" + managerId + ")");
                    } else {
                        _log.info("Manager email not available or empty; skipping manager email");
                    }
                } catch (Exception mailEx) {
                    _log.error("Error sending final emails after approval", mailEx);
                }

                // Create Liferay user notification for appreciated user (if user exists)
                try {
                    if (isNotEmpty(employeeEmail)) {
                        try {
                            com.liferay.portal.kernel.model.User appreciatedUser =
                                    _userLocalService.fetchUserByEmailAddress(updated.getCompanyId(), employeeEmail);
                            if (appreciatedUser != null) {
                                long appreciatedLiferayUserId = appreciatedUser.getUserId();
                                JSONObject payload = JSONFactoryUtil.createJSONObject();
                                payload.put("senderName", fromName);
                                payload.put("appreciatedName", appreciatedName);
                                payload.put("message", description);

                                String notificationType = AppreciationPortletKeys.NOTIFICATION_TYPE_APPRECIATION;

                                _userNotificationEventLocalService.addUserNotificationEvent(
                                    appreciatedLiferayUserId,
                                    notificationType,
                                    System.currentTimeMillis(),
                                    0,
                                    appreciatedLiferayUserId,
                                    false,
                                    payload.toString(),
                                    false,
                                    false,
                                    new com.liferay.portal.kernel.service.ServiceContext()
                                );
                                _log.info("Created user notification for userId=" + appreciatedLiferayUserId);
                            } else {
                                _log.info("No Liferay user for email=" + employeeEmail + "; skipping user notification");
                            }
                        } catch (Exception e) {
                            _log.error("Failed to create user notification for appreciation", e);
                        }
                    }
                } catch (Throwable t) {
                    _log.error("Error while creating user notification after approval", t);
                }
            }
        } catch (Throwable t) {
            _log.error("Error in JournalArticleApprovalListener.onAfterUpdate", t);
        }
    }

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static boolean isNotEmpty(String s) {
        return !isEmpty(s);
    }

    private static String safe(String s) {
        return (s == null) ? "" : s;
    }
}