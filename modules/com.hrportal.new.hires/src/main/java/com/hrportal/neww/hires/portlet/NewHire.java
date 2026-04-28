package com.hrportal.neww.hires.portlet;

import com.fab.employee.appreciation.service.EmailHelper;

import com.hrportal.neww.hires.constants.NewHireConstants;

import com.liferay.portal.kernel.portlet.bridges.mvc.MVCPortlet;

import org.osgi.service.component.annotations.Component;

import org.osgi.service.component.annotations.Reference;

import javax.portlet.*;

import java.io.*;

import java.net.URLDecoder;

import java.sql.*;

import java.time.LocalDate;

import java.time.ZoneId;

import java.time.format.DateTimeFormatter;

import java.util.*;

import java.util.concurrent.ThreadLocalRandom;

@Component(

   immediate = true,

   service = Portlet.class,

   property = {

       "com.liferay.portlet.display-category=category.sample",

       "com.liferay.portlet.instanceable=true",

       "javax.portlet.display-name=New Hires",

       "javax.portlet.init-param.template-path=/",

       "javax.portlet.init-param.view-template=/view.jsp",

       "javax.portlet.name=com_mycompany_new_hires",

       "javax.portlet.resource-bundle=content.Language",

       "javax.portlet.security-role-ref=power-user,user"

   }

)

public class NewHire extends MVCPortlet {

   @Reference

   private EmailHelper _emailHelper;

   private static final String FROM_NAME_FOR_BODY = "Birthday Bot";

   @Override

   public void doView(RenderRequest request, RenderResponse response)

           throws IOException, PortletException {

       ZoneId zone = ZoneId.of(NewHireConstants.TIMEZONE_ID);

       LocalDate today = LocalDate.now(zone);

       List<Map<String,String>> rows = new ArrayList<>();

       String error = null;

       try (Connection con = DriverManager.getConnection(

               NewHireConstants.JDBC_URL,

               NewHireConstants.JDBC_USERNAME,

               NewHireConstants.JDBC_PASSWORD);

            PreparedStatement ps = con.prepareStatement(buildQuery())) {

           try (ResultSet rs = ps.executeQuery()) {

               while (rs.next()) {

                   String name = safe(rs.getString(1));

                   String gender = safe(rs.getString(2));

                   String designation = safe(rs.getString(3));

                   String channel = safe(rs.getString(4)); // Replaced department with channel

                   String email = safe(rs.getString(5));

                   String doj = safe(rs.getString(6));     // Extracted DOJ

                   if (name.isEmpty()) continue;

                   Map<String,String> m = new HashMap<>();

                   m.put("name", name);

                   m.put("gender", gender);

                   m.put("designation", designation);

                   m.put("channel", channel);

                   m.put("email", email);

                   m.put("monthYear", parseMonthYear(doj)); // Add Month Header String

                   m.put("avatar", resolveAvatar(gender));

                   rows.add(m);

               }

           }

       } catch (Exception e) {

           error = e.getMessage();

       }

       request.setAttribute("birthdayRows", rows);

       request.setAttribute("birthdayError", error);

       include("/view.jsp", request, response);

   }

   /**

    * 🔥 Query updated to fetch DOJ and Order By it

    */

   private String buildQuery() {

       return "SELECT " +

               NewHireConstants.NAME_COLUMN + ", " +

               NewHireConstants.GENDER_COLUMN + ", " +

               NewHireConstants.DESIGNATION_COLUMN + ", " +

               NewHireConstants.CHANNEL_COLUMN + ", " +

               NewHireConstants.EMAIL_COLUMN + ", " +

               NewHireConstants.DOJ_COLUMN + " " +

               "FROM " + NewHireConstants.TABLE_NAME + " " +

               "WHERE " + NewHireConstants.DOJ_COLUMN + " IS NOT NULL " +

               "AND COALESCE(" +

               " STR_TO_DATE(" + NewHireConstants.DOJ_COLUMN + ", '%Y-%m-%d')," +

               " STR_TO_DATE(" + NewHireConstants.DOJ_COLUMN + ", '%Y%m%d')" +

               ") >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +

               "ORDER BY COALESCE(" +

               " STR_TO_DATE(" + NewHireConstants.DOJ_COLUMN + ", '%Y-%m-%d')," +

               " STR_TO_DATE(" + NewHireConstants.DOJ_COLUMN + ", '%Y%m%d')" +

               ") DESC";

   }

   @Override

   public void serveResource(ResourceRequest request, ResourceResponse response)

           throws IOException {

       response.setContentType("application/json");

       PrintWriter out = response.getWriter();

       String to = request.getParameter("to");

       String name = request.getParameter("name");

       String message = request.getParameter("message");

       if (to == null || to.isEmpty()) {

           out.print("{\"status\":\"error\",\"message\":\"Email missing\"}");

           return;

       }

       try {

           _emailHelper.sendBirthdayWishMail(to, name, message, FROM_NAME_FOR_BODY);

           out.print("{\"status\":\"ok\"}");

       } catch (Exception e) {

           out.print("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");

       }

   }

   private static String resolveAvatar(String gender) {

       String g = gender.toLowerCase();

       if (g.startsWith("m")) {

           return NewHireConstants.MALE_AVATARS[

                   ThreadLocalRandom.current().nextInt(NewHireConstants.MALE_AVATARS.length)

           ];

       }

       if (g.startsWith("f")) {

           return NewHireConstants.FEMALE_AVATARS[

                   ThreadLocalRandom.current().nextInt(NewHireConstants.FEMALE_AVATARS.length)

           ];

       }

       return NewHireConstants.GENERIC_FALLBACK;

   }

   private static String safe(String s) {

       return s == null ? "" : s.trim();

   }

   /**

    * Helper to parse joining date to a readable Month Year (e.g. "March 2026")

    */

   private String parseMonthYear(String doj) {

       if (doj.isEmpty()) return "Recent";

       try {

           LocalDate date;

           if (doj.contains("-")) {

               date = LocalDate.parse(doj); // Handles yyyy-MM-dd

           } else {

               DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");

               date = LocalDate.parse(doj, formatter); // Handles yyyyMMdd

           }

           return date.format(DateTimeFormatter.ofPattern("MMMM yyyy"));

       } catch (Exception e) {

           return "Recent";

       }

   }

}
 