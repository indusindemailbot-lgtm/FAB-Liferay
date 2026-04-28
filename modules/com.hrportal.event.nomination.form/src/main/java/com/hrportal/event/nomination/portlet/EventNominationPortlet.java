package com.hrportal.event.nomination.portlet;

import com.hrportal.event.nomination.servicee.DbLookupService;
import com.hrportal.event.nomination.servicee.DbLookupService.EmployeeRecord;
import com.hrportal.event.entity.service.model.Event;
import com.hrportal.event.entity.service.service.EventLocalService;

import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCPortlet;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.PortalUtil;
import com.hrportal.event.nomination.constants.EventNominationPortletKeys;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLDecoder;
import java.util.List;
import java.util.Optional;

import javax.portlet.Portlet;
import javax.portlet.PortletException;
import javax.portlet.ResourceRequest;
import javax.portlet.ResourceResponse;
import javax.servlet.http.HttpServletRequest;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

@Component(
    immediate = true,
    property = {
        "com.liferay.portlet.display-category=category.sample",
        "com.liferay.portlet.instanceable=true",
        "javax.portlet.display-name=Event Nomination",
        "javax.portlet.init-param.template-path=/",
        "javax.portlet.init-param.view-template=/view.jsp",
        "javax.portlet.name=" + EventNominationPortletKeys.EVENT_NOMINATION,
        "javax.portlet.security-role-ref=power-user,user"
    },
    service = Portlet.class
)
public class EventNominationPortlet extends MVCPortlet {

    private static final Log _log = LogFactoryUtil.getLog(EventNominationPortlet.class);

    @Reference
    private DbLookupService _dbLookupService;

    @Reference
    private EventLocalService _eventLocalService;

    @Override
    public void serveResource(ResourceRequest resourceRequest, ResourceResponse resourceResponse)
            throws IOException, PortletException {

        String resourceID = resourceRequest.getResourceID();
        _log.info("[EVENT-PORTLET] serveResource id=" + resourceID);

        if ("employeeLookup".equals(resourceID)) {
            handleEmployeeLookup(resourceRequest, resourceResponse);
        } else if ("employeeListByManager".equals(resourceID)) {
            handleEmployeeListByManager(resourceRequest, resourceResponse);
        } else if ("activeEvents".equals(resourceID)) {
            handleActiveEvents(resourceRequest, resourceResponse);
        } else {
            _log.warn("[EVENT-PORTLET] Unknown resource id=" + resourceID);
            super.serveResource(resourceRequest, resourceResponse);
        }
    }

    /**
     * activeEvents -> returns currently active events (JSON array)
     */
    private void handleActiveEvents(ResourceRequest resourceRequest, ResourceResponse resourceResponse) throws IOException {
        resourceResponse.setContentType("application/json");
        JSONArray arr = JSONFactoryUtil.createJSONArray();

        try {
            List<Event> events = _eventLocalService.getActiveEvents();
            if (events != null) {
                for (Event e : events) {
                    JSONObject jo = JSONFactoryUtil.createJSONObject();
                    jo.put("eventId", e.getEventId());
                    jo.put("name", e.getName());
                    jo.put("description", e.getDescription());
                    jo.put("startDate", (e.getStartDate() != null) ? e.getStartDate().getTime() : 0L);
                    jo.put("endDate", (e.getEndDate() != null) ? e.getEndDate().getTime() : 0L);
                    arr.put(jo);
                }
            }
        } catch (Throwable t) {
            _log.error("[EVENT-PORTLET] Failed to fetch active events", t);
        }

        try (PrintWriter w = resourceResponse.getWriter()) {
            w.print(arr.toString());
            w.flush();
        } catch (Exception e) {
            _log.error("[EVENT-PORTLET] Failed to write activeEvents response", e);
        }
    }

