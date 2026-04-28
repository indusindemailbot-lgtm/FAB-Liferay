package com.mycompany.birthday.party.portlet;

import com.fab.employee.appreciation.service.EmailHelper;

import com.liferay.portal.kernel.log.Log;

import com.liferay.portal.kernel.log.LogFactoryUtil;

import com.liferay.portal.kernel.model.User;

import com.liferay.portal.kernel.portlet.bridges.mvc.MVCPortlet;

import com.liferay.portal.kernel.theme.ThemeDisplay;

import com.liferay.portal.kernel.util.WebKeys;

import com.liferay.portal.kernel.util.ParamUtil;

import com.mycompany.birthday.party.constants.BirthdayPartyConstants;

import java.io.IOException;

import java.io.PrintWriter;

import java.sql.*;

import java.time.*;

import java.time.format.DateTimeFormatter;

import java.util.*;

import java.util.Date;

import java.util.concurrent.ThreadLocalRandom;

import javax.portlet.*;

import org.osgi.service.component.annotations.Component;

import org.osgi.service.component.annotations.Reference;

@Component(

    immediate = true,

    service = Portlet.class,

    property = {

        "com.liferay.portlet.display-category=category.sample",

        "com.liferay.portlet.instanceable=true",

        "javax.portlet.display-name=Birthday Party (DB)",

        "javax.portlet.init-param.template-path=/",

        "javax.portlet.init-param.view-template=/view.jsp",

        "javax.portlet.name=com_mycompany_birthday_party_BirthdayPartyPortlet",

        "javax.portlet.resource-bundle=content.Language",

        "javax.portlet.security-role-ref=power-user,user"

    }

)

public class BirthdayParty extends MVCPortlet {

    private static final Log _log = LogFactoryUtil.getLog(BirthdayParty.class);

    @Reference

    private EmailHelper _emailHelper;

    private static final String FROM_NAME_FOR_BODY = "Birthday Bot";

    @Override

    public void doView(RenderRequest request, RenderResponse response)

            throws IOException, PortletException {

        ZoneId zone = ZoneId.of(BirthdayPartyConstants.TIMEZONE_ID);

        LocalDate today = LocalDate.now(zone);

        LocalDate endDate = today.plusDays(7);

        List<Map<String,String>> birthdayRows = new ArrayList<>();

        List<Map<String,String>> anniversaryRows = new ArrayList<>();

        List<Map<String,String>> upcomingBirthdayRows = new ArrayList<>();

        List<Map<String,String>> upcomingAnniversaryRows = new ArrayList<>();

        String error = null;

        try (Connection con = DriverManager.getConnection(

                BirthdayPartyConstants.JDBC_URL,

                BirthdayPartyConstants.JDBC_USERNAME,

                BirthdayPartyConstants.JDBC_PASSWORD)) {

            String sql = BirthdayPartyConstants.FETCH_EMPLOYEE_QUERY;

            try (PreparedStatement ps = con.prepareStatement(sql);

                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String,String> map = buildRowMap(rs);

                    Date dob = rs.getDate(BirthdayPartyConstants.DOB_COLUMN);

                    Date doj = rs.getDate(BirthdayPartyConstants.DOJ_COLUMN);

                    // ===== BIRTHDAY =====

                    if (dob != null) {

                        LocalDate nextBirthday =

                            ((java.sql.Date) dob).toLocalDate().withYear(today.getYear());

                        if (nextBirthday.isBefore(today))

                            nextBirthday = nextBirthday.plusYears(1);

                        if (nextBirthday.equals(today))

                            birthdayRows.add(map);

                        if (!nextBirthday.isBefore(today) && !nextBirthday.isAfter(endDate)) {

                            Map<String,String> up = new HashMap<>(map);

                            up.put("eventDate", formatWithSuffix(nextBirthday));

                            up.put("eventDateRaw", nextBirthday.toString());

                            upcomingBirthdayRows.add(up);

                        }

                    }

                    // ===== ANNIVERSARY =====

                    if (doj != null) {

                        LocalDate nextAnniversary =

                            ((java.sql.Date) doj).toLocalDate().withYear(today.getYear());

                        if (nextAnniversary.isBefore(today))

                            nextAnniversary = nextAnniversary.plusYears(1);

                        int years =

                            today.getYear() -

                            ((java.sql.Date) doj).toLocalDate().getYear();

                        if (nextAnniversary.equals(today)) {

                            Map<String,String> ann = new HashMap<>(map);

                            ann.put("years", String.valueOf(years));

                            anniversaryRows.add(ann);

                        }

                        if (!nextAnniversary.isBefore(today) && !nextAnniversary.isAfter(endDate)) {

                            Map<String,String> up = new HashMap<>(map);

                            up.put("years", String.valueOf(years));

                            up.put("eventDate", formatWithSuffix(nextAnniversary));

                            up.put("eventDateRaw", nextAnniversary.toString());

                            upcomingAnniversaryRows.add(up);

                        }

                    }

                }

            }

            upcomingBirthdayRows.sort(Comparator.comparing(

                m -> LocalDate.parse(m.get("eventDateRaw"))));

            upcomingAnniversaryRows.sort(Comparator.comparing(

                m -> LocalDate.parse(m.get("eventDateRaw"))));

        } catch (Exception e) {

            error = e.getMessage();

            _log.error("Database connection or query failed", e);

        }

