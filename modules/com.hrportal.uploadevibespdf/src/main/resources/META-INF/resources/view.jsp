<%@ taglib uri="http://java.sun.com/portlet_2_0" prefix="portlet"%>
<%@ taglib uri="http://liferay.com/tld/theme" prefix="liferay-theme"%>
<%@ taglib uri="http://liferay.com/tld/ui" prefix="liferay-ui"%>

<liferay-theme:defineObjects />
<portlet:defineObjects />

<!-- Load your theme’s main.css (replace main.css in your theme/module css folder) -->
<link rel="stylesheet" href="<%=themeDisplay.getPathThemeCss()%>/css/main.css" />

<portlet:actionURL name="/evibes/upload" var="actionURL" />

<div class="com.hrportal.uploadevibes">
  <form class="upload-form" action="${actionURL}" method="post" enctype="multipart/form-data">
    <!-- Row 1 : Title & Description side by side -->
    <div class="form-row">
      <div class="form-col">
        <label for="<portlet:namespace/>title">Title</label>
        <input type="text" id="<portlet:namespace/>title" name="title" required />
      </div>
      <div class="form-col">
        <label for="<portlet:namespace/>description">Description</label>
        <input type="text" id="<portlet:namespace/>description" name="description" required />
      </div>
    </div>

    <!-- Row 2 : PDF upload -->
    <div class="form-row">
      <div class="form-col">
        <label for="<portlet:namespace/>file">Upload PDF</label>
        <input type="file" id="<portlet:namespace/>file" name="file" accept="application/pdf" required />
      </div>
    </div>

    <!-- Row 3 : Cover image upload -->
    <div class="form-row">
      <div class="form-col">
        <label for="<portlet:namespace/>coverImage">Cover Image</label>
        <input type="file" id="<portlet:namespace/>coverImage" name="coverImage" accept="image/*" required />
      </div>
    </div>

    <!-- Row 4 : Buttons centered -->
    <div class="button-group">
      <button type="submit" class="btn btn-upload">Upload</button>
      <button type="reset" class="btn btn-clear">Clear</button>
    </div>
  </form>

  <!-- Flash messages from the portlet (upload-ok / upload-failed) -->
  <liferay-ui:success key="upload-ok" message="Your file was uploaded successfully." />
  <liferay-ui:error key="upload-failed" message="Something went wrong while uploading – please try again." />

  <!-- Fallback legacy error handling (if you still set request attr) -->
  <%
  Object errorMsg = request.getAttribute("errorMessage");
  if (errorMsg != null) {
  %>
  <div class="error-message"><%=errorMsg%></div>
  <%
  }
  %>
</div>