    /**
     * Employee lookup for a single employeeId (self nomination).
     * Robustly reads original HttpServletRequest query string if ResourceRequest.getParameter returns null.
     */
    private void handleEmployeeLookup(ResourceRequest resourceRequest, ResourceResponse resourceResponse) throws IOException {
        resourceResponse.setContentType("application/json");
        JSONObject jsonResponse = JSONFactoryUtil.createJSONObject();

        String employeeId = null;

        // --- MANUAL PARSE: try extracting from original HttpServletRequest query string ---
        try {
            HttpServletRequest httpReq = PortalUtil.getOriginalServletRequest(
                    PortalUtil.getHttpServletRequest(resourceRequest));
            String queryString = (httpReq != null) ? httpReq.getQueryString() : null;

            _log.info("[LOOKUP] employeeLookup called. raw QueryString: " + queryString);

            if (Validator.isNotNull(queryString)) {
                String[] params = queryString.split("&");
                for (String param : params) {
                    int idx = param.indexOf("employeeId=");
                    if (idx != -1) {
                        employeeId = param.substring(idx + "employeeId=".length());
                        try {
                            employeeId = URLDecoder.decode(employeeId, "UTF-8");
                        } catch (Exception de) {
                            _log.warn("[LOOKUP] URL decode failed for employeeId='" + employeeId + "'", de);
                        }
                        break;
                    }
                }
            }
            _log.info("[LOOKUP] Manually parsed employeeId = " + employeeId);
        } catch (Throwable t) {
            _log.error("[LOOKUP] Failed to read original HttpServletRequest query string", t);
        }

        // Fallback: try ResourceRequest parameters (safe)
        if (Validator.isNull(employeeId)) {
            try {
                String paramFromRR = resourceRequest.getParameter("employeeId");
                _log.debug("[LOOKUP] resourceRequest.getParameter(\"employeeId\") -> " + paramFromRR);
                if (Validator.isNotNull(paramFromRR)) {
                    employeeId = paramFromRR;
                }
            } catch (Throwable t) {
                _log.warn("[LOOKUP] resourceRequest.getParameter threw", t);
            }
        }

        // Final check
        if (_dbLookupService == null) {
            _log.error("[LOOKUP] DbLookupService is null!");
            jsonResponse.put("status", "error");
            jsonResponse.put("message", "DbLookupService unavailable");
        } else if (Validator.isNull(employeeId)) {
            _log.warn("[LOOKUP] Missing employeeId parameter after manual parse and ResourceRequest fallback");
            jsonResponse.put("status", "error");
            jsonResponse.put("message", "Employee ID cannot be empty.");
        } else {
            try {
                String empIdTrim = employeeId.trim();
                _log.info("[LOOKUP] Searching for employeeId='" + empIdTrim + "' via DbLookupService");
                Optional<EmployeeRecord> empOpt = _dbLookupService.findEmployeeById(empIdTrim);

                if (empOpt.isPresent()) {
                    EmployeeRecord emp = empOpt.get();
                    String name = safe(emp.name);
                    String designation = safe(emp.designation).toUpperCase();

                    _log.info("[LOOKUP] Found employee -> id=" + empIdTrim + ", name='" + name + "', designation='" + designation + "'");

                    jsonResponse.put("status", "ok");
                    jsonResponse.put("employeeId", empIdTrim);
                    jsonResponse.put("employeeName", name);
                    jsonResponse.put("designation", designation);
                } else {
                    _log.info("[LOOKUP] No employee found for id='" + empIdTrim + "'");
                    jsonResponse.put("status", "not-found");
                    jsonResponse.put("message", "Employee not found for ID: " + empIdTrim);
                }
            } catch (Exception e) {
                _log.error("[LOOKUP] Exception while looking up employee", e);
                jsonResponse.put("status", "error");
                jsonResponse.put("message", "Server error: " + e.getClass().getSimpleName());
            }
        }

        try (PrintWriter writer = resourceResponse.getWriter()) {
            writer.print(jsonResponse.toString());
            writer.flush();
            _log.debug("[LOOKUP] Response flushed for employeeLookup");
        } catch (Exception e) {
            _log.error("[LOOKUP] Failed to write response for employeeLookup", e);
        }
    }

