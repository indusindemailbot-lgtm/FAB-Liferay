<%@ page import="com.liferay.portal.kernel.util.Validator" %>
<%@ taglib uri="http://java.sun.com/portlet_2_0" prefix="portlet"%>
<%@ taglib uri="http://liferay.com/tld/theme" prefix="liferay-theme"%>
<%@ taglib uri="http://liferay.com/tld/ui" prefix="liferay-ui"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<liferay-theme:defineObjects />
<portlet:defineObjects />

<link rel="stylesheet" href="<%= request.getContextPath() %>/css/main.css" />

<portlet:resourceURL var="lookupURL" id="employeeLookup" />
<portlet:resourceURL var="pingURL" id="ping" />

<portlet:actionURL name="/appreciation/submit" var="submitURL" />


<style>
/* ================================
   Design Tokens
   ================================ */
:root {
  /* grayscale */
  --grayscale-gray-1: #111827;
  --grayscale-gray-2: #4b5563;
  --grayscale-gray-4: #6b7280;
  --grayscale-gray-7: #9ca3af;
  --grayscale-gray-65: #e2e6ee;

  /* brand */
  --primary-blue-100: #1c6df4;
  --primary-yellow-100: #ffc22b;

  /* backgrounds */
  --background-bg-1: #ffffff;

  /* typography */
  --font-20: 20px;
  --font-16: 16px;
  --font-14: 14px;

  /* weights & rhythm */
  --font-w-800: 800;
  --font-w-700: 700;
  --font-w-600: 600;
  --font-w-500: 500;

  --letter-spacing-3: 0.03em;
}

/* Load Barlow */
@import url('https://fonts.googleapis.com/css2?family=Barlow:wght@500;600;700;800&display=swap');

/* ================================
   Appreciation Form
   ================================ */
.upload-form {
  background-color: #F6F6F6;
  font-family: 'Barlow', sans-serif;
  font-weight: 500;
  font-size: var(--font-16);
  letter-spacing: var(--letter-spacing-3);
  max-width: 1215px;
  margin: 40px auto;
  padding: 32px;
  border-radius: 12px;
}

.upload-form .form-row {
  display: flex;
  gap: 24px;
  margin-bottom: 24px;
  flex-wrap: wrap;
}

.upload-form .form-col {
  flex: 1 1 280px;
  display: flex;
  flex-direction: column;
}

.upload-form .form-col label {
  margin-bottom: 8px;
  color: #333333;
  font-size: var(--font-16);
}

.upload-form .form-col input[type="text"],
.upload-form .form-col input[type="file"],
.upload-form .form-col textarea {
  padding: 12px 16px;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font: inherit;
  transition: border-color .15s ease, box-shadow .15s ease, background-color .15s ease;
  background: #fff;
}

.upload-form .form-col textarea {
  resize: vertical;
  min-height: 120px;
}

.upload-form .form-col input:focus,
.upload-form .form-col textarea:focus {
  outline: none;
  border-color: var(--primary-blue-100);
  box-shadow: 0 0 0 3px rgba(28, 109, 244, 0.12);
}

.upload-form .button-group {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 8px;
  flex-wrap: wrap;
}

.upload-form .btn {
  padding: 12px 28px;
  border-radius: 8px;
  font: inherit;
  cursor: pointer;
  border: 1px solid transparent;
  transition: transform .05s ease, box-shadow .15s ease, background-color .2s ease, color .2s ease;
}

.upload-form .btn:active {
  transform: translateY(1px);
}

.upload-form .btn-upload {
  background: linear-gradient(
  135deg,
  #B85A5E 0%,    /* lighter burgundy (no white) */
  #A94347 35%,   /* medium burgundy */
  #97272A 100%   /* your main deep burgundy */
);
  color: #fff;
  box-shadow: 0 4px 12px rgba(255, 190, 63, 0.25);
}

.upload-form .btn-upload:hover {
  background-color: #ffc95f;
}

.upload-form .btn-clear {
  background-color: transparent;
  color: #000000;
  border: 1px solid #000000;
}

.upload-form .btn-clear:hover {
  background-color: #000000;
  color: #ffffff;
}

.error-message {
  margin-top: 16px;
  color: #e03e2d;
  text-align: center;
}

.success-message {
  margin-top: 16px;
  color: #0A7E07;
  text-align: center;
}

/* Responsive tweaks */
@media (max-width: 900px) {
  .upload-form { margin: 24px 16px; padding: 24px; }
  .upload-form .form-col { flex-basis: 100%; }
}


</style>
<%-- Expose echo attributes if set by action --%>
<c:set var="echoEmployeeId" value="${requestScope['echo_employeeId']}" />
<c:set var="echoEmployeeName" value="${requestScope['echo_employeeName']}" />
<c:set var="echoFromName" value="${requestScope['echo_fromName']}" />
<c:set var="echoMessage" value="${requestScope['echo_message']}" />
<c:set var="echoDesignation" value="${requestScope['echo_designation']}" />

