<%@ page import="com.liferay.portal.kernel.util.Validator" %>
<%@ taglib uri="http://java.sun.com/portlet_2_0" prefix="portlet" %>
<%@ taglib uri="http://liferay.com/tld/theme" prefix="liferay-theme" %>
<%@ taglib uri="http://liferay.com/tld/ui" prefix="liferay-ui" %>

<liferay-theme:defineObjects />
<portlet:defineObjects />

<portlet:resourceURL var="lookupURL" id="employeeLookup" />
<portlet:resourceURL var="managerListURL" id="employeeListByManager" />
<portlet:resourceURL var="activeEventsURL" id="activeEvents" />

<portlet:actionURL name="/event/submitNomination" var="submitURL" />

<link rel="stylesheet" href="<%= request.getContextPath() %>/css/main.css" />

<form class="upload-form" action="${submitURL}" method="post" novalidate>
  <input type="hidden" id="<portlet:namespace/>formDate" name="<portlet:namespace/>formDate" value="<%= System.currentTimeMillis() %>" />

  <!-- Nomination type (single-line) -->
  <div class="form-row" style="margin-bottom:12px; display:flex; align-items:center; gap:16px;">
    <label style="margin:0; display:flex; align-items:center; gap:6px;">
      <input type="radio"
             id="<portlet:namespace/>nominationTypeSelf"
             name="<portlet:namespace/>nominationType"
             value="SELF"
             checked />
      <span>Self Nomination</span>
    </label>

    <label style="margin:0; display:flex; align-items:center; gap:6px;">
      <input type="radio"
             id="<portlet:namespace/>nominationTypeManager"
             name="<portlet:namespace/>nominationType"
             value="MANAGER" />
      <span>Manager Nomination</span>
    </label>
  </div>

  <!-- Employee inputs -->
  <div class="form-row" style="margin-top:6px;">
    <div class="form-col" id="textIdCol">
      <label for="<portlet:namespace/>employeeId">Employee ID</label>
      <input type="text" id="<portlet:namespace/>employeeId" name="<portlet:namespace/>employeeId" />
      <div id="<portlet:namespace/>employeeIdStatus" style="font-size:12px;color:#6b7280;margin-top:6px;"></div>
    </div>

    <div class="form-col" id="selectIdCol" style="display:none;">
      <label for="<portlet:namespace/>employeeIdSelect">Employee (select)</label>
      <select id="<portlet:namespace/>employeeIdSelect" name="<portlet:namespace/>employeeIdSelect">
        <option value="">-- Select employee --</option>
      </select>
      <div id="<portlet:namespace/>employeeSelectStatus" style="font-size:12px;color:#6b7280;margin-top:6px;"></div>
    </div>

    <div class="form-col">
      <label for="<portlet:namespace/>employeeName">Employee Name</label>
      <input type="text" id="<portlet:namespace/>employeeName" name="<portlet:namespace/>employeeName" readonly />
    </div>
  </div>

  <!-- Designation and Event -->
  <div class="form-row" style="margin-top:12px;">
    <div class="form-col">
      <label for="<portlet:namespace/>designation">Designation</label>
      <input type="text" id="<portlet:namespace/>designation" name="<portlet:namespace/>designation" readonly />
    </div>

    <div class="form-col">
      <label for="<portlet:namespace/>eventName">Event</label>
      <select id="<portlet:namespace/>eventName" name="<portlet:namespace/>eventName">
        <option value="">-- Loading events --</option>
      </select>
      <div id="<portlet:namespace/>eventStatus" style="font-size:12px;color:#6b7280;margin-top:6px;"></div>
    </div>
  </div>

  <!-- Hidden authoritative employee id (used by server) -->
  <input type="hidden" id="<portlet:namespace/>employeeIdHidden" name="<portlet:namespace/>employeeIdHidden" value="" />

  <div class="button-group" style="margin-top:12px;">
    <button type="submit" class="btn btn-upload">Submit Nomination</button>
    <button type="reset" class="btn btn-clear">Clear</button>
  </div>

  <liferay-ui:success key="rnr-submit-success" message="Nomination submitted successfully." />
  <liferay-ui:error   key="rnr-submit-error"   message="Something went wrong. Please try again." />
</form>

