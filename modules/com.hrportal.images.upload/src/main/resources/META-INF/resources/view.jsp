<%@ page import="com.liferay.portal.kernel.util.Validator"%>
<%@ taglib uri="http://java.sun.com/portlet_2_0" prefix="portlet"%>
<%@ taglib uri="http://liferay.com/tld/theme" prefix="liferay-theme"%>
<%@ taglib uri="http://liferay.com/tld/ui" prefix="liferay-ui"%>
<%@ taglib uri="http://liferay.com/tld/aui" prefix="aui"%>
<liferay-theme:defineObjects />
<portlet:defineObjects />
<portlet:actionURL name="/carousel/upload_event" var="uploadActionURL" />
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link

    href="https://fonts.googleapis.com/css2?family=Barlow:wght@500;600;700;800&display=swap"

    rel="stylesheet">
<style>

/* ========== Design tokens + UI styles ========== */

:root {

    --grayscale-gray-1: #111827;

    --grayscale-gray-2: #4b5563;

    --grayscale-gray-4: #6b7280;

    --grayscale-gray-7: #9ca3af;

    --grayscale-gray-65: #e2e6ee;

    --primary-blue-100: #1c6df4;

    --primary-yellow-100: #ffc22b;

    --background-bg-1: #ffffff;

    --font-20: 20px;

    --font-16: 16px;

    --font-14: 14px;

    --font-w-800: 800;

    --font-w-700: 700;

    --font-w-600: 600;

    --font-w-500: 500;

    --letter-spacing-3: 0.03em;

}

.upload-form {

    background-color: #F6F6F6;

    font-family: 'Barlow', sans-serif;

    font-weight: 500;

    font-size: var(--font-16);

    letter-spacing: var(--letter-spacing-3);

    max-width: 1215px;

    margin: 28px auto;

    padding: 28px;

    border-radius: 12px;

    box-shadow: 0 6px 24px rgba(10, 10, 10, 0.04);

}

.upload-form .form-row {

    display: flex;

    gap: 20px;

    margin-bottom: 18px;

    flex-wrap: wrap;

}

.upload-form .form-col {

    flex: 1 1 300px;

    display: flex;

    flex-direction: column;

}

.upload-form .form-col label {

    margin-bottom: 8px;

    color: #333333;

    font-size: var(--font-16);

    font-weight: 600;

}

.upload-form .form-col input[type="text"], .upload-form .form-col input[type="date"],

    .upload-form .form-col input[type="file"], .upload-form .form-col textarea,

    .upload-form .form-col select {

    padding: 10px 14px;

    border: 1px solid #d1d5db;

    border-radius: 8px;

    font: inherit;

    background: #fff;

}

.upload-form .form-col input[type="file"] {

    padding: 10px 8px;

}

.upload-form .form-col input:focus, .upload-form .form-col textarea:focus,

    .upload-form .form-col select:focus {

    outline: none;

    border-color: var(--primary-blue-100);

    box-shadow: 0 0 0 4px rgba(28, 109, 244, 0.08);

}

.upload-form .small-muted {

    font-size: 13px;

    color: var(--grayscale-gray-4);

    margin-top: 6px;

}

.upload-form .button-group {

    display: flex;

    justify-content: center;

    gap: 14px;

    margin-top: 12px;

    flex-wrap: wrap;

}

.upload-form .btn {

    padding: 10px 22px;

    border-radius: 8px;

    font: inherit;

    cursor: pointer;

    border: 1px solid transparent;

    transition: transform .05s ease, box-shadow .12s ease, background-color

        .2s ease, color .2s ease;

}

.upload-form .btn-upload {

    background: linear-gradient(
  135deg,
  #B85A5E 0%,    /* lighter burgundy (no white) */
  #A94347 35%,   /* medium burgundy */
  #97272A 100%   /* your main deep burgundy */
);

    color: #fff;

    box-shadow: 0 6px 18px rgba(255, 190, 63, 0.16);

    border: none;

    font-weight: 700;

}

.upload-form .btn-upload:hover {

    transform: translateY(-1px);

}

.upload-form .btn-clear {

    background-color: transparent;

    color: #111;

    border: 1px solid #111;

}