<%
	String echoEmployeeId = (String) request.getAttribute("echo_employeeId");
	String echoEmployeeName = (String) request.getAttribute("echo_employeeName");
	String echoFromName = (String) request.getAttribute("echo_fromName");
	String echoMessage = (String) request.getAttribute("echo_message");
	String echoDesignation = (String) request.getAttribute("echo_designation");
%>

<form class="upload-form" action="${submitURL}" method="post" enctype="multipart/form-data" novalidate>
	<input type="hidden" name="formDate" value="<%= System.currentTimeMillis() %>" />

	<div class="form-row">
		<div class="form-col">
			<label for="<portlet:namespace/>employeeId">Employee ID</label>
			<input
				type="text"
				id="<portlet:namespace/>employeeId"
				name="<portlet:namespace/>employeeId"
				required
				value="${echoEmployeeId}" />
			<div id="<portlet:namespace/>employeeIdStatus" style="font-size:12px;color:#6b7280;margin-top:6px;"></div>
		</div>

		<div class="form-col">
			<label for="<portlet:namespace/>employeeName">Employee Name</label>
			<input
				type="text"
				id="<portlet:namespace/>employeeName"
				name="<portlet:namespace/>employeeName"
				required
				
				value="${echoEmployeeName}" />
		</div>
	</div>
	
	<div class="form-row">
		<div class="form-col">
			<label for="<portlet:namespace/>designation">Designation</label>
			<input
				type="text"
				id="<portlet:namespace/>designation"
				name="<portlet:namespace/>designation"
				required
				readonly="readonly"
				placeholder="Auto-filled from Employee ID"
				value="${echoDesignation}" />
		</div>
	</div>

	<div class="form-row">
		<div class="form-col">
			<label for="<portlet:namespace/>fromName">Appreciation From</label>
			<input
				type="text"
				id="<portlet:namespace/>fromName"
				name="<portlet:namespace/>fromName"
				required
				placeholder="e.g. Customer / Manager name"
				value="${echoFromName}" />
		</div>
	</div>

	<div class="form-row">
		<div class="form-col">
			<label for="<portlet:namespace/>message">Message</label>
			<textarea
				id="<portlet:namespace/>message"
				name="<portlet:namespace/>message"
				rows="4"
				required
				placeholder="Write the appreciation message here">${echoMessage}</textarea>
		</div>
	</div>
	
	<!-- Attachments: TWO optional files (attachment1, attachment2) -->
	<div class="form-row">
		<div class="form-col">
			<label for="<portlet:namespace/>attachment1">Attachment- (reference document)</label>
			<input
				type="file"
				id="<portlet:namespace/>attachment1"
				name="<portlet:namespace/>attachment1"
				accept=".pdf,.doc,.docx,.jpg,.jpeg,.png" />
			<div id="<portlet:namespace/>attachment1Name" style="font-size:12px;color:#6b7280;margin-top:6px;"></div>
		</div>

	</div>

	<div class="button-group">
		<button type="submit" class="btn btn-upload">Submit Appreciations</button>
		<button type="reset" class="btn btn-clear">Clear</button>
	</div>
</form>

<liferay-ui:success
	key="appreciationSubmitted"
	message="Appreciation submitted successfully." />

<liferay-ui:error
	key="appreciationError"
	message='${appreciationErrorMessage != null ? appreciationErrorMessage : "Something went wrong. Please check logs for details."}' />

<liferay-ui:message
	key="appreciationEcho"
	arguments='<%= new String[] { echoEmployeeId == null ? "" : echoEmployeeId, echoEmployeeName == null ? "" : echoEmployeeName } %>'
	translateArguments="<%= false %>" />