<script type="text/javascript">
(function () {
  var ns = '<portlet:namespace/>';
  var lookupUrl = '<%= lookupURL %>';
  var managerUrl = '<%= managerListURL %>';
  var activeEventsUrl = '<%= activeEventsURL %>';

  var radioSelf = document.getElementById(ns + 'nominationTypeSelf');
  var radioManager = document.getElementById(ns + 'nominationTypeManager');

  var textCol = document.getElementById('textIdCol');
  var selectCol = document.getElementById('selectIdCol');
  var empInput = document.getElementById(ns + 'employeeId');
  var empSelect = document.getElementById(ns + 'employeeIdSelect');
  var nameInput = document.getElementById(ns + 'employeeName');
  var desigInput = document.getElementById(ns + 'designation');
  var hiddenInput = document.getElementById(ns + 'employeeIdHidden');

  function setModeSelf() {
    textCol.style.display = '';
    selectCol.style.display = 'none';
    if (empInput) empInput.removeAttribute('disabled');
    if (empSelect) empSelect.setAttribute('disabled', 'disabled');
    nameInput.value = '';
    desigInput.value = '';
    if (hiddenInput) hiddenInput.value = '';
  }

  function setModeManager() {
    textCol.style.display = 'none';
    selectCol.style.display = '';
    if (empInput) empInput.setAttribute('disabled', 'disabled');
    if (empSelect) empSelect.removeAttribute('disabled');
    nameInput.value = '';
    desigInput.value = '';
    if (hiddenInput) hiddenInput.value = '';
    loadEmployeesForManager();
  }

  function onNominationTypeChange() {
    if (radioManager && radioManager.checked) {
      setModeManager();
    } else {
      setModeSelf();
    }
  }

  if (radioSelf) radioSelf.addEventListener('change', onNominationTypeChange);
  if (radioManager) radioManager.addEventListener('change', onNominationTypeChange);

  // -------------------------------
  // Self lookup (debounced)
  // -------------------------------
  var timer = null, lastValue = '';

  function setStatus(id, msg, isError) {
    var el = document.getElementById(id);
    if (!el) return;
    el.textContent = msg || '';
    el.style.color = isError ? '#b91c1c' : '#6b7280';
  }

  function doLookup(employeeId) {
    if (!employeeId) {
      nameInput.value = '';
      desigInput.value = '';
      if (hiddenInput) hiddenInput.value = '';
      setStatus(ns + 'employeeIdStatus', '');
      return;
    }

    setStatus(ns + 'employeeIdStatus', 'Looking up employee...');

    var url = lookupUrl + (lookupUrl.indexOf('?') === -1 ? '?' : '&') + 'employeeId=' + encodeURIComponent(employeeId);

    fetch(url, {
      credentials: 'same-origin',
      headers: { 'Accept': 'application/json' }
    }).then(function (resp) {
      return resp.text().then(function (text) {
        if (!resp.ok) {
          throw new Error('Network response was not ok: ' + resp.status);
        }
        try {
          var json = text ? JSON.parse(text) : null;
          return json;
        } catch (err) {
          throw err;
        }
      });
    }).then(function (data) {
      if (!data) {
        nameInput.value = '';
        desigInput.value = '';
        if (hiddenInput) hiddenInput.value = '';
        setStatus(ns + 'employeeIdStatus', 'No response', true);
        return;
      }
      if (data.status === 'ok') {
        var en = data.employeeName || '';
        var des = data.designation || '';
        if (nameInput) nameInput.value = en;
        if (desigInput) desigInput.value = des.toUpperCase();
        if (hiddenInput) hiddenInput.value = (data.employeeId || employeeId);
        setStatus(ns + 'employeeIdStatus', 'Found: ' + (en || employeeId));
      } else if (data.status === 'not-found') {
        nameInput.value = '';
        desigInput.value = '';
        if (hiddenInput) hiddenInput.value = '';
        setStatus(ns + 'employeeIdStatus', 'Employee not found', true);
      } else if (data.status === 'error') {
        nameInput.value = '';
        desigInput.value = '';
        if (hiddenInput) hiddenInput.value = '';
        setStatus(ns + 'employeeIdStatus', (data.message || 'Error fetching'), true);
      } else {
        nameInput.value = '';
        desigInput.value = '';
        if (hiddenInput) hiddenInput.value = '';
        setStatus(ns + 'employeeIdStatus', 'Unexpected response', true);
      }
    }).catch(function (err) {
      nameInput.value = '';
      desigInput.value = '';
      if (hiddenInput) hiddenInput.value = '';
      setStatus(ns + 'employeeIdStatus', 'Lookup failed: ' + (err && err.message ? err.message : 'unknown'), true);
      console.error('Employee lookup error', err);
    });
  }

  if (empInput) {
    empInput.addEventListener('input', function () {
      var v = empInput.value ? empInput.value.trim() : '';
      if (timer) clearTimeout(timer);
      timer = setTimeout(function () {
        if (v && v !== lastValue) { lastValue = v; doLookup(v); }
      }, 300);
    });
    empInput.addEventListener('blur', function () {
      var v = empInput.value ? empInput.value.trim() : '';
      if (v && v !== lastValue) { lastValue = v; doLookup(v); }
    });
  }

  // -------------------------------
  // Manager mode: load direct reports and populate select
  // -------------------------------
  function loadEmployeesForManager() {
    setStatus(ns + 'employeeSelectStatus', 'Loading employees...');
    while (empSelect.options && empSelect.options.length > 1) empSelect.remove(1);
    fetch(managerUrl, { credentials: 'same-origin', headers: { 'Accept': 'application/json' } })
      .then(function (r) { return r.text(); })
      .then(function (text) {
        var json = null;
        try { json = text ? JSON.parse(text) : null; } catch (e) { console.error('managerList parse', e, text); setStatus(ns + 'employeeSelectStatus', 'Failed to parse employee list', true); return; }
        if (json && json.status === 'ok' && Array.isArray(json.employees)) {
          json.employees.forEach(function (e) {
            var id = e.employeeId || '';
            var name = e.name || '';
            var desig = (e.designation || '').toUpperCase();
            var opt = document.createElement('option');
            opt.value = id;
            opt.text = name ? (name + ' (' + id + ')') : id;
            opt.setAttribute('data-name', name);
            opt.setAttribute('data-designation', desig);
            empSelect.add(opt);
          });
          setStatus(ns + 'employeeSelectStatus', 'Found ' + json.employees.length + ' employee(s).');
        } else if (json && json.status === 'not-found') {
          setStatus(ns + 'employeeSelectStatus', 'No direct reports found', true);
        } else {
          setStatus(ns + 'employeeSelectStatus', 'Unexpected response', true);
          console.warn('managerList unexpected', json);
        }
      }).catch(function (err) { console.error('loadEmployeesForManager failed', err); setStatus(ns + 'employeeSelectStatus', 'Failed to load employees', true); });
  }

  if (empSelect) {
    empSelect.addEventListener('change', function () {
      var sel = empSelect.options[empSelect.selectedIndex];
      var id = sel ? sel.value : '';
      var name = sel ? sel.getAttribute('data-name') : '';
      var desig = sel ? sel.getAttribute('data-designation') : '';
      nameInput.value = name || '';
      desigInput.value = (desig || '').toUpperCase();
      if (hiddenInput) hiddenInput.value = id || '';
    });
  }

  // -------------------------------
  // Load active events into the event select (names only)
  // -------------------------------
  function loadActiveEvents() {
    setStatus(ns + 'eventStatus', 'Loading events...');
    fetch(activeEventsUrl, { credentials: 'same-origin', headers: { 'Accept': 'application/json' } })
      .then(function (r) { return r.text(); })
      .then(function (text) {
        var arr = [];
        try { arr = text ? JSON.parse(text) : []; } catch (e) { console.error('parse active events', e, text); setStatus(ns + 'eventStatus', 'Failed to parse events', true); return; }
        var sel = document.getElementById(ns + 'eventName');
        if (!sel) return;
        sel.innerHTML = '';
        var placeholder = document.createElement('option');
        placeholder.value = '';
        placeholder.text = '-- Select event --';
        sel.add(placeholder);
        if (!arr || arr.length === 0) {
          setStatus(ns + 'eventStatus', 'No active events found', true);
          return;
        }
        arr.forEach(function (ev) {
          var name = ev.name || '';
          var o = document.createElement('option');
          o.value = name; // keep server-side compatibility
          o.text = name;  // only show name (no dates)
          if (ev.description) o.setAttribute('data-description', ev.description);
          sel.add(o);
        });
        setStatus(ns + 'eventStatus', 'Found ' + arr.length + ' event(s).');
      }).catch(function (err) { console.error('activeEvents fetch error', err); setStatus(ns + 'eventStatus', 'Failed to load events', true); });
  }

  // initialize default mode & load events
  onNominationTypeChange();
  loadActiveEvents();

})();
</script>
