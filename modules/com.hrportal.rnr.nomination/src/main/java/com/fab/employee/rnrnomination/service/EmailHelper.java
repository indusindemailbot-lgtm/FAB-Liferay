package com.fab.employee.rnrnomination.service;

import com.liferay.mail.kernel.model.MailMessage;
import com.liferay.mail.kernel.service.MailServiceUtil;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;

import javax.mail.internet.InternetAddress;

import org.osgi.service.component.annotations.Component;

@Component(service = EmailHelper.class, immediate = true)
public class EmailHelper {

    private static final Log _log = LogFactoryUtil.getLog(EmailHelper.class);

    private static final String FROM_EMAIL = "indusindemailbot@gmail.com";
    private static final String FROM_NAME  = "Employee Appreciation Bot";

    public void sendAppreciationMail(String toEmail, String employeeName, String message, String fromName) throws Exception {
        if (_log.isInfoEnabled()) _log.info("Sending appreciation to " + toEmail);
        String subject = "You’ve been appreciated! 🎉";
        String body =
            "Hi " + employeeName + ",\n\n" +
            "Here’s a note of appreciation for you:\n\n" +
            "\"" + message + "\"\n\n" +
            "— From: " + fromName + "\n\n" +
            "Keep up the great work!";

        send(toEmail, subject, body);
    }

    public void sendManagerNotification(String managerEmail, String employeeName, String message, String fromName) throws Exception {
        if (_log.isInfoEnabled()) _log.info("Sending manager notification to " + managerEmail);
        String subject = "Your team member received appreciation";
        String body =
            employeeName + " just received this appreciation:\n\n" +
            "\"" + message + "\"\n\n" +
            "— From: " + fromName + "\n\n" +
            "Thought you’d like to know.";
        send(managerEmail, subject, body);
    }

    private void send(String to, String subject, String body) throws Exception {
        if (_log.isDebugEnabled()) _log.debug("Email -> to=" + to + ", subject=" + subject + ", bodyLength=" + body.length());
        MailMessage mail = new MailMessage();
        mail.setTo(new InternetAddress(to));
        mail.setFrom(new InternetAddress(FROM_EMAIL, FROM_NAME));
        mail.setSubject(subject);
        mail.setBody(body);
        mail.setHTMLFormat(false);
        MailServiceUtil.sendEmail(mail);
        if (_log.isInfoEnabled()) _log.info("Email sent to " + to);
    }
}