<script type="text/javascript">
(function () {
	var ns = '<portlet:namespace/>';
	var lookupUrl = '<%= lookupURL %>';
	var pingUrl = '<%= pingURL %>';

	var inputId = ns + 'employeeId';
	var nameId = ns + 'employeeName';
	var designationId = ns + 'designation';
	var statusId = ns + 'employeeIdStatus';
	var pingStatusId = ns + 'pingStatus';

	var attachment1InputId = ns + 'attachment1';
	var attachment2InputId = ns + 'attachment2';
	var attachment1NameId = ns + 'attachment1Name';
	var attachment2NameId = ns + 'attachment2Name';

	// helper to show selected filename
	function showSelectedFile(inputId, displayId) {
		var inp = document.getElementById(inputId);
		var disp = document.getElementById(displayId);
		if (!inp || !disp) return;
		inp.addEventListener('change', function () {
			var f = inp.files && inp.files.length ? inp.files[0] : null;
			disp.textContent = f ? ('Selected: ' + f.name + (f.size ? (' (' + Math.round(f.size/1024) + ' KB)') : '')) : '';
		});
	}
	showSelectedFile(attachment1InputId, attachment1NameId);
	showSelectedFile(attachment2InputId, attachment2NameId);

	// auto-ping on load to verify resource wiring
	function doPing() {
		var el = document.getElementById(pingStatusId);
		if (el) el.textContent = 'Pinging...';
		fetch(pingUrl, { headers: { 'Accept': 'application/json' }, credentials: 'same-origin' })
			.then(function (resp) {
				return resp.text();
			})
			.then(function (text) {
				try {
					var json = text ? JSON.parse(text) : null;
					if (json && json.status === 'pong') {
						if (el) el.textContent = 'Ping OK';
						console.log('Ping result:', json);
					} else {
						if (el) el.textContent = 'Ping failed (invalid response)';
						console.warn('Ping invalid response:', text);
					}
				} catch (e) {
					if (el) el.textContent = 'Ping failed (parse error)';
					console.error('Ping parse error, raw response:', text);
				}
			})
			.catch(function (err) {
				if (el) el.textContent = 'Ping failed (network)';
				console.error('Ping error', err);
			});
	}

	// EMPLOYEE LOOKUP code (debounced + robust parsing)
	var timer = null;
	var lastValue = '';

	function setStatus(msg, isError) {
		var el = document.getElementById(statusId);
		if (!el) return;
		el.textContent = msg || '';
		el.style.color = isError ? '#b91c1c' : '#6b7280';
	}

	function setLoading(loading) {
		var nameEl = document.getElementById(nameId);
		var desigEl = document.getElementById(designationId);
		if (loading) {
			if (nameEl) nameEl.setAttribute('readonly', 'readonly');
			if (desigEl) desigEl.setAttribute('readonly', 'readonly');
			setStatus('Looking up employee...');
		} else {
			if (nameEl) nameEl.removeAttribute('readonly');
			if (desigEl) desigEl.removeAttribute('readonly');
		}
	}

	function clearFields() {
		var nameEl = document.getElementById(nameId);
		var desigEl = document.getElementById(designationId);
		if (nameEl) nameEl.value = '';
		if (desigEl) desigEl.value = '';
	}

	function doLookup(employeeId) {
		if (!employeeId) {
			clearFields();
			setStatus('');
			return;
		}

		setLoading(true);

		var url = lookupUrl + (lookupUrl.indexOf('?') === -1 ? '?' : '&') + 'employeeId=' + encodeURIComponent(employeeId);

		fetch(url, {
			credentials: 'same-origin',
			headers: { 'Accept': 'application/json' }
		}).then(function (resp) {
			return resp.text().then(function (text) {
				if (!resp.ok) {
					console.error('Employee lookup non-OK response (status=' + resp.status + '):', text);
					throw new Error('Network response was not ok: ' + resp.status);
				}
				if (!text || text.trim().length === 0) {
					console.error('Employee lookup: empty response body');
					throw new Error('Empty response from server');
				}
				try {
					var json = JSON.parse(text);
					return json;
				} catch (parseErr) {
					console.error('Employee lookup: failed to parse JSON. Raw response:', text);
					throw parseErr;
				}
			});
		}).then(function (data) {
			setLoading(false);
			if (!data) {
				clearFields();
				setStatus('No response', true);
				return;
			}
			if (data.status === 'ok') {
				var en = data.employeeName || data.name || '';
				var ed = data.designation || '';
				
				var nameEl = document.getElementById(nameId);
				var desigEl = document.getElementById(designationId);

				if (nameEl) nameEl.value = en;
				if (desigEl) desigEl.value = ed;

				setStatus('Found: ' + (en || employeeId));
			} else if (data.status === 'not-found') {
				clearFields();
				setStatus('Employee not found', true);
			} else if (data.status === 'error') {
				clearFields();
				setStatus((data.message ? data.message : 'Error fetching') , true);
			} else {
				clearFields();
				setStatus('Unexpected response', true);
			}
		}).catch(function (err) {
			setLoading(false);
			clearFields();
			console.error('Employee lookup error', err);
			setStatus('Lookup failed: ' + (err && err.message ? err.message : 'unknown'), true);
		});
	}

	var empEl = document.getElementById(inputId);
	if (!empEl) {
		// still run ping to verify resource wiring
		doPing();
		return;
	}

	// trigger lookup on blur and on pause in typing (debounce)
	empEl.addEventListener('blur', function () {
		var v = empEl.value ? empEl.value.trim() : '';
		if (v === '') {
			clearFields();
			setStatus('');
			return;
		}
		if (v === lastValue) return;
		lastValue = v;
		doLookup(v);
	});

	empEl.addEventListener('input', function () {
		var v = empEl.value ? empEl.value.trim() : '';
		if (v === '') {
			clearFields();
			setStatus('');
			lastValue = '';
			return;
		}
		if (timer) clearTimeout(timer);
		timer = setTimeout(function () {
			if (v === lastValue) return;
			lastValue = v;
			doLookup(v);
		}, 300);
	});

	
})();
</script>
