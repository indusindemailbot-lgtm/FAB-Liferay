package com.hrportal.event.publish.portlet;

import com.liferay.portal.kernel.portlet.bridges.mvc.MVCPortlet;
import org.osgi.service.component.annotations.Component;

import javax.portlet.Portlet;
import com.hrportal.event.publish.constants.*;
/**
 * Minimal MVCPortlet for event publish UI.
 */
@Component(
    immediate = true,
    property = {
        "com.liferay.portlet.display-category=category.hr",
        "com.liferay.portlet.instanceable=true",
        "javax.portlet.display-name=Event Publish",
        "javax.portlet.init-param.template-path=/",
        "javax.portlet.init-param.view-template=/view.jsp",
        "javax.portlet.name=" + EventPublishPortletKeys.EVENT_PUBLISH,
        "javax.portlet.security-role-ref=power-user,user"
    },
    service = Portlet.class
)
public class EventPublishPortlet extends MVCPortlet {
    // No extra code required; the action is handled by SubmitEventMVCActionCommand
}
