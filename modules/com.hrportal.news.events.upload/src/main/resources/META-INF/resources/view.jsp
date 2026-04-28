<%@ page import="com.liferay.portal.kernel.util.Validator" %>
<%@ taglib uri="http://java.sun.com/portlet_2_0" prefix="portlet" %>
<%@ taglib uri="http://liferay.com/tld/theme" prefix="liferay-theme" %>
<%@ taglib uri="http://liferay.com/tld/ui" prefix="liferay-ui" %>
<%@ taglib uri="http://liferay.com/tld/aui" prefix="aui" %>

<liferay-theme:defineObjects />
<portlet:defineObjects />

<portlet:actionURL name="/news/upload_event" var="uploadActionURL" />

<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Barlow:wght@500;600;700&display=swap" rel="stylesheet">

<style>
.upload-form { background:#F6F6F6; font-family:'Barlow',sans-serif; max-width:840px; margin:28px auto; padding:28px; border-radius:12px;}
.form-row{display:flex;gap:20px;flex-wrap:wrap;margin-bottom:18px}
.form-col{flex:1 1 300px;display:flex;flex-direction:column}
.form-col label{margin-bottom:8px;font-weight:600}
.form-col input[type="text"], .form-col textarea, .form-col input[type="file"]{padding:10px;border:1px solid #d1d5db;border-radius:8px;background:#fff}
.button-group{display:flex;justify-content:center;gap:14px;margin-top:12px}
.btn{padding:10px 22px;border-radius:8px;cursor:pointer}
.btn-upload{background:#FFBE3F;border:none;font-weight:700}
.btn-clear{background:transparent;border:1px solid #111}
.small-muted{font-size:13px;color:#6b7280;margin-top:6px}
.input-row{display:flex;align-items:center;gap:12px}
.file-meta{font-size:13px;color:#6b7280;margin-left:8px}
.error-list { color: #d93025; margin-top: 8px; font-weight:600; }
</style>

<div class="upload-form">
  <h2 style="margin:0 0 18px 0; font-size:20px; font-weight:700;">Create News & Event</h2>

  <aui:form action="<%= uploadActionURL %>" method="post" name="newsForm" cssClass="news-form upload-form-inner" enctype="multipart/form-data">
      <input type="hidden" id="<portlet:namespace/>formDate" name="<portlet:namespace/>formDate" value="<%= System.currentTimeMillis() %>" />

      <%-- Show server-side validation errors (SessionErrors added by action command) --%>
      <div>
        <liferay-ui:error key="title-required" message="Please enter a title." />
        <liferay-ui:error key="ddm-field-required" message="Required DDM field missing — check server logs." />
        <liferay-ui:error key="upload-failed" message="Upload failed. Check logs and try again." />
      </div>

      <div class="form-row">
        <div class="form-col">
          <label for="<portlet:namespace/>newsTitle">Title</label>
          <aui:input name="newsTitle"
                     id="<portlet:namespace/>newsTitle"
                     label=""
                     required="true" />
          <div class="small-muted"></div>
        </div>

        <div class="form-col">
          <label for="<portlet:namespace/>newsImage">Image</label>
          <div class="input-row">
            <input type="file" id="<portlet:namespace/>newsImage" name="<portlet:namespace/>newsImage" accept="image/*" />
            <div id="newsImageMeta" class="file-meta">No file chosen</div>
          </div>
          <div class="small-muted">Upload an image for the news item (JPG/PNG)</div>
        </div>
      </div>

      <div class="form-row">
        <div class="form-col" style="flex-basis:100%">
          <label for="<portlet:namespace/>newsText">Description</label>
          <aui:input name="newsText"
                     id="<portlet:namespace/>newsText"
                     type="textarea"
                     rows="6"
                     label="" />
          <div class="small-muted">Enter the news body</div>
        </div>
      </div>

      <div class="button-group">
        <button type="submit" class="btn btn-upload">Create Item</button>
        <button type="reset" class="btn btn-clear" id="resetBtn">Clear</button>
      </div>

      <div style="margin-top:14px; text-align:center;">
        <liferay-ui:success key="upload-ok" message="Item created successfully." />
      </div>
  </aui:form>
</div>

<script>
(function () {
  var newsImage = document.getElementById('<portlet:namespace/>newsImage');
  var newsImageMeta = document.getElementById('newsImageMeta');
  var resetBtn = document.getElementById('resetBtn');
  var form = document.querySelector('form.news-form');

  const MAX_SIZE = 4 * 1024 * 1024; // 4MB
  const ALLOWED_TYPES = ['image/jpeg', 'image/png', 'image/webp'];

  function showError(msg) {
    // small inline error fallback — you can replace with a toast if you prefer
    alert(msg);
  }

  function validateFile(file) {
    if (!ALLOWED_TYPES.includes(file.type)) {
      showError("Image must be JPG, PNG or WEBP.");
      return false;
    }
    if (file.size > MAX_SIZE) {
      showError("Image exceeds 4 MB limit.");
      return false;
    }
    return true;
  }

  function setImageMeta() {
    if (!newsImage || !newsImage.files || newsImage.files.length === 0) {
      newsImageMeta.textContent = 'No file chosen';
      return;
    }
    var f = newsImage.files[0];
    if (!validateFile(f)) {
      newsImage.value = "";
      newsImageMeta.textContent = 'No file chosen';
      return;
    }
    newsImageMeta.textContent = f.name + ' (' + Math.round(f.size/1024) + ' KB)';
  }

  if (newsImage) newsImage.addEventListener('change', setImageMeta);
  if (resetBtn) resetBtn.addEventListener('click', function () {
    setTimeout(function () {
      newsImageMeta.textContent = 'No file chosen';
    }, 10);
  });

  if (form) {
    form.addEventListener('submit', function (e) {
      // ensure title is present (server also enforces)
      var titleElem = document.getElementById('<portlet:namespace/>newsTitle');
      if (titleElem && titleElem.value.trim() === '') {
        showError('Please enter a title');
        e.preventDefault();
        return;
      }
      if (newsImage && newsImage.files && newsImage.files.length > 0) {
        if (!validateFile(newsImage.files[0])) {
          e.preventDefault();
          return;
        }
      }
    });
  }

})();
</script>
