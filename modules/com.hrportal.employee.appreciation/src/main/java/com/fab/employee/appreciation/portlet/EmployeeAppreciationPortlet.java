package com.fab.employee.appreciation.portlet;

import com.fab.employee.appreciation.constants.AppreciationPortletKeys;
import com.fab.employee.appreciation.service.DbLookupService;
import com.fab.employee.appreciation.service.DbLookupService.EmployeeRecord;

import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCPortlet;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.PortalUtil;

import javax.servlet.http.HttpServletRequest;
import java.net.URLDecoder;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.Optional;

import javax.portlet.Portlet;
import javax.portlet.PortletException;
import javax.portlet.ResourceRequest;
import javax.portlet.ResourceResponse;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

@Component(
    immediate = true,
    property = {
        "com.liferay.portlet.display-category=category.sample",
        "com.liferay.portlet.instanceable=true",
        "javax.portlet.display-name=Employee Appreciation",
        "javax.portlet.init-param.template-path=/",
        "javax.portlet.init-param.view-template=/view.jsp",
        "javax.portlet.name=" + AppreciationPortletKeys.EMPLOYEE_APPRECIATION,
        "javax.portlet.security-role-ref=power-user,user"
    },
    service = Portlet.class
)
public class EmployeeAppreciationPortlet extends MVCPortlet {

    private static final Log _log = LogFactoryUtil.getLog(EmployeeAppreciationPortlet.class);

    @Reference
    private DbLookupService _dbLookupService;

    @Override
    public void serveResource(ResourceRequest resourceRequest, ResourceResponse resourceResponse)
            throws IOException, PortletException {

        String resourceID = resourceRequest.getResourceID();
        _log.info("--- [APPRECIATION PORTLET] serveResource invoked. resourceID=" + resourceID + " ---");

        if ("ping".equals(resourceID)) {
            handlePing(resourceRequest, resourceResponse);
        } else if ("employeeLookup".equals(resourceID)) {
            handleEmployeeLookup(resourceRequest, resourceResponse);
        } else {
            _log.warn("--- [APPRECIATION PORTLET] No handler for resourceID: " + resourceID + " — delegating ---");
            super.serveResource(resourceRequest, resourceResponse);
        }
    }

    private void handlePing(ResourceRequest resourceRequest, ResourceResponse resourceResponse) throws IOException {
        _log.info("--- [PING] Appreciation ping handler executing ---");
        resourceResponse.setContentType("application/json");
        JSONObject jsonResponse = JSONFactoryUtil.createJSONObject();
        jsonResponse.put("status", "pong");
        jsonResponse.put("time", System.currentTimeMillis());
        try (PrintWriter writer = resourceResponse.getWriter()) {
            writer.print(jsonResponse.toString());
            writer.flush();
            _log.info("--- [PING] SUCCESS: response flushed ---");
        } catch (Exception e) {
            _log.error("--- [PING] FATAL: Failed to write response ---", e);
        }
    }

    private void handleEmployeeLookup(ResourceRequest resourceRequest, ResourceResponse resourceResponse) throws IOException {
        _log.info("--- [LOOKUP] Appreciation employeeLookup handler executing ---");

        resourceResponse.setContentType("application/json");
        JSONObject jsonResponse = JSONFactoryUtil.createJSONObject();
        String employeeId = null;

        // Manual query parsing (handles both namespaced and raw query)
        try {
            HttpServletRequest httpReq = PortalUtil.getOriginalServletRequest(PortalUtil.getHttpServletRequest(resourceRequest));
            String queryString = httpReq.getQueryString();

            _log.info("--- [LOOKUP] Raw Query String: " + queryString);

            if (Validator.isNotNull(queryString)) {
                String[] params = queryString.split("&");
                for (String param : params) {
                    if (param.startsWith("employeeId=")) {
                        employeeId = param.substring("employeeId=".length());
                        employeeId = URLDecoder.decode(employeeId, "UTF-8");
                        break;
                    }
                }
            }
            _log.info("--- [LOOKUP] Parsed employeeId: " + employeeId);

        } catch (Exception e) {
            _log.error("--- [LOOKUP] FATAL: Could not parse query string ---", e);
            jsonResponse.put("status", "error");
            jsonResponse.put("message", "Error reading request: " + e.getMessage());
        }

        // Continue with lookup
        if (_dbLookupService == null) {
            _log.error("--- [LOOKUP] ERROR: DbLookupService is null ---");
            jsonResponse.put("status", "error");
            jsonResponse.put("message", "Internal System Error: Data service unavailable.");
        } else if (Validator.isNull(employeeId)) {
            _log.warn("--- [LOOKUP] WARNING: employeeId is null or empty after parse ---");
            jsonResponse.put("status", "error");
            jsonResponse.put("message", "Employee ID cannot be empty.");
        } else {
            try {
                _log.info("--- [LOOKUP] Searching DB for employeeId: " + employeeId);
                Optional<EmployeeRecord> empOpt = _dbLookupService.findEmployeeById(employeeId);

                if (empOpt.isPresent()) {
                    EmployeeRecord emp = empOpt.get();
                    jsonResponse.put("status", "ok");
                    // expose expected fields
                    jsonResponse.put("employeeName", emp.name != null ? emp.name : "");
                    jsonResponse.put("designation", emp.designation != null ? emp.designation : "");
                    _log.info("--- [LOOKUP] SUCCESS: Found employee: " + emp.name + " (" + emp.email + ")");
                } else {
                    jsonResponse.put("status", "not-found");
                    jsonResponse.put("message", "Employee ID " + employeeId + " not found.");
                    _log.warn("--- [LOOKUP] NOT FOUND: employeeId=" + employeeId);
                }
            } catch (Exception e) {
                _log.error("--- [LOOKUP] FATAL: Unexpected exception during lookup ---", e);
                jsonResponse.put("status", "error");
                jsonResponse.put("message", "Server Error: " + e.getClass().getSimpleName());
            }
        }

        try (PrintWriter writer = resourceResponse.getWriter()) {
            writer.print(jsonResponse.toString());
            writer.flush();
            _log.info("--- [LOOKUP] Response flushed ---");
        } catch (Exception e) {
            _log.error("--- [LOOKUP] FATAL: Failed to write final response ---", e);
        }
    }
}