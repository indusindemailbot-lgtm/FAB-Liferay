package com.fab.employee.rnrnomination.portlet;

import com.fab.employee.rnrnomination.constants.RNRNominationPortletKeys;
import com.fab.employee.rnrnomination.service.DbLookupService;
import com.fab.employee.rnrnomination.service.DbLookupService.EmployeeRecord;

import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCPortlet;
import com.liferay.portal.kernel.util.Validator;
// [NEW IMPORTS]
import com.liferay.portal.kernel.util.PortalUtil;
import javax.servlet.http.HttpServletRequest;
import java.net.URLDecoder;
// [END NEW IMPORTS]

import java.io.IOException;
import java.io.PrintWriter;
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
        "javax.portlet.display-name=RNR Nomination",
        "javax.portlet.init-param.template-path=/",
        "javax.portlet.init-param.view-template=/view.jsp",
        "javax.portlet.name=" + RNRNominationPortletKeys.RNR_NOMINATION,
        "javax.portlet.security-role-ref=power-user,user"
    },
    service = Portlet.class
)
public class RNRNominationPortlet extends MVCPortlet {

    private static final Log _log = LogFactoryUtil.getLog(RNRNominationPortlet.class);

    @Reference
    private DbLookupService _dbLookupService;
    
    @Override
    public void serveResource(ResourceRequest resourceRequest, ResourceResponse resourceResponse)
            throws IOException, PortletException {

        String resourceID = resourceRequest.getResourceID();
        
        _log.info("--- [PORTLET] serveResource Invoked. Resource ID: " + resourceID + " ---");

        if ("ping".equals(resourceID)) {
            handlePing(resourceRequest, resourceResponse);
        } else if ("employeeLookup".equals(resourceID)) {
            handleEmployeeLookup(resourceRequest, resourceResponse);
        } else {
            _log.warn("--- [PORTLET] No handler for resourceID: " + resourceID + " ---");
            super.serveResource(resourceRequest, resourceResponse);
        }
    }

    // handlePing method (no changes)
    private void handlePing(ResourceRequest resourceRequest, ResourceResponse resourceResponse) throws IOException {
        _log.warn("--- [PING] Ping handler executing... ---"); 
        resourceResponse.setContentType("application/json");
        JSONObject jsonResponse = JSONFactoryUtil.createJSONObject();
        jsonResponse.put("status", "pong");
        jsonResponse.put("time", System.currentTimeMillis());
        try (PrintWriter writer = resourceResponse.getWriter()) {
            writer.print(jsonResponse.toString());
            writer.flush();
            _log.info("--- [PING] SUCCESS: Ping response flushed. ---");
        } catch (Exception e) {
            _log.error("--- [PING] FATAL: Failed to write Ping response. ---", e);
        }
    }

    // handleEmployeeLookup method (UPDATED)
    private void handleEmployeeLookup(ResourceRequest resourceRequest, ResourceResponse resourceResponse) throws IOException {
        _log.info("--- [LOOKUP] Employee Lookup handler executing... ---");

        resourceResponse.setContentType("application/json"); 
        JSONObject jsonResponse = JSONFactoryUtil.createJSONObject();
        String employeeId = null;

        // --- [NEW LOGIC] ---
        // Manually parse the query string from the underlying HttpServletRequest
        try {
            HttpServletRequest httpReq = PortalUtil.getOriginalServletRequest(PortalUtil.getHttpServletRequest(resourceRequest));
            String queryString = httpReq.getQueryString();
            
            _log.info("--- [LOOKUP] Raw Query String: " + queryString + " ---");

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
            _log.info("--- [LOOKUP] Manually parsed employeeId: " + employeeId + " ---");

        } catch (Exception e) {
            _log.error("--- [LOOKUP] FATAL: Could not parse query string. ---", e);
            jsonResponse.put("status", "error");
            jsonResponse.put("message", "Error reading request: " + e.getMessage());
        }
        // --- [END NEW LOGIC] ---

        // Continue with the original logic, using the manually parsed employeeId
        if (_dbLookupService == null) {
            _log.error("--- [LOOKUP] ERROR: DbLookupService is NULL! Check OSGi logs. ---");
            jsonResponse.put("status", "error");
            jsonResponse.put("message", "Internal System Error: Data service unavailable.");
        } else if (Validator.isNull(employeeId)) {
            // This log will now be 100% accurate.
            _log.warn("--- [LOOKUP] WARNING: Employee ID parameter is null or empty after manual parse. ---");
            jsonResponse.put("status", "error");
            jsonResponse.put("message", "Employee ID cannot be empty.");
        } else {
            try {
                _log.info("--- [LOOKUP] Searching for employee ID: " + employeeId + " ---");
                Optional<EmployeeRecord> empOpt = _dbLookupService.findEmployeeById(employeeId);

                if (empOpt.isPresent()) {
                    EmployeeRecord emp = empOpt.get();
                    jsonResponse.put("status", "ok");
                    jsonResponse.put("employeeName", emp.name); 
                    jsonResponse.put("designation", emp.designation);
                    _log.info("--- [LOOKUP] SUCCESS: Found employee: " + emp.name);
                } else {
                    jsonResponse.put("status", "not-found");
                    jsonResponse.put("message", "Employee ID " + employeeId + " not found.");
                    _log.warn("--- [LOOKUP] NOT FOUND: Employee ID " + employeeId);
                }
            } catch (Exception e) {
                 _log.error("--- [LOOKUP] FATAL: Unexpected exception occurred during lookup. ---", e);
                 jsonResponse.put("status", "error");
                 jsonResponse.put("message", "Server Error: " + e.getClass().getSimpleName());
            }
        }
        
        try (PrintWriter writer = resourceResponse.getWriter()) {
            writer.print(jsonResponse.toString());
            writer.flush();
            _log.info("--- [LOOKUP] Finished processing and flushing response. ---");
        } catch (Exception e) {
             _log.error("--- [LOOKUP] FATAL: Failed to write final response. ---", e);
        }
    }
}