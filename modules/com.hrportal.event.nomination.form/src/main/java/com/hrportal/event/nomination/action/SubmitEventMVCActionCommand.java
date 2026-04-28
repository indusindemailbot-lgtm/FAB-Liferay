package com.hrportal.event.nomination.action;

import com.hrportal.event.nomination.constants.EventNominationPortletKeys;
import com.hrportal.event.nomination.servicee.DbLookupService;
import com.hrportal.event.nomination.servicee.DbLookupService.EmployeeRecord;

import com.hrportal.event.nomination.service.service.NominationLocalService;
import com.hrportal.event.nomination.service.model.Nomination;

import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCActionCommand;
import com.liferay.portal.kernel.servlet.SessionErrors;
import com.liferay.portal.kernel.servlet.SessionMessages;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.kernel.util.PortalUtil;

import java.net.URLDecoder;
import java.util.List;
import java.util.Optional;

import javax.portlet.ActionRequest;
import javax.portlet.ActionResponse;
import javax.servlet.http.HttpServletRequest;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

@Component(
    immediate = true,
    property = {
        "javax.portlet.name=" + EventNominationPortletKeys.EVENT_NOMINATION,
        "mvc.command.name=/event/submitNomination"
    },
    service = MVCActionCommand.class
)
public class SubmitEventMVCActionCommand implements MVCActionCommand {

    private static final Log _log = LogFactoryUtil.getLog(SubmitEventMVCActionCommand.class);

    @Reference
    private DbLookupService _db;

    @Reference
    private NominationLocalService _nominationLocalService;

    @Override
    public boolean processAction(ActionRequest request, ActionResponse response) {
        try {
            return processActionInternal(request, response);
        } catch (Throwable t) {
            // Top-level catch to prevent servlet crash and to log the real cause
            _log.error("Unhandled error in SubmitNominationMVCActionCommand.processAction", t);
            try {
                SessionErrors.add(request, "save-failed");
                request.setAttribute("error", "Internal error. Please check logs.");
            } catch (Throwable t2) {
                _log.error("Failed to set session error after top-level exception", t2);
            }
            // Return true to indicate the request was handled (we set errors/messages)
            return true;
        }
    }

