<%@ page import="java.util.List" %>
<%@ page import="com.hrportal.event.nomination.service.model.Nomination" %>
<%@ taglib uri="http://java.sun.com/portlet_2_0" prefix="portlet" %>
<%@ taglib uri="http://liferay.com/tld/theme" prefix="liferay-theme" %>
<%@ taglib uri="http://liferay.com/tld/ui" prefix="liferay-ui" %>

<liferay-theme:defineObjects />
<portlet:defineObjects />

<%
    List<Nomination> nominations = (List<Nomination>) request.getAttribute("nominations");
    Integer nominationsCount = (Integer) request.getAttribute("nominationsCount");
    if (nominations == null) {
        nominations = new java.util.ArrayList<>();
        nominationsCount = 0;
    }
%>

<link rel="stylesheet" href="<%= request.getContextPath() %>/css/main.css" />

<div class="nomination-widget" style="padding:16px; background:#fff; border:1px solid #e5e7eb; border-radius:8px;">
  <div style="display:flex; align-items:center; justify-content:space-between; margin-bottom:12px;">
    <h3 style="margin:0; font-size:1.125rem;">Nominations (<%= nominationsCount %>)</h3>
  </div>

  <table style="width:100%; border-collapse:collapse;">
    <thead>
      <tr style="background:#f3f4f6;">
        <th style="padding:8px; text-align:left; border-bottom:1px solid #e5e7eb;">Event</th>
        <th style="padding:8px; text-align:left; border-bottom:1px solid #e5e7eb;">Nominee</th>
        <th style="padding:8px; text-align:left; border-bottom:1px solid #e5e7eb;">Designation</th>
        <th style="padding:8px; text-align:left; border-bottom:1px solid #e5e7eb;">Nominator</th>
        <th style="padding:8px; text-align:left; border-bottom:1px solid #e5e7eb;">Type</th>
      </tr>
    </thead>
    <tbody>
      <%
        if (nominations.isEmpty()) {
      %>
        <tr>
          <td colspan="6" style="padding:16px; text-align:center; color:#6b7280;">No nominations found.</td>
        </tr>
      <%
        } else {
          for (Nomination n : nominations) {
      %>
        <tr>
          <td style="padding:8px; border-bottom:1px solid #f3f4f6;"><%= n.getEventName() %></td>
          <td style="padding:8px; border-bottom:1px solid #f3f4f6;"><%= n.getNomineeName() %> (<%= n.getNomineeEmployeeId() %>)</td>
          <td style="padding:8px; border-bottom:1px solid #f3f4f6;"><%= n.getNomineeDesignation() %></td>
          <td style="padding:8px; border-bottom:1px solid #f3f4f6;"><%= n.getNominatorScreenName() != null ? n.getNominatorScreenName() : n.getNominatorUserId() %></td>
          <td style="padding:8px; border-bottom:1px solid #f3f4f6;"><%= n.getNominationType() %></td>
        </tr>
      <%
          }
        }
      %>
    </tbody>
  </table>
</div>