.input-row {

    display: flex;

    align-items: center;

    gap: 12px;

}

.file-meta {

    font-size: 13px;

    color: var(--grayscale-gray-4);

    margin-left: 8px;

}

/* responsive */

@media ( max-width : 820px) {

    .upload-form {

        margin: 18px 12px;

        padding: 18px;

    }

    .upload-form .form-col {

        flex-basis: 100%;

    }

}

/* === Error Toast (Bottom Left) === */

.error-toast {

    position: fixed;

    bottom: 22px;

    left: 22px;

    max-width: 340px;

    background: #d93025;

    color: #fff;

    padding: 14px 18px;

    border-radius: 8px;

    font-size: 14px;

    font-weight: 600;

    box-shadow: 0 6px 18px rgba(0, 0, 0, 0.18);

    opacity: 0;

    pointer-events: none;

    transition: opacity .3s ease, transform .3s ease;

    transform: translateY(10px);

    z-index: 999999;

}

.error-toast.show {

    opacity: 1;

    pointer-events: auto;

    transform: translateY(0);

}
</style>
<div class="upload-form">
<h2 style="margin: 0 0 18px 0; font-size: 20px; font-weight: 700;">Create

        Carousel Event</h2>
<aui:form action="<%=uploadActionURL%>" method="post"

        name="carouselForm" cssClass="carousel-form upload-form-inner"

        enctype="multipart/form-data">
<%-- hidden authoritative timestamp as you had --%>
<input type="hidden" id="<portlet:namespace/>formDate" name="formDate"

            value="<%=System.currentTimeMillis()%>" />
<div class="form-row">
<div class="form-col">
<label for="eventName">Event name</label> <input type="text"

                    id="eventName" name="eventName" required />
<div class="small-muted">Give the event folder a unique name</div>
</div>
<div class="form-col">
<label for="visibleUntil">Visible in Home Screen Carousel Until</label> <input type="date"

                    id="visibleUntil" name="visibleUntil" />
<div class="small-muted">Set the expiry date for the event to

                    appear in the home screen carousel</div>
</div>
</div>
<div class="form-col">
<label for="visibleInMemoryLaneUntil">Visible In Event Gallery

                Until</label> <input type="date" id="visibleInMemoryLaneUntil"

                name="visibleInMemoryLaneUntil" />
<div class="small-muted">Set the expiry date for the event to

                appear in Memory Lane</div>
</div>
<div class="form-row">
<div class="form-col">
<label for="coverImage">Cover Image (single)</label>
<div class="input-row">
<input type="file" id="coverImage" name="coverImage"

                        accept="image/*" />
<div id="coverMeta" class="file-meta">No file chosen</div>
</div>
<div class="small-muted">This image will be marked as the

                    cover image of the event.</div>
</div>
<div class="form-col">
<label for="images">Event images</label>
<div class="input-row">
<input type="file" id="images" name="images" accept="image/*"

                        multiple />
<div id="imagesMeta" class="file-meta">No files chosen</div>
</div>
<div class="small-muted">

                    Select one or more images to add in the event gallery. <br/>
<strong>Note: Max total upload size is 20 MB.</strong>
</div>
</div>
</div>
<div class="form-row" style="align-items: center;">
<div style="display: flex; align-items: center; gap: 8px;">
<input type="checkbox" id="allowDownloads" name="allowDownloads"

                    value="on" /> <label for="allowDownloads"

                    style="margin: 0; font-weight: 600;">Allow downloads</label>
</div>
<div style="flex: 1"></div>
<div style="font-size: 13px; color: #6b7280;"></div>
</div>
<div class="button-group">
<button type="submit" class="btn btn-upload">Create Event</button>
<button type="reset" class="btn btn-clear" id="resetBtn">Clear</button>
</div>
<div style="margin-top: 14px; text-align: center;">
<liferay-ui:success key="upload-ok"

                message="Event created successfully." />
<liferay-ui:error key="upload-failed"

                message="Upload failed. Check logs and try again." />
</div>
</aui:form>
<div id="errorToast" class="error-toast"></div>
</div>
<script>

