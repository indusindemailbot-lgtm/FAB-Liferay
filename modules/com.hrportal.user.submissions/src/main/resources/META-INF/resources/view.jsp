<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.text.SimpleDateFormat" %>

<%@ taglib uri="http://liferay.com/tld/theme" prefix="liferay-theme" %>
<%@ taglib uri="http://java.sun.com/portlet_2_0" prefix="portlet" %>

<liferay-theme:defineObjects />
<portlet:defineObjects />

<%
    @SuppressWarnings("unchecked")
    List<Map<String, Object>> rows =
        (List<Map<String, Object>>) request.getAttribute("mySubmissionsRows");

    String currentScreenName = (String) request.getAttribute("currentScreenName");

    SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm");
%>

<link rel="stylesheet" href="<%= request.getContextPath() %>/css/main.css" />

<div class="upload-form" style="margin-top:18px; padding:12px;">
    <h3 style="margin-top:0;margin-bottom:4px;">My Appreciations &amp; RNR Nominations</h3>

    <div style="font-size:12px;color:#6b7280;margin-bottom:12px;">
        <% if (themeDisplay.isSignedIn()) { %>
            Showing entries submitted by <strong><%= currentScreenName %></strong>
            (includes Pending, Approved and Rejected).
        <% } else { %>
            Please sign in to see your submissions.
        <% } %>
    </div>

    <% if (rows == null || rows.isEmpty()) { %>
        <div style="font-size:13px;color:#6b7280;">
            You haven’t submitted any Customer Appreciations or RNR Nominations yet.
        </div>
    <% } else { %>

        <style>
            .my-items-type-badge {
                display: inline-block;
                padding: 2px 8px;
                border-radius: 999px;
                border: 1px solid #e5e7eb;
                font-size: 0.78rem;
            }
            .my-items-type-badge--app {
                border-color: #fecaca;
                background: #fef2f2;
                color: #b91c1c;
            }
            .my-items-type-badge--rnr {
                border-color: #bfdbfe;
                background: #eff6ff;
                color: #1d4ed8;
            }

            .my-items-status {
                font-weight: 500;
                font-size: 0.85rem;
            }
            .my-items-status--pending {
                color: #b45309;
            }
            .my-items-status--approved {
                color: #15803d;
            }
            .my-items-status--rejected {
                color: #b91c1c;
            }
        </style>

        <div style="overflow-x:auto;">
            <table style="width:100%; border-collapse:collapse;">
                <thead>
                    <tr style="background:#f3f4f6;">
                        <th style="padding:8px; text-align:left; border-bottom:1px solid #e5e7eb; font-size:12px; text-transform:uppercase; letter-spacing:0.03em; color:#4b5563;">
                            Employee Name
                        </th>
                        <th style="padding:8px; text-align:left; border-bottom:1px solid #e5e7eb; font-size:12px; text-transform:uppercase; letter-spacing:0.03em; color:#4b5563;">
                            Type
                        </th>
                        <th style="padding:8px; text-align:left; border-bottom:1px solid #e5e7eb; font-size:12px; text-transform:uppercase; letter-spacing:0.03em; color:#4b5563;">
                            Date of Submission
                        </th>
                        <th style="padding:8px; text-align:left; border-bottom:1px solid #e5e7eb; font-size:12px; text-transform:uppercase; letter-spacing:0.03em; color:#4b5563;">
                            Status
                        </th>
                    </tr>
                </thead>
                <tbody>
                    <%
                        int idx = 0;
                        for (Map<String, Object> row : rows) {
                            boolean stripe = (idx % 2 == 1);
                            idx++;

                            String employeeName = (String) row.get("employeeName");
                            String type = (String) row.get("type");
                            java.util.Date createdDate = (java.util.Date) row.get("createdDate");
                            String statusLabel = (String) row.get("statusLabel");

                            String typeClass = "my-items-type-badge";
                            if ("RNR Nomination".equals(type)) {
                                typeClass += " my-items-type-badge--rnr";
                            } else {
                                typeClass += " my-items-type-badge--app";
                            }

                            String statusClass = "my-items-status";
                            if ("Approved".equalsIgnoreCase(statusLabel)) {
                                statusClass += " my-items-status--approved";
                            } else if ("Rejected".equalsIgnoreCase(statusLabel)) {
                                statusClass += " my-items-status--rejected";
                            } else {
                                statusClass += " my-items-status--pending";
                            }
                    %>
                        <tr <%= stripe ? "style=\"background:#f9fafb;\"" : "" %>>
                            <td style="padding:8px; border-bottom:1px solid #e5e7eb;">
                                <%= employeeName != null ? employeeName : "" %>
                            </td>
                            <td style="padding:8px; border-bottom:1px solid #e5e7eb;">
                                <span class="<%= typeClass %>"><%= type %></span>
                            </td>
                            <td style="padding:8px; border-bottom:1px solid #e5e7eb;">
                                <%= (createdDate != null) ? sdf.format(createdDate) : "" %>
                            </td>
                            <td style="padding:8px; border-bottom:1px solid #e5e7eb;">
                                <span class="<%= statusClass %>"><%= statusLabel %></span>
                            </td>
                        </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    <% } %>
</div>
