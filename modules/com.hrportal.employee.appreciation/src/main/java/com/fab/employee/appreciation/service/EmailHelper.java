package com.fab.employee.appreciation.service;
import com.liferay.mail.kernel.model.MailMessage;
import com.liferay.mail.kernel.service.MailServiceUtil;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import javax.mail.internet.InternetAddress;
import org.osgi.service.component.annotations.Component;
@Component(service = EmailHelper.class, immediate = true)
public class EmailHelper {
   private static final Log _log = LogFactoryUtil.getLog(EmailHelper.class);
   private static final String FROM_EMAIL = "indusindemailbot@indusindinsurance.co.in";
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
// ✅ UPDATED: Added imageUrl parameter and HTML formatting

   public void sendBirthdayWishMail(String toEmail, String employeeName, String message, String fromName, String imageUrl) throws Exception {

       if (_log.isInfoEnabled()) {

           _log.info("Sending birthday wish to " + toEmail + " with image: " + imageUrl);

       }

       String subject = "Here's a birthday wish! 🎉";

       // Building the email body in HTML to support the image tag

       StringBuilder bodyBuilder = new StringBuilder();

       bodyBuilder.append("<div style=\"font-family: Arial, sans-serif; color: #333;\">");

       bodyBuilder.append("<h3>Hi ").append(employeeName).append(",</h3>");

       bodyBuilder.append("<p style=\"font-size: 16px; font-style: italic;\">\"").append(message).append("\"</p>");

       bodyBuilder.append("<p style=\"font-size: 14px; font-weight: bold;\">— From: ").append(fromName).append("</p>");

       // Append the image if a user selected one

       if (imageUrl != null && !imageUrl.trim().isEmpty()) {

           bodyBuilder.append("<br>");

           // Prepend the IFAB portal domain to the relative imageUrl

           String portalDomain = "https://ifab.indusindinsurance.org";

           bodyBuilder.append("<img src=\"").append(portalDomain).append(imageUrl).append("\" alt=\"Birthday Greeting\" style=\"max-width: 400px; border-radius: 8px;\">");

       }

       bodyBuilder.append("</div>");

       String body = bodyBuilder.toString();

       // Pass the HTML body to your internal send method

       send(toEmail, subject, body);

   }


   private void send(String toEmail, String subject, String body) throws Exception {

       com.liferay.mail.kernel.model.MailMessage mailMessage = new com.liferay.mail.kernel.model.MailMessage();

       mailMessage.setFrom(new javax.mail.internet.InternetAddress("ifab@indusindinsurance.org")); 

       mailMessage.setTo(new javax.mail.internet.InternetAddress(toEmail));

       mailMessage.setSubject(subject);

       mailMessage.setBody(body);

       // This line is required to render the HTML and the image!

       mailMessage.setHTMLFormat(true); 

       com.liferay.mail.kernel.service.MailServiceUtil.sendEmail(mailMessage);

   }

}