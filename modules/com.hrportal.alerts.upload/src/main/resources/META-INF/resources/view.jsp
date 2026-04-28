<%@ page import="com.liferay.portal.kernel.util.Validator" %>
<%@ taglib uri="http://java.sun.com/portlet_2_0" prefix="portlet" %>
<%@ taglib uri="http://liferay.com/tld/theme" prefix="liferay-theme" %>
<%@ taglib uri="http://liferay.com/tld/ui" prefix="liferay-ui" %>
<%@ taglib uri="http://liferay.com/tld/aui" prefix="aui" %>

<liferay-theme:defineObjects />
<portlet:defineObjects />

<portlet:actionURL name="/alerts/upload_event" var="uploadActionURL" />

<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Barlow:wght@500;600;700&display=swap" rel="stylesheet">

<style>
.upload-form { background:#F6F6F6; font-family:'Barlow',sans-serif; max-width:840px; margin:28px auto; padding:28px; border-radius:12px;}
.form-row{display:flex;gap:20px;flex-wrap:wrap;margin-bottom:18px}
.form-col{flex:1 1 300px;display:flex;flex-direction:column}
.form-col label{margin-bottom:8px;font-weight:600}
.form-col input[type="text"], .form-col textarea{padding:10px;border:1px solid #d1d5db;border-radius:8px;background:#fff}
.button-group{display:flex;justify-content:center;gap:14px;margin-top:12px}
.btn{padding:10px 22px;border-radius:8px;cursor:pointer}
.btn-upload{background:#FFBE3F;border:none;font-weight:700}
.btn-clear{background:transparent;border:1px solid #111}
.small-muted{font-size:13px;color:#6b7280;margin-top:6px}
</style>

<div class="upload-form">
  <h2 style="margin:0 0 18px 0; font-size:20px; font-weight:700;">Create Alerts & Updates Item</h2>

  <aui:form action="<%= uploadActionURL %>" method="post" name="newsForm" cssClass="news-form upload-form-inner" enctype="application/x-www-form-urlencoded">
      <input type="hidden" id="<portlet:namespace/>formDate" name="formDate" value="<%= System.currentTimeMillis() %>" />

      <div class="form-row">
        <div class="form-col">
          <label for="title">Title</label>
          <input type="text" id="title" name="<portlet:namespace/>title" required />
          <div class="small-muted">Enter Title (text)</div>
        </div>
      </div>

      <div class="form-row">
        <div class="form-col" style="flex-basis:100%">
          <label for="description">Description</label>
<textarea id="description" name="<portlet:namespace/>description" rows="8"></textarea>
          <div class="small-muted">Enter Description (rich text HTML is allowed)</div>
        </div>
      </div>

      <div class="button-group">
        <button type="submit" class="btn btn-upload">Create Item</button>
        <button type="reset" class="btn btn-clear" id="resetBtn">Clear</button>
      </div>

      <div style="margin-top:14px; text-align:center;">
        <liferay-ui:success key="upload-ok" message="Item created successfully." />
        <liferay-ui:error key="upload-failed" message="Upload failed. Check logs and try again." />
      </div>
  </aui:form>
  
  <div style="margin-top:14px; text-align:center;">
  <liferay-ui:success key="upload-ok" message="Item created successfully." />
  <liferay-ui:error key="upload-failed" message="Upload failed. Check logs and try again." />

  <%-- Show validation errors we set in the action command --%>
  <liferay-ui:error key="title-required" message="Please enter a Title." />
  <liferay-ui:error key="ddm-field-required" message="Required field missing in the DDM structure. Check server logs." />
</div>
  
</div>
