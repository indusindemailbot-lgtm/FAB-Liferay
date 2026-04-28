package com.fab.employee.rnrnomination.listener;

import com.fab.employee.rnrnomination.service.DbLookupService;
import com.fab.employee.rnrnomination.service.EmailHelper;
import com.fab.employee.rnrnomination.service.JournalHelper;

import com.liferay.journal.model.JournalArticle;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.ModelListener;
import com.liferay.portal.kernel.workflow.WorkflowConstants;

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

    @Override
    public void onAfterUpdate(JournalArticle original, JournalArticle updated) {
        try {
            int oldStatus = original.getStatus();
            int newStatus = updated.getStatus();

            if (oldStatus != WorkflowConstants.STATUS_APPROVED && newStatus == WorkflowConstants.STATUS_APPROVED) {
                _log.info("[RNR] Article approved: articleId=" + updated.getArticleId()
                        + ", id(PK)=" + updated.getId() + ", resourcePrimKey=" + updated.getResourcePrimKey());

                // Read fields from article (attempt several known keys)
                String employeeId = safe(_journal.readFieldFromArticle(updated, "employeeId"));
                String employeeName = safe(_journal.readFieldFromArticle(updated, "employeeName"));
                String designation = safe(_journal.readFieldFromArticle(updated, "designation"));
                String nominationFor = safe(_journal.readFieldFromArticle(updated, "nominationFor"));
                String message = safe(_journal.readFieldFromArticle(updated, "message"));

                String managerId = safe(_journal.readFieldFromArticle(updated, "managerId"));
                if (isEmpty(managerId)) {
                    // try common alternate field name
                    managerId = safe(_journal.readFieldFromArticle(updated, "Reporting_Employee_ID_PK"));
                }
                if (isEmpty(managerId)) {
                    // try another common fallback (if your DDM structure uses different ref)
                    managerId = safe(_journal.readFieldFromArticle(updated, "reportingEmployeeId"));
                }

                _log.info("Listener: employeeId='" + employeeId + "', managerId(from-article)='" + managerId + "'");

                // Try to get emails: prefer stored (if you saved them), else DB lookup
                // 1) employee email - try article first, then DB
                String employeeEmail = safe(_journal.readFieldFromArticle(updated, "employeeEmail"));
                if (isEmpty(employeeEmail) && isNotEmpty(employeeId)) {
                    Optional<String> empEmailOpt = _db.findEmailByEmployeeId(employeeId);
                    if (empEmailOpt.isPresent()) {
                        employeeEmail = empEmailOpt.get();
                    }
                }

                // 2) manager email - try DB using managerId (if present)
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
                    // fallback: fetch employee record and read managerId from the DB row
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
                                        managerId = mgrFromDb; // update managerId var for clarity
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

                // Send emails
                try {
                    if (isNotEmpty(employeeEmail)) {
                        String empMsg = String.format(
                            "Hi %s,\n\nCongratulations! You’ve been nominated for %s under the RNR program.\n\nReason: %s\n\nRegards,\nHR Team",
                            (isNotEmpty(employeeName) ? employeeName : ""), nominationFor, message
                        );
                        _email.sendAppreciationMail(employeeEmail, (isNotEmpty(employeeName) ? employeeName : ""), empMsg, "HR Team");
                        _log.info("Sent appreciation email to employee: " + employeeEmail);
                    } else {
                        _log.warn("Employee email not found for employeeId=" + employeeId);
                    }

                    if (isNotEmpty(managerEmail)) {
                        String mgrMsg = String.format(
                            "%s (%s) has been nominated for %s.\n\nReason: %s\n\n— HR Team",
                            (isNotEmpty(employeeName) ? employeeName : ""), designation, nominationFor, message
                        );
                        _email.sendManagerNotification(managerEmail, (isNotEmpty(employeeName) ? employeeName : ""), mgrMsg, "HR Team");
                        _log.info("Sent manager notification to managerEmail=" + managerEmail + " (managerId=" + managerId + ")");
                    } else {
                        _log.warn("Manager email not found for managerId=" + managerId);
                    }
                } catch (Exception mailEx) {
                    _log.error("Error sending final emails after approval", mailEx);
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
