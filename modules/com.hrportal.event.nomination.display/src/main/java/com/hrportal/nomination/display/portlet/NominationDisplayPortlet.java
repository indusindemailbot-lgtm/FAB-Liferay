package com.hrportal.nomination.display.portlet;

import com.hrportal.event.nomination.service.model.Nomination;
import com.hrportal.event.nomination.service.service.NominationLocalService;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCPortlet;

import java.io.IOException;
import java.util.List;

import javax.portlet.Portlet;
import javax.portlet.PortletException;
import javax.portlet.RenderRequest;
import javax.portlet.RenderResponse;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * Simple MVCPortlet to display nominations.
 */
@Component(
    immediate = true,
    property = {
        "com.liferay.portlet.display-category=category.sample",
        "com.liferay.portlet.instanceable=true",
        "javax.portlet.display-name=Nomination Display",
        "javax.portlet.init-param.template-path=/",
        "javax.portlet.init-param.view-template=/view.jsp",
        "javax.portlet.name=com_hrportal_nomination_display",
        "javax.portlet.security-role-ref=power-user,user"
    },
    service = Portlet.class
)
public class NominationDisplayPortlet extends MVCPortlet {

    private static final Log _log = LogFactoryUtil.getLog(NominationDisplayPortlet.class);

    @Reference
    private NominationLocalService nominationLocalService;

    @Override
    public void doView(RenderRequest renderRequest, RenderResponse renderResponse)
            throws IOException, PortletException {

        try {
            List<Nomination> nominations = nominationLocalService.getNominations(-1, -1);

            renderRequest.setAttribute("nominations", nominations);
            renderRequest.setAttribute("nominationsCount", nominations != null ? nominations.size() : 0);
        } catch (Exception e) {
            _log.error("Error fetching nominations", e);
            renderRequest.setAttribute("nominations", java.util.Collections.emptyList());
            renderRequest.setAttribute("nominationsCount", 0);
        }

        super.doView(renderRequest, renderResponse);
    }
}