(function () {

  // =======================

  // Toast Popup Function

  // =======================

  function showError(msg) {

    const toast = document.getElementById("errorToast");

    toast.textContent = msg;

    toast.classList.add("show");

    setTimeout(() => {

      toast.classList.remove("show");

    }, 3500);

  }

  var cover = document.getElementById('coverImage');

  var images = document.getElementById('images');

  var coverMeta = document.getElementById('coverMeta');

  var imagesMeta = document.getElementById('imagesMeta');

  var resetBtn = document.getElementById('resetBtn');

  var form = document.querySelector('form.carousel-form');

  const MAX_TOTAL_SIZE = 20 * 1024 * 1024; // 20MB Total Limit

  const ALLOWED_TYPES = ['image/jpeg', 'image/png'];

  // =======================

  // Helper: Format Bytes to MB

  // =======================

  function formatToMB(bytes) {

    return (bytes / (1024 * 1024)).toFixed(2) + ' MB';

  }

  // =======================

  // Helper: Get Total Upload Size

  // =======================

  function getTotalUploadSize() {

    let total = 0;

    if (cover.files && cover.files.length > 0) {

      total += cover.files[0].size;

    }

    if (images.files && images.files.length > 0) {

      for (let i = 0; i < images.files.length; i++) {

        total += images.files[i].size;

      }

    }

    return total;

  }

  // =======================

  // File Validation

  // =======================

  function validateFileType(file, label) {

    if (!ALLOWED_TYPES.includes(file.type)) {

      showError(label + " must be a JPG or PNG image.");

      return false;

    }

    return true;

  }

  function validateTotalSize() {

    if (getTotalUploadSize() > MAX_TOTAL_SIZE) {

      showError("Total upload size exceeds the 20 MB limit.");

      return false;

    }

    return true;

  }

  // =======================

  // Meta Info Updates

  // =======================

  function setCoverMeta() {

    if (!cover.files || cover.files.length === 0) {

      coverMeta.textContent = 'No file chosen';

      return;

    }

    const f = cover.files[0];

    if (!validateFileType(f, "Cover image") || !validateTotalSize()) {

      cover.value = "";

      coverMeta.textContent = "No file chosen";

      return;

    }

    coverMeta.textContent = f.name + ' (' + formatToMB(f.size) + ')';

  }

  function setImagesMeta() {

    if (!images.files || images.files.length === 0) {

      imagesMeta.textContent = 'No files chosen';

      return;

    }

    let total = 0;

    for (var i = 0; i < images.files.length; i++) {

      const f = images.files[i];

      if (!validateFileType(f, "Image " + (i + 1))) {

        images.value = "";

        imagesMeta.textContent = "No files chosen";

        return;

      }

      total += f.size;

    }

    if (!validateTotalSize()) {

      images.value = "";

      imagesMeta.textContent = "No files chosen";

      return;

    }

    if (images.files.length === 1) {

      const f = images.files[0];

      imagesMeta.textContent = f.name + ' (' + formatToMB(f.size) + ')';

    } else {

      imagesMeta.textContent = images.files.length + ' files, approx ' + formatToMB(total);

    }

  }

  // =======================

  // Form Submit Validation

  // =======================

  form.addEventListener("submit", function (e) {

    // Validate file types for cover image

    if (cover.files.length > 0) {

      if (!validateFileType(cover.files[0], "Cover image")) {

        e.preventDefault();

        return;

      }

    }

    // Validate file types for event images

    for (let i = 0; i < images.files.length; i++) {

      if (!validateFileType(images.files[i], "Image " + (i + 1))) {

        e.preventDefault();

        return;

      }

    }

    // Final total size check right before submission

    if (!validateTotalSize()) {

      e.preventDefault();

      return;

    }

  });

  // =======================

  // Listeners

  // =======================

  if (cover) cover.addEventListener('change', setCoverMeta);

  if (images) images.addEventListener('change', setImagesMeta);

  if (resetBtn) resetBtn.addEventListener('click', function () {

    setTimeout(function () {

      coverMeta.textContent = 'No file chosen';

      imagesMeta.textContent = 'No files chosen';

      document.getElementById("errorToast").classList.remove("show");

    }, 10);

  });

  // Initialize states

  setCoverMeta();

  setImagesMeta();

})();
</script>
 