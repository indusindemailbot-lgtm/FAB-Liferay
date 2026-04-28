<%@ page import="com.liferay.portal.kernel.util.Validator" %>
<%@ taglib uri="http://java.sun.com/portlet_2_0" prefix="portlet"%>
<%@ taglib uri="http://liferay.com/tld/theme" prefix="liferay-theme"%>
<%@ taglib uri="http://liferay.com/tld/ui" prefix="liferay-ui"%>

<liferay-theme:defineObjects />
<portlet:defineObjects />

<link rel="stylesheet" href="<%= request.getContextPath() %>/css/main.css" />

<%-- Resource/action URLs --%>
<portlet:resourceURL var="lookupURL" id="employeeLookup" />
<portlet:resourceURL var="pingURL"     id="ping" />
<portlet:actionURL name="/rnr/submitNomination" var="submitURL" />

<%
    String namespace = renderResponse.getNamespace();
%>

<form class="upload-form"
      action="${submitURL}"
      method="post"
      enctype="multipart/form-data"
      novalidate>
  <input type="hidden"
         id="<portlet:namespace/>formDate"
         name="<portlet:namespace/>formDate"
         value="<%= System.currentTimeMillis() %>" />

  <div class="form-row">
    <div class="form-col">
      <label for="<portlet:namespace/>employeeId">Employee Id</label>
      <input type="text"
             id="<portlet:namespace/>employeeId"
             name="<portlet:namespace/>employeeId"
             required />
      <div id="<portlet:namespace/>employeeIdStatus" style="font-size:12px;color:#6b7280;margin-top:6px;"></div>
    </div>

    <div class="form-col">
      <label for="<portlet:namespace/>employeeName">Employee Name</label>
      <input type="text"
             id="<portlet:namespace/>employeeName"
             name="<portlet:namespace/>employeeName"
             required />
    </div>
  </div>

  <div class="form-row">
    <div class="form-col">
      <label for="<portlet:namespace/>designation">Designation</label>
      <input type="text"
             id="<portlet:namespace/>designation"
             name="<portlet:namespace/>designation"
             required />
    </div>

    <div class="form-col">
      <label for="<portlet:namespace/>nominationFor">Nomination For</label>
      <input type="text"
             id="<portlet:namespace/>nominationFor"
             name="<portlet:namespace/>nominationFor"
             required />
    </div>
  </div>

  <div class="form-row">
    <div class="form-col">
      <label for="<portlet:namespace/>message">Remarks / Reason</label>
      <textarea id="<portlet:namespace/>message"
                name="<portlet:namespace/>message"
                rows="4"
                placeholder="Write the reason for nomination"
                required></textarea>
    </div>
  </div>

  <div class="form-row">
    <div class="form-col">
      <label for="<portlet:namespace/>employeePhoto">Employee Photo (PNG/JPG)</label>
      <%-- IMPORTANT: name must match the server-side upload field "photoFile" (namespaced on client) --%>
      <input type="file"
             id="<portlet:namespace/>employeePhoto"
             name="<portlet:namespace/>photoFile"
             accept="image/png,image/jpeg,image/jpg" />
      <small style="margin-top:6px;color:#6b7280;">Max 5 MB; png/jpg/jpeg</small>
    </div>
  </div>

  <div class="button-group" style="margin-top:14px;">
    <button type="submit" class="btn btn-upload">Submit Nomination</button>
    <button type="reset" class="btn btn-clear" style="margin-left:8px;">Clear</button>
  </div>

  <liferay-ui:success key="rnr-submit-success" message="Nomination submitted successfully." />
  <liferay-ui:error   key="rnr-submit-error"   message="Something went wrong. Please try again." />
</form>

<div style="margin-top:12px;">
  <a id="pingLink" href="${pingURL}">Ping</a>
  <span id="<portlet:namespace/>pingStatus" style="margin-left:10px;color:#6b7280;font-size:12px;">(ping status)</span>
</div>

<script type="text/javascript">
(function () {
  var ns = '<portlet:namespace/>';
  var lookupUrl = '<%= lookupURL %>';
  var pingUrl = '<%= pingURL %>';

  var inputId = ns + 'employeeId';
  var nameId = ns + 'employeeName';
  var desigId = ns + 'designation';
  var statusId = ns + 'employeeIdStatus';
  var pingStatusId = ns + 'pingStatus';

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

  // Ensure clicking the link performs normal navigation (but we prefer fetch)
  var pingLink = document.getElementById('pingLink');
  if (pingLink) {
    pingLink.addEventListener('click', function (evt) {
      evt.preventDefault();
      doPing();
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
    var desigEl = document.getElementById(desigId);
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
    var desigEl = document.getElementById(desigId);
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
        var des = data.designation || '';
        var nameEl = document.getElementById(nameId);
        var desigEl = document.getElementById(desigId);

        if (nameEl) nameEl.value = en;
        if (desigEl) desigEl.value = des;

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
    // still run ping to verify resource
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

  // Run an initial ping to check wiring
  doPing();

})();
</script>
