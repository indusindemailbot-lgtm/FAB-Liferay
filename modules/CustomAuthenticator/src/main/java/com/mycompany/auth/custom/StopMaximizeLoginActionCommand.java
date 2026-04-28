package com.mycompany.auth.custom;

import com.liferay.login.web.constants.LoginPortletKeys;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCActionCommand;
import javax.portlet.ActionRequest;
import javax.portlet.ActionResponse;
import javax.portlet.PortletException;
import javax.portlet.WindowState;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

@Component(
    immediate = true,
    property = {
        "javax.portlet.name=" + LoginPortletKeys.LOGIN,
        "mvc.command.name=/login/login"
        // Increased ranking     "service.ranking:Integer=0"
    },
    service = MVCActionCommand.class
)
public class StopMaximizeLoginActionCommand implements MVCActionCommand {

	@Override
	public boolean processAction(ActionRequest actionRequest, ActionResponse actionResponse) throws PortletException {
	    _log.info(">>> Custom Login Action Intercepted!");

	    try {
	        // 1. Force the state to NORMAL *before* the original logic runs.
	        // This ensures that when the original logic generates a redirect URL, 
	        // it defaults to NORMAL instead of MAXIMIZED.
	        actionResponse.setWindowState(WindowState.NORMAL);
	        _log.info(">>> WindowState set to NORMAL (Pre-emptive)");
	    } catch (Exception e) {
	        _log.error(">>> Could not set WindowState pre-emptively", e);
	    }

	    // 2. Run the original logic (which handles your Authenticator and redirects)
	    return _originalMVCActionCommand.processAction(actionRequest, actionResponse);
	}
    private static final Log _log = LogFactoryUtil.getLog(StopMaximizeLoginActionCommand.class);

    @Reference(target = "(component.name=com.liferay.login.web.internal.portlet.action.LoginMVCActionCommand)")
    private MVCActionCommand _originalMVCActionCommand;
}