    /**
     * Return list of direct reports for the logged-in manager.
     * Each employee object: { employeeId, name, designation }
     */
    private void handleEmployeeListByManager(ResourceRequest resourceRequest, ResourceResponse resourceResponse) throws IOException {
        resourceResponse.setContentType("application/json");
        JSONObject jsonResponse = JSONFactoryUtil.createJSONObject();

        ThemeDisplay td = (ThemeDisplay) resourceRequest.getAttribute(WebKeys.THEME_DISPLAY);
        if (td == null || td.getUser() == null) {
            _log.warn("[MANAGER-LIST] Could not determine ThemeDisplay/user");
            jsonResponse.put("status", "error");
            jsonResponse.put("message", "Cannot determine user");
            try (PrintWriter w = resourceResponse.getWriter()) { w.print(jsonResponse.toString()); w.flush(); }
            return;
        }

        String managerScreenName = td.getUser().getScreenName();
        _log.info("[MANAGER-LIST] managerScreenName='" + managerScreenName + "'");

        if (_dbLookupService == null) {
            _log.error("[MANAGER-LIST] DbLookupService is null!");
            jsonResponse.put("status", "error");
            jsonResponse.put("message", "DbLookupService unavailable");
        } else {
            try {
                Optional<List<EmployeeRecord>> listOpt = _dbLookupService.findEmployeesByManager(managerScreenName);

                if (listOpt.isPresent()) {
                    List<EmployeeRecord> list = listOpt.get();
                    _log.info("[MANAGER-LIST] Found " + list.size() + " direct reports for manager=" + managerScreenName);

                    JSONArray arr = JSONFactoryUtil.createJSONArray();
                    for (EmployeeRecord e : list) {
                        JSONObject je = JSONFactoryUtil.createJSONObject();

                        String id = normalizePrintable(safe(e.id));
                        String name = normalizePrintable(safe(e.name));
                        String designation = normalizePrintable(safe(e.designation)).toUpperCase();

                        je.put("employeeId", id);
                        je.put("name", name);
                        je.put("designation", designation);

                        _log.debug("[MANAGER-LIST] adding employee -> id=" + id + ", name='" + name + "', designation='" + designation + "'");

                        arr.put(je);
                    }

                    jsonResponse.put("status", "ok");
                    jsonResponse.put("employees", arr);
                } else {
                    _log.info("[MANAGER-LIST] No direct reports found for manager=" + managerScreenName);
                    jsonResponse.put("status", "not-found");
                    jsonResponse.put("message", "No direct reports");
                }
            } catch (Exception e) {
                _log.error("[MANAGER-LIST] Exception while fetching direct reports for manager=" + managerScreenName, e);
                jsonResponse.put("status", "error");
                jsonResponse.put("message", "Server error: " + e.getClass().getSimpleName());
            }
        }

        try (PrintWriter w = resourceResponse.getWriter()) {
            w.print(jsonResponse.toString());
            w.flush();
            _log.debug("[MANAGER-LIST] Response flushed for employeeListByManager");
        } catch (Exception e) {
            _log.error("[MANAGER-LIST] Failed to write response", e);
        }
    }

    private static String safe(String s) {
        return s == null ? "" : s.trim();
    }

    /**
     * Remove/replace non-printable/control characters that sometimes appear
     * due to charset mismatches or bad DB data. Keeps normal printable characters.
     */
    private static String normalizePrintable(String s) {
        if (s == null) return "";
        // replace control characters (except newline/tab) with space
        String cleaned = s.replaceAll("[\\p{Cntrl}&&[^\r\n\t]]+", " ");
        // collapse multiple spaces
        cleaned = cleaned.replaceAll("\\s{2,}", " ").trim();
        return cleaned;
    }
}
