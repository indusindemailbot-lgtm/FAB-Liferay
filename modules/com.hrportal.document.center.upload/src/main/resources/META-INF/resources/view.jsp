<%@ taglib uri="http://java.sun.com/portlet_2_0" prefix="portlet"%>
<%@ taglib uri="http://liferay.com/tld/theme" prefix="liferay-theme"%>
<%@ taglib uri="http://liferay.com/tld/aui" prefix="aui"%>
<liferay-theme:defineObjects />
<portlet:defineObjects />
<portlet:actionURL name="/document/upload" var="uploadURL" />
<style>
.form-box {
   max-width: 600px;
   margin: 40px auto;
   padding: 24px;
   background: #F6F6F6;
   border-radius: 12px;
}
</style>
<div class="form-box">
<h2>Upload Document</h2>
<aui:form action="<%= uploadURL %>" method="post" enctype="multipart/form-data">
<aui:input name="title" label="Title" required="true" />
<aui:input name="file" label="Upload File" type="file" required="true" />
<aui:input name="downloadable" label="Allow Downloads" type="checkbox" />
<aui:button type="submit" value="Upload Document" />
</aui:form>
</div>