        request.setAttribute("birthdayRows", birthdayRows);

        request.setAttribute("anniversaryRows", anniversaryRows);

        request.setAttribute("upcomingBirthdayRows", upcomingBirthdayRows);

        request.setAttribute("upcomingAnniversaryRows", upcomingAnniversaryRows);

        request.setAttribute("birthdayError", error);

        include("/view.jsp", request, response);

    }

    @Override

    public void serveResource(ResourceRequest resourceRequest, ResourceResponse resourceResponse)

            throws IOException, PortletException {

        String email = ParamUtil.getString(resourceRequest, "email");

        String name = ParamUtil.getString(resourceRequest, "name");

        String message = ParamUtil.getString(resourceRequest, "message");

        String imageUrl = ParamUtil.getString(resourceRequest, "imageUrl"); 

        try {

            // ✅ UPDATED: Now it checks if BOTH message and image are empty

            if (email.isEmpty() || (message.isEmpty() && imageUrl.isEmpty())) {

                _log.warn("Attempted to send a wish with empty email or no content. Name: " + name);

                resourceResponse.setProperty(ResourceResponse.HTTP_STATUS_CODE, "400");

                return;

            }

            _log.info("Preparing to send wish to: " + name + " (" + email + ") with image: " + imageUrl);

            ThemeDisplay themeDisplay = (ThemeDisplay) resourceRequest.getAttribute(WebKeys.THEME_DISPLAY);

            String actualSenderName = themeDisplay.getUser().getFullName();

            if (_emailHelper != null) {

                _emailHelper.sendBirthdayWishMail(email, name, message, actualSenderName, imageUrl);

                _log.info("Successfully handed off to EmailHelper for " + email);

            } else {

                _log.error("EmailHelper reference is null! OSGi component might not be active.");

            }

            PrintWriter writer = resourceResponse.getWriter();

            writer.write("success");

            writer.flush();

        } catch (Exception e) {

            _log.error("Failed to send wish to " + email, e);

            resourceResponse.setProperty(ResourceResponse.HTTP_STATUS_CODE, "500");

        }

    }

    private Map<String,String> buildRowMap(ResultSet rs) throws Exception {

        Map<String,String> m = new HashMap<>();

        m.put("name", rs.getString(BirthdayPartyConstants.NAME_COLUMN));

        m.put("gender", rs.getString(BirthdayPartyConstants.GENDER_COLUMN));

        m.put("designation", rs.getString(BirthdayPartyConstants.DESIGNATION_COLUMN));

        m.put("channel", rs.getString(BirthdayPartyConstants.CHANNEL_COLUMN));

        m.put("email", rs.getString(BirthdayPartyConstants.EMAIL_COLUMN));

        m.put("avatar", resolveAvatar(rs.getString(BirthdayPartyConstants.GENDER_COLUMN)));

        return m;

    }

    private static String formatWithSuffix(LocalDate date) {

        int day = date.getDayOfMonth();

        String suffix = "th";

        if (day % 10 == 1 && day != 11) suffix = "st";

        else if (day % 10 == 2 && day != 12) suffix = "nd";

        else if (day % 10 == 3 && day != 13) suffix = "rd";

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM yyyy");

        return day + suffix + " " + date.format(fmt);

    }

    private static String resolveAvatar(String genderRaw) {

        String g = genderRaw == null ? "" : genderRaw.toLowerCase();

        if (g.startsWith("m"))

            return BirthdayPartyConstants.MALE_AVATARS[

                ThreadLocalRandom.current().nextInt(

                    BirthdayPartyConstants.MALE_AVATARS.length)];

        if (g.startsWith("f"))

            return BirthdayPartyConstants.FEMALE_AVATARS[

                ThreadLocalRandom.current().nextInt(

                    BirthdayPartyConstants.FEMALE_AVATARS.length)];

        return BirthdayPartyConstants.GENERIC_FALLBACK;

    }

}