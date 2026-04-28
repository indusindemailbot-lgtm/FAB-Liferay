<%@ include file="/init.jsp" %>
<%@ taglib uri="http://liferay.com/tld/aui" prefix="aui" %>
<portlet:actionURL name="/upload_profiles" var="uploadURL" />
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Barlow:wght@500;600;700;800&display=swap" rel="stylesheet">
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

.upload-form .form-col input[type="text"], 

.upload-form .form-col input[type="date"],

.upload-form .form-col input[type="file"], 

.upload-form .form-col textarea,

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

.upload-form .form-col input:focus, 

.upload-form .form-col textarea:focus,

.upload-form .form-col select:focus {

    outline: none;

    border-color: var(--primary-blue-100);

    box-shadow: 0 0 0 4px rgba(28, 109, 244, 0.08);

}

.upload-form .small-muted {

    font-size: 13px;

    color: var(--grayscale-gray-4);

    margin-top: 6px;

    line-height: 1.4;

}

.upload-form .button-group {

    display: flex;

    justify-content: center;

    gap: 14px;

    margin-top: 24px;

    flex-wrap: wrap;

}

.upload-form .btn {

    padding: 10px 22px;

    border-radius: 8px;

    font: inherit;

    cursor: pointer;

    border: 1px solid transparent;

    transition: transform .05s ease, box-shadow .12s ease, background-color .2s ease, color .2s ease;

}

.upload-form .btn-upload {

    background: linear-gradient(135deg, #B85A5E 0%, #A94347 35%, #97272A 100%);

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

@media (max-width: 820px) {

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

.alert-custom {

    padding: 12px 16px;

    background-color: #ecfdf5;

    color: #065f46;

    border: 1px solid #a7f3d0;

    border-radius: 8px;

    margin-bottom: 18px;

    font-size: 14px;

}
</style>
<div class="upload-form">
<h2 style="margin: 0 0 8px 0; font-size: 20px; font-weight: 700;">Batch Profile Picture Uploader</h2>
<p class="small-muted" style="margin: 0 0 24px 0;">

        Upload user images. The filename (e.g. <strong>50043085.jpg</strong>) must match the SAP ID.
</p>
<%

        Integer successCount = (Integer) request.getAttribute("successCount");

        Integer skipCount = (Integer) request.getAttribute("skipCount");

    %>
<% if (successCount != null) { %>
<div class="alert-custom">
<strong>Success:</strong> Updated <%= successCount %> profile(s).
<% if (skipCount != null && skipCount > 0) { %>

                (Skipped <%= skipCount %> file(s) due to size limits or missing users).
<% } %>
</div>
<% } %>
<aui:form action="<%= uploadURL %>" enctype="multipart/form-data" method="post" name="profileForm" cssClass="profile-form upload-form-inner">
<div class="form-row">
<div class="form-col">
<label for="profileImages">Select Profile Pictures</label>
<div class="input-row">
<input type="file" id="profileImages" name="<portlet:namespace/>profileImages" multiple accept="image/*" />
<div id="imagesMeta" class="file-meta">No files chosen</div>
</div>
<div class="small-muted">

                    Select one or more images to map to users.<br/>
<strong>Note: Max size per image is 1 MB.</strong>
</div>
</div>
</div>
<div class="button-group">
<button type="submit" class="btn btn-upload">Upload Images</button>
<button type="reset" class="btn btn-clear" id="resetBtn">Clear</button>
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

    var images = document.getElementById('profileImages');

    var imagesMeta = document.getElementById('imagesMeta');

    var resetBtn = document.getElementById('resetBtn');

    var form = document.querySelector('form.profile-form');

    const MAX_FILE_SIZE = 1048576; // 1 MB limit matching the Java backend

    // =======================

    // Helper: Format Bytes to KB/MB

    // =======================

    function formatSize(bytes) {

        if (bytes < 1024 * 1024) {

            return (bytes / 1024).toFixed(1) + ' KB';

        }

        return (bytes / (1024 * 1024)).toFixed(2) + ' MB';

    }

    // =======================

    // File Validation

    // =======================

    function validateIndividualSizes() {

        if (!images.files || images.files.length === 0) return true;

        for (let i = 0; i < images.files.length; i++) {

            if (images.files[i].size > MAX_FILE_SIZE) {

                showError("File '" + images.files[i].name + "' exceeds the 1MB limit.");

                return false;

            }

        }

        return true;

    }

    // =======================

    // Meta Info Updates

    // =======================

    function setImagesMeta() {

        if (!images.files || images.files.length === 0) {

            imagesMeta.textContent = 'No files chosen';

            return;

        }

        if (!validateIndividualSizes()) {

            images.value = ""; // Clear invalid selection

            imagesMeta.textContent = "No files chosen";

            return;

        }

        let totalSize = 0;

        for (var i = 0; i < images.files.length; i++) {

            totalSize += images.files[i].size;

        }

        if (images.files.length === 1) {

            const f = images.files[0];

            imagesMeta.textContent = f.name + ' (' + formatSize(f.size) + ')';

        } else {

            imagesMeta.textContent = images.files.length + ' files selected (Total: ' + formatSize(totalSize) + ')';

        }

    }

    // =======================

    // Form Submit Validation

    // =======================

    form.addEventListener("submit", function (e) {

        if (!images.files || images.files.length === 0) {

            e.preventDefault();

            showError("Please select at least one profile picture.");

            return;

        }

        if (!validateIndividualSizes()) {

            e.preventDefault();

            return;

        }

    });

    // =======================

    // Listeners

    // =======================

    if (images) images.addEventListener('change', setImagesMeta);

    if (resetBtn) resetBtn.addEventListener('click', function () {

        setTimeout(function () {

            imagesMeta.textContent = 'No files chosen';

            document.getElementById("errorToast").classList.remove("show");

        }, 10);

    });

    // Initialize states

    setImagesMeta();

})();
</script>
 