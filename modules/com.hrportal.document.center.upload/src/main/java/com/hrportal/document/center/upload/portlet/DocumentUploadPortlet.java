package com.hrportal.document.center.upload.portlet;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCPortlet;
import javax.portlet.Portlet;
import org.osgi.service.component.annotations.Component;
@Component(
   immediate = true,
   property = {
       "com.liferay.portlet.display-category=category.sample",
       "javax.portlet.display-name=Document Center Upload",
       "javax.portlet.init-param.view-template=/view.jsp",
       "javax.portlet.name=com_hrportal_document_center_upload",
       "javax.portlet.security-role-ref=power-user,user"
   },
   service = Portlet.class
)
public class DocumentUploadPortlet extends MVCPortlet {
}