    private boolean processActionInternal(ActionRequest request, ActionResponse response) {
        ThemeDisplay td = (ThemeDisplay) request.getAttribute(WebKeys.THEME_DISPLAY);
        long userId = (td != null) ? td.getUserId() : 0L;
        String nominatorScreenName = (td != null && td.getUser() != null) ? td.getUser().getScreenName() : "";

        // Try direct ParamUtil reads (non-namespaced)
        String nominationType = ParamUtil.getString(request, "nominationType");
        String employeeId = ParamUtil.getString(request, "employeeId");
        String employeeIdSelect = ParamUtil.getString(request, "employeeIdSelect");
        String employeeIdHidden = ParamUtil.getString(request, "employeeIdHidden");
        String eventName = ParamUtil.getString(request, "eventName");
        
        String nomineeName = ParamUtil.getString(request, "employeeName");
        String nomineeDesig = ParamUtil.getString(request, "designation");

        // Try namespaced parameter names as fallback
        try {
            String portletNS = PortalUtil.getPortletNamespace(EventNominationPortletKeys.EVENT_NOMINATION);

            if (Validator.isNull(nominationType)) {
                nominationType = ParamUtil.getString(request, portletNS + "nominationType");
            }
            if (Validator.isNull(employeeId)) {
                employeeId = ParamUtil.getString(request, portletNS + "employeeId");
            }
            if (Validator.isNull(employeeIdSelect)) {
                employeeIdSelect = ParamUtil.getString(request, portletNS + "employeeIdSelect");
            }
            if (Validator.isNull(employeeIdHidden)) {
                employeeIdHidden = ParamUtil.getString(request, portletNS + "employeeIdHidden");
            }
            if (Validator.isNull(eventName)) {
                eventName = ParamUtil.getString(request, portletNS + "eventName");
            }
            
        } catch (Throwable t) {
            _log.debug("Could not read portlet namespace or namespaced params", t);
        }

        // Robust fallback: inspect original HttpServletRequest if params still missing
        try {
            HttpServletRequest httpReq = PortalUtil.getOriginalServletRequest(PortalUtil.getHttpServletRequest(request));
            if (httpReq != null) {
                if (Validator.isNull(nominationType)) {
                    String qType = httpReq.getParameter("nominationType");
                    if (Validator.isNotNull(qType)) nominationType = URLDecoder.decode(qType, "UTF-8");
                }
                if (Validator.isNull(employeeId)) {
                    String qEmp = httpReq.getParameter("employeeId");
                    if (Validator.isNotNull(qEmp)) employeeId = URLDecoder.decode(qEmp, "UTF-8");
                }
                if (Validator.isNull(employeeIdSelect)) {
                    String qSel = httpReq.getParameter("employeeIdSelect");
                    if (Validator.isNotNull(qSel)) employeeIdSelect = URLDecoder.decode(qSel, "UTF-8");
                }
                if (Validator.isNull(employeeIdHidden)) {
                    String qHidden = httpReq.getParameter("employeeIdHidden");
                    if (Validator.isNotNull(qHidden)) employeeIdHidden = URLDecoder.decode(qHidden, "UTF-8");
                }
                if (Validator.isNull(eventName)) {
                    String qEvent = httpReq.getParameter("eventName");
                    if (Validator.isNotNull(qEvent)) eventName = URLDecoder.decode(qEvent, "UTF-8");
                }
                
            }
        } catch (Exception e) {
            _log.debug("Fallback httpReq parameter read failed", e);
        }

        // Determine effective employee id: priority hidden > select > text input
        String effectiveEmployeeId = "";
        if (Validator.isNotNull(employeeIdHidden)) effectiveEmployeeId = employeeIdHidden.trim();
        else if (Validator.isNotNull(employeeIdSelect)) effectiveEmployeeId = employeeIdSelect.trim();
        else if (Validator.isNotNull(employeeId)) effectiveEmployeeId = employeeId.trim();

        _log.info("SubmitNomination: nominationType=" + nominationType
                + ", employeeId(input)=" + employeeId
                + ", employeeIdSelect=" + employeeIdSelect
                + ", employeeIdHidden=" + employeeIdHidden
                + ", effectiveEmployeeId=" + effectiveEmployeeId
                + ", eventName=" + eventName
               
                + ", nominatorUserId=" + userId
        );

        // Required fields check
        if (Validator.isNull(nominationType) || Validator.isNull(effectiveEmployeeId) || Validator.isNull(eventName)) {
            SessionErrors.add(request, "validation-error");
            request.setAttribute("error", "Please fill required fields.");
            _log.warn("Validation failed in submit: nominationType=" + nominationType + ", effectiveEmployeeId=" + effectiveEmployeeId + ", eventName=" + eventName + ", messagePresent=" );
            return true;
        }

        // If manager nomination, verify authorization
        if ("MANAGER".equalsIgnoreCase(nominationType)) {
            boolean authorized = false;
            try {
                Optional<List<EmployeeRecord>> listOpt = _db.findEmployeesByManager(nominatorScreenName);
                if (listOpt.isPresent()) {
                    for (EmployeeRecord er : listOpt.get()) {
                        if (effectiveEmployeeId.equals(er.id)) { authorized = true; break; }
                    }
                }
            } catch (Exception e) {
                _log.error("Error verifying manager's direct reports", e);
            }
            if (!authorized) {
                SessionErrors.add(request, "auth-error");
                request.setAttribute("error", "You are not authorized to nominate this employee.");
                _log.warn("Manager authorization failed for nominator=" + nominatorScreenName + " candidate=" + effectiveEmployeeId);
                return true;
            }
        }

        // Enrich nominee details from DB where possible
        String nomineeResolvedName = nomineeName;
        String nomineeResolvedDesig = nomineeDesig;
        try {
            if (Validator.isNull(nomineeResolvedName) || Validator.isNull(nomineeResolvedDesig)) {
                Optional<EmployeeRecord> eOpt = _db.findEmployeeById(effectiveEmployeeId);
                if (eOpt.isPresent()) {
                    if (Validator.isNull(nomineeResolvedName)) nomineeResolvedName = eOpt.get().name;
                    if (Validator.isNull(nomineeResolvedDesig)) nomineeResolvedDesig = eOpt.get().designation;
                }
            }
        } catch (Exception ex) {
            _log.warn("Failed to enrich nominee details from DB for id=" + effectiveEmployeeId, ex);
        }

        // Persist via service (wrap in try/catch to capture issues)
        try {
            String message = null;
			Nomination saved = _nominationLocalService.addNomination(
                    eventName.trim(),
                    effectiveEmployeeId,
                    Validator.isNotNull(nomineeResolvedName) ? nomineeResolvedName : "",
                    Validator.isNotNull(nomineeResolvedDesig) ? nomineeResolvedDesig : "",
                    userId,
                    nominatorScreenName,
                    nominationType,
                    message,
                    "" // photoUuid optional
            );
            if (saved != null) {
                SessionMessages.add(request, "submission-success");
                _log.info("Nomination saved id=" + saved.getNominationId());
            } else {
                SessionErrors.add(request, "save-failed");
                request.setAttribute("error", "Failed to save nomination.");
                _log.error("NominationLocalService.addNomination returned null for employee=" + effectiveEmployeeId);
            }
        } catch (Throwable svcEx) {
            // Log full stacktrace
            _log.error("Service error while saving nomination for employee=" + effectiveEmployeeId, svcEx);
            SessionErrors.add(request, "save-failed");
            request.setAttribute("error", "Internal error while saving nomination. See logs.");
            return true;
        }

        return true;
    }
}
