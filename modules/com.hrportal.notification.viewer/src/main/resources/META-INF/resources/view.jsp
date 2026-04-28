<%@ page isELIgnored="true" %>
<%@ page import="java.lang.String" %>
<%@ taglib uri="http://java.sun.com/portlet_2_0" prefix="portlet" %>

<portlet:defineObjects />

<portlet:resourceURL var="fetchNotificationsURL" id="/notifications/fetch" />
<portlet:resourceURL var="previewNotificationURL" id="/notifications/preview" />
<portlet:resourceURL var="openNotificationURL" id="/notifications/open" />
<portlet:resourceURL var="workflowActionURL" id="/notifications/performWorkflowAction" />

<%
    String fetchUrl = (String) pageContext.getAttribute("fetchNotificationsURL");
    String previewUrl = (String) pageContext.getAttribute("previewNotificationURL");
    String openUrl = (String) pageContext.getAttribute("openNotificationURL");
    String workflowUrl = (String) pageContext.getAttribute("workflowActionURL");
    String namespace = renderResponse.getNamespace();
%>

<style>
  /* Basic UI styling */
  .ev-container { max-width: 920px; margin: 18px auto; border-radius: 16px; background: #ffffff; box-shadow: 0 8px 30px rgba(18,34,60,0.06); padding: 18px; font-family: Inter, Roboto, Arial, sans-serif; color: #111827; }
  .ev-tabs { display:flex; gap:12px; margin-bottom:16px; border-bottom:2px solid #eef2fb; align-items:center; }
  .ev-tab { font-size:16px; font-weight:700; color:#1e293b; background:none; border:none; padding:10px 20px; border-radius:10px 10px 0 0; cursor:pointer; white-space:nowrap; }
  .ev-tab.active { color: #1c6df4; border-bottom:3px solid #1c6df4; background:transparent; }
  .ev-list { display:flex; flex-direction:column; gap:12px; padding:12px; min-height:120px; }
  .ev-item { display:flex; gap:14px; align-items:flex-start; padding:12px; border-radius:12px; transition: background .15s, transform .12s; background: linear-gradient(180deg, #ffffff, #fbfcff); border:1px solid #f1f5f9; cursor: pointer; text-decoration: none; }
  .ev-item:hover { transform: translateY(-3px); box-shadow: 0 10px 26px rgba(18,34,60,0.06); }
  .ev-body { flex:1 1 auto; min-width:0; }
  .ev-title.unread { font-weight:600; }
  .ev-title { font-size:15px; font-weight:400; color:#0f1724; margin-bottom:6px; line-height:1.2; overflow:hidden; display:-webkit-box; -webkit-line-clamp:2; -webkit-box-orient:vertical; }
  .ev-meta { font-size:13px; color:#515763; display:flex; gap:10px; align-items:center; flex-wrap:wrap; }
  .ev-actions { display:flex; align-items:center; gap:8px; margin-left:12px; }
  .ev-eye { display:inline-flex; align-items:center; justify-content:center; width:36px; height:36px; border-radius:8px; border:1px solid #e6eefc; background:#fff; text-decoration:none; cursor: pointer; padding:0; font-size:16px; }
  .ev-menu-btn { display:inline-flex; align-items:center; justify-content:center; width:32px; height:32px; border-radius:8px; border:1px solid #e6eefc; background:#fff; cursor:pointer; padding:0; font-size:18px; line-height:1; }
  .ev-empty { padding:24px; text-align:center; color:#6b7280; }

  /* Status badge */
  .ev-status { padding:2px 8px; border-radius:999px; font-size:12px; font-weight:600; }
  .ev-status-approved { background:#dcfce7; color:#166534; }
  .ev-status-rejected { background:#fee2e2; color:#b91c1c; }
  .ev-status-pending  { background:#fef9c3; color:#854d0e; }

  /* Modal styles */
  .nv-modal-backdrop { position: fixed; inset: 0; background: rgba(0,0,0,0.55); display: none; align-items: center; justify-content: center; z-index: 2147483000; padding: 20px; }
  .nv-modal { background: #ffffff; border-radius: 12px; padding: 20px; width: 760px; max-width: 98%; max-height: 86vh; overflow: auto; box-shadow: 0 40px 120px rgba(2,6,23,0.5); position: relative; z-index: 2147483001; color: #0f1724; }
  .nv-modal .m-title { font-size:18px; font-weight:700; margin-bottom:8px; text-align:left; }
  .nv-modal .m-meta { font-size:13px; color:#6b7280; margin-bottom:12px; text-align:left; }
  .nv-field { display:flex; gap:10px; padding:8px 0; border-bottom: 1px dashed #eef2fb; align-items:center; }
  .nv-field-label { width:180px; font-weight:700; color:#0f1724; }
  .nv-field-value { flex:1; color:#111827; white-space:pre-wrap; }
  .nv-modal .m-attachments { margin-top:12px; display:flex; gap:8px; flex-wrap:wrap; }
  .nv-modal .m-attachment { padding:8px 10px; border-radius:8px; border:1px solid #e6eefc; background:#fff; text-decoration:none; color:#0f1724; }
  .nv-modal-close { position:absolute; right:14px; top:10px; cursor:pointer; font-size:22px; border:none; background:none; color:#374151; }

  /* 3-dot context menu */
  .nv-menu { position:fixed; min-width:180px; background:#ffffff; border-radius:10px; box-shadow:0 12px 30px rgba(15,23,42,0.25); border:1px solid #e5e7eb; z-index:2147483002; padding:4px 0; font-family: inherit; display:none; }
  .nv-menu-item { padding:8px 14px; font-size:14px; cursor:pointer; white-space:nowrap; color:#111827; }
  .nv-menu-item:hover { background:#eef2ff; }

  @media (max-width:720px) {
    .ev-container { padding:12px; margin:12px; }
    .ev-tab { padding:8px 14px; font-size:14px; }
    .ev-title { font-size:14px; -webkit-line-clamp:2; }
    .nv-modal { width: 94%; padding:16px; }
    .nv-field-label { width:140px; font-size:14px; }
  }
</style>

<div class="ev-container" id="notifications-app">
  <div class="ev-tabs" role="tablist" aria-label="Notifications Tabs">
    <button class="ev-tab active" data-filter="ALL" role="tab">All</button>
    <button style="display: none;" class="ev-tab" data-filter="RNR" role="tab">RNR Nominations</button>
    <button class="ev-tab" data-filter="CUSTOMER" role="tab">Customer Appreciation</button>
  </div>

  <div id="nv-list" class="ev-list" role="list">Loading...</div>
</div>

<!-- Modal skeleton (hidden — appended to body at runtime) -->
<div id="nv-modal-root" style="display:none;">
  <div id="nv-modal-backdrop" class="nv-modal-backdrop" role="dialog" aria-hidden="true">
    <div class="nv-modal" role="document" aria-labelledby="nv-modal-title">
      <button class="nv-modal-close" id="nv-modal-close" aria-label="Close">&times;</button>
      <div id="nv-modal-header">
        <div class="m-title" id="nv-modal-title">Preview</div>
        <div class="m-meta" id="nv-modal-meta"></div>
      </div>
      <div id="nv-modal-body"></div>
      <div id="nv-modal-attachments" class="m-attachments"></div>
    </div>
  </div>
</div>

<!-- 3-dot context menu -->
<div id="nv-menu" class="nv-menu">
  <div class="nv-menu-item" data-action="approve">Approve</div>
  <div class="nv-menu-item" data-action="reject">Reject</div>
</div>

<script>
  var fetchUrl = '<%= (fetchUrl != null ? fetchUrl : "") %>';
  var previewUrl = '<%= (previewUrl != null ? previewUrl : "") %>';
  var openUrl = '<%= (openUrl != null ? openUrl : "") %>';
  var workflowActionUrl = '<%= (workflowUrl != null ? workflowUrl : "") %>';
  var namespace = '<%= (namespace != null ? namespace : "") %>';

  // ========== MAPPINGS ==========

  var rnrFieldMap = {
    "Text75767050": "employeeId",
    "Text21513675": "employeeName",
    "Text24131267": "designation",
    "Text18299064": "nominationFor",
    "Text94137222": "message"
  };

  var rnrLabelMap = {
    "employeeName": "Employee Name",
    "employeeId": "Employee ID",
    "nominationFor": "Nomination For",
    "designation": "Designation",
    "message": "Remarks"
  };

  var rnrDisplayOrder = ["employeeName", "employeeId", "nominationFor", "designation", "message"];

  var appFieldMap = {
    "Text56727350": "appreciationFor",
    "Text19370600": "from",
    "Text63343788": "designation",
    "Text79384590": "message"
  };

  var appLabelMap = {
    "appreciationFor": "Appreciation For",
    "designation": "Designation",
    "message": "Description",
    "from": "From"
  };

  var appDisplayOrder = ["appreciationFor", "designation", "message", "from"];

  function mergeFieldMaps(dynamicMap) {
    var refSet = {};
    Object.keys(dynamicMap).forEach(function(k) { refSet[dynamicMap[k]] = true; });
    return { dynamicMap: dynamicMap, refSet: refSet };
  }

  var rnrMapInfo = mergeFieldMaps(rnrFieldMap);
  var appMapInfo = mergeFieldMaps(appFieldMap);

  function escapeHtml(str) {
    if (str === null || str === undefined) return '';
    return String(str).replace(/[&<>"']/g, function(m){ return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":"&#39;"}[m]; });
  }

  // ======== GLOBAL STATE FOR MENU ========
  var nvMenu = document.getElementById('nv-menu');
  var currentMenuEventId = null;
  var currentMenuWorkflowTaskId = 0;

  function getStatusInfo(item) {
    var raw = (item.nvStatus || '').toString().toLowerCase();
    if (raw === 'approved' || raw === 'approve') {
      return { label: 'Approved', cls: 'approved' };
    }
    if (raw === 'rejected' || raw === 'reject') {
      return { label: 'Rejected', cls: 'rejected' };
    }
    return { label: 'Pending', cls: 'pending' };
  }

  // ========== Notification list loading & rendering ==========

  async function loadNotifs() {
    try {
      var res = await fetch(fetchUrl, { credentials: 'same-origin' });
      var items = await res.json();
      window._nvItems = items;
      renderList('ALL');
    } catch (err) {
      document.getElementById('nv-list').innerHTML = '<div class="ev-empty">Failed to load notifications.</div>';
      console.error('Failed to fetch notifications', err);
    }
  }

  function getFilterMatches(item, filter) {
    if (!item) return false;
    if (filter === 'ALL') return true;
    var t = (item.inferredType || item.type || '').toString().toLowerCase();
    if (filter === 'RNR') return t.indexOf('rnr') !== -1 || t.indexOf('nomination') !== -1;
    if (filter === 'CUSTOMER') return t.indexOf('customer') !== -1 || t.indexOf('appreciation') !== -1;
    return true;
  }

  function renderList(filter) {
    var container = document.getElementById('nv-list');
    container.innerHTML = '';
    var items = (window._nvItems || []).filter(function(i){ return getFilterMatches(i, filter); });

    if (!items || items.length === 0) {
      container.innerHTML = '<div class="ev-empty">No notifications</div>';
      return;
    }

    items.forEach(function(i) {
      var li = document.createElement('div');
      li.className = 'ev-item';
      li.setAttribute('role', 'listitem');
      li.setAttribute('tabindex', '0');
      li.dataset.eventid = i.eventId;
      li.dataset.workflowTaskId = i.workflowTaskId || 0;

      var title = i.title || (i.payload && i.payload.title) || i.inferredType || i.type || 'Notification';

      var when = '';
      try {
        if (i.timestamp && !isNaN(Number(i.timestamp)) && Number(i.timestamp) > 0) {
          when = new Date(Number(i.timestamp)).toLocaleString();
        } else if (i.timestampIso) {
          var dt = new Date(i.timestampIso);
          if (!isNaN(dt.getTime())) when = dt.toLocaleString();
        }
      } catch (e) { when = ''; }

      var statusInfo = getStatusInfo(i);
      var statusHtml =
        '<span class="ev-status ev-status-' + statusInfo.cls + '">' +
          escapeHtml(statusInfo.label) +
        '</span>';

      var iconsSvg = window.location.origin + '/o/classic-theme/images/clay/icons.svg#view';
      var eyeButton =
        '<button type="button" class="ev-eye" title="Preview" ' +
        'onclick="openPreview(' + i.eventId + '); event.stopPropagation();">' +
          '<svg class="lexicon-icon lexicon-icon-view" role="presentation" aria-hidden="true">' +
            '<use xlink:href="' + iconsSvg + '"></use>' +
          '</svg>' +
        '</button>';

      var showMenu = (i.workflowTaskId && Number(i.workflowTaskId) > 0 && statusInfo.cls === 'pending');
      var menuButton = '';
      if (showMenu) {
        menuButton =
          '<button type="button" class="ev-menu-btn" title="More" ' +
          'onclick="openMenu(event,' + i.eventId + ',' + (i.workflowTaskId || 0) + '); event.stopPropagation();">' +
            '&#8942;' +
          '</button>';
      }

      li.innerHTML =
        '<div class="ev-body">' +
          '<div class="ev-title ' + (i.archived ? '' : 'unread') + '">' + escapeHtml(title) + '</div>' +
          '<div class="ev-meta">' +
            (when ? '<span>' + escapeHtml(when) + '</span>' : '') +
            statusHtml +
          '</div>' +
        '</div>' +
        '<div class="ev-actions">' + eyeButton + menuButton + '</div>';

      li.addEventListener('click', function(evt) {
        if (evt.target && evt.target.closest && (evt.target.closest('.ev-eye') || evt.target.closest('.ev-menu-btn'))) return;
        handleOpen(i.eventId);
      });

      li.addEventListener('keydown', function(evt) {
        if (evt.key === 'Enter' || evt.key === ' ') {
          evt.preventDefault();
          handleOpen(i.eventId);
        }
      });

      container.appendChild(li);
    });
  }

  async function handleOpen(eventId) {
    console.info('Opening notification eventId=' + eventId);
    try {
      var namespacedParam = namespace + 'eventId';
      var targetUrl = openUrl + '&' + namespacedParam + '=' + encodeURIComponent(eventId);

      var res = await fetch(targetUrl, { method: 'GET', credentials: 'same-origin' });
      var json = await res.json();

      console.info('open response', json);

      if (json && json.redirect) {
        window.open(json.redirect, '_blank');
        return;
      }

      var found = (window._nvItems || []).find(function(x){ return x.eventId == eventId; });
      alert('Notification details:\n\n' + JSON.stringify(found && (found.payload || found) || json, null, 2));
    } catch (err) {
      console.error('Open failed', err);
      var found = (window._nvItems || []).find(function(x){ return x.eventId == eventId; });
      alert('Notification details:\n\n' + JSON.stringify(found && (found.payload || found) || {}, null, 2));
    }
  }

  // ====== 3-dot MENU LOGIC ======
  window.openMenu = function(ev, eventId, workflowTaskId) {
    currentMenuEventId = eventId;
    currentMenuWorkflowTaskId = workflowTaskId || 0;

    var approveItem = nvMenu.querySelector('[data-action="approve"]');
    var rejectItem = nvMenu.querySelector('[data-action="reject"]');
    if (currentMenuWorkflowTaskId > 0) {
      if (approveItem) approveItem.style.display = 'block';
      if (rejectItem) rejectItem.style.display = 'block';
    } else {
      if (approveItem) approveItem.style.display = 'none';
      if (rejectItem) rejectItem.style.display = 'none';
    }

    nvMenu.style.display = 'block';

    var rect = ev.currentTarget.getBoundingClientRect();
    var top = rect.bottom + 4;
    var left = rect.right - 190;
    if (left < 8) left = 8;

    nvMenu.style.top = top + 'px';
    nvMenu.style.left = left + 'px';
  };

  function hideMenu() {
    nvMenu.style.display = 'none';
    currentMenuEventId = null;
    currentMenuWorkflowTaskId = 0;
  }

  nvMenu.addEventListener('click', function(e) {
    var item = e.target.closest('.nv-menu-item');
    if (!item) return;
    var action = item.getAttribute('data-action');
    if (!currentMenuEventId) {
      hideMenu();
      return;
    }

    if (action === 'open') {
      handleOpen(currentMenuEventId);
    } else if (action === 'approve') {
      performWorkflowAction(currentMenuEventId, currentMenuWorkflowTaskId, 'approve');
    } else if (action === 'reject') {
      performWorkflowAction(currentMenuEventId, currentMenuWorkflowTaskId, 'reject');
    }
    hideMenu();
  });

  async function performWorkflowAction(eventId, workflowTaskId, transition) {
    if (!workflowTaskId || workflowTaskId <= 0) {
      alert('This notification has no workflow task attached.');
      return;
    }

    try {
      var params = new URLSearchParams();
      params.append(namespace + 'eventId', eventId);
      params.append(namespace + 'workflowTaskId', workflowTaskId);
      params.append(namespace + 'transition', transition);

      var res = await fetch(workflowActionUrl, {
        method: 'POST',
        credentials: 'same-origin',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8' },
        body: params.toString()
      });

      var json = await res.json();
      console.log('[WorkflowAction] response', json);

      if (json.status === 'success') {
        
        loadNotifs(); // reload to refresh nvStatus + hide menu
      } else {
        
      }
    } catch (e) {
      console.error('[WorkflowAction] error', e);
      alert('Action failed. See console.');
    }
  }

  document.addEventListener('click', function(evt) {
    if (!nvMenu) return;
    if (nvMenu.style.display !== 'block') return;
    var isMenu = evt.target.closest && evt.target.closest('#nv-menu');
    var isBtn = evt.target.closest && evt.target.closest('.ev-menu-btn');
    if (!isMenu && !isBtn) {
      hideMenu();
    }
  });

  // ========= Preview logic (RNR/Appreciation) + attachment link for Appreciation =========
  window.openPreview = function(eventId) {
    (async function() {
      var namespaced = namespace + 'eventId=' + encodeURIComponent(eventId);
      var url = previewUrl + '&' + namespaced;
      console.group('[Preview] opening eventId=' + eventId);
      console.log('[Preview] request url=', url);
      try {
        var res = await fetch(url, { credentials: 'same-origin' });
        var text = await res.text();
        var json = null;
        try { json = JSON.parse(text); } catch (e) { console.warn('[Preview] failed to parse JSON', e); }

        if (!res.ok || !json || !json.ok) {
          console.warn('[Preview] preview unavailable. status=', res.status, 'json=', json);
          alert('Preview unavailable. See browser console for details.');
          console.groupEnd();
          return;
        }

        var rawFields = json.fields || {};
        var normalized = {};

        function populateFromMap(mapInfo) {
          Object.keys(mapInfo.dynamicMap).forEach(function(dynName) {
            var ref = mapInfo.dynamicMap[dynName];
            if (rawFields.hasOwnProperty(ref) && !normalized.hasOwnProperty(ref)) {
              normalized[ref] = rawFields[ref];
            } else if (rawFields.hasOwnProperty(dynName) && !normalized.hasOwnProperty(ref)) {
              normalized[ref] = rawFields[dynName];
            }
          });
        }

        Object.keys(rawFields).forEach(function(k){
          if (!k.toLowerCase().startsWith('text') && k.length < 50) {
            normalized[k] = rawFields[k];
          }
        });

        populateFromMap(rnrMapInfo);
        populateFromMap(appMapInfo);

        var titleLower = (json.title || '').toString().toLowerCase();
        var detectedType = 'UNKNOWN';

        if (titleLower.indexOf('rnr') !== -1 || titleLower.indexOf('nomination') !== -1) {
          detectedType = 'RNR';
        } else {
          var appKeys = Object.keys(appMapInfo.refSet || {});
          var foundApp = appKeys.some(function(k){ return normalized.hasOwnProperty(k); });
          if (foundApp) detectedType = 'APPRECIATION';
          else {
            var rnrKeys = Object.keys(rnrMapInfo.refSet || {});
            var foundRnr = rnrKeys.some(function(k){ return normalized.hasOwnProperty(k); });
            if (foundRnr) detectedType = 'RNR';
          }
        }

        console.log('[Preview] detectedType=', detectedType, 'normalizedKeys=', Object.keys(normalized));

        var chosenDisplayOrder = [];
        var chosenLabelMap = {};
        var chosenDynamicMap = {};

        if (detectedType === 'RNR') {
          chosenDisplayOrder = rnrDisplayOrder.slice();
          chosenLabelMap = rnrLabelMap;
          chosenDynamicMap = rnrFieldMap;
        } else if (detectedType === 'APPRECIATION') {
          chosenDisplayOrder = appDisplayOrder.slice();
          chosenLabelMap = appLabelMap;
          chosenDynamicMap = appFieldMap;
        } else {
          chosenDisplayOrder = Object.keys(normalized);
          chosenDisplayOrder.sort();
          chosenDisplayOrder = chosenDisplayOrder.slice(0, 10);
          chosenLabelMap = {};
          chosenDisplayOrder.forEach(function(k){
            chosenLabelMap[k] = k;
          });
        }

        chosenDisplayOrder.forEach(function(ref) {
          if (!normalized.hasOwnProperty(ref)) {
            for (var dyn in chosenDynamicMap) {
              if (chosenDynamicMap[dyn] === ref) {
                if (rawFields.hasOwnProperty(dyn)) {
                  normalized[ref] = rawFields[dyn];
                }
                break;
              }
            }
          }
        });

        document.getElementById('nv-modal-title').innerText = json.title || 'Preview';
        document.getElementById('nv-modal-meta').innerText = '';

        var bodyEl = document.getElementById('nv-modal-body');
        bodyEl.innerHTML = '';

        chosenDisplayOrder.forEach(function(key) {
          var val = normalized[key];
          if (val === undefined || val === null || String(val).trim() === "") return;

          var row = document.createElement('div');
          row.className = 'nv-field';

          var lbl = document.createElement('div');
          lbl.className = 'nv-field-label';
          lbl.innerText = (chosenLabelMap[key] || key) + ':';

          var valEl = document.createElement('div');
          valEl.className = 'nv-field-value';
          valEl.innerText = val;

          row.appendChild(lbl);
          row.appendChild(valEl);
          bodyEl.appendChild(row);
        });

        // ==== NEW: Attachment link for Appreciation entries ====
        if (detectedType === 'APPRECIATION') {
          var attachUrl = '';
          if (typeof rawFields['attachment1Url'] === 'string' && rawFields['attachment1Url'].trim() !== '') {
            attachUrl = rawFields['attachment1Url'].trim();
          } else if (typeof normalized['attachment1Url'] === 'string' && normalized['attachment1Url'].trim() !== '') {
            attachUrl = normalized['attachment1Url'].trim();
          }

          if (attachUrl) {
            var row = document.createElement('div');
            row.className = 'nv-field';

            var lbl = document.createElement('div');
            lbl.className = 'nv-field-label';
            lbl.innerText = 'Attachment:';

            var valEl = document.createElement('div');
            valEl.className = 'nv-field-value';

            var link = document.createElement('a');
            link.href = attachUrl;
            link.target = '_blank';
            link.rel = 'noopener';
            link.download = '';
            link.textContent = 'Download attachment';

            valEl.appendChild(link);
            row.appendChild(lbl);
            row.appendChild(valEl);
            bodyEl.appendChild(row);
          }
        }
        // =======================================================

        document.getElementById('nv-modal-attachments').innerHTML = '';

        var backdrop = document.getElementById('nv-modal-backdrop');
        if (backdrop.parentElement !== document.body) document.body.appendChild(backdrop);
        backdrop.style.display = 'flex';
        backdrop.setAttribute('aria-hidden', 'false');

        console.groupEnd();
      } catch (e) {
        console.error('[Preview] error', e);
        alert('Preview failed. See browser console.');
        console.groupEnd();
      }
    })();
  };

  function hideModal() {
    var backdrop = document.getElementById('nv-modal-backdrop');
    if (!backdrop) return;
    backdrop.style.display = 'none';
    backdrop.setAttribute('aria-hidden', 'true');
    var root = document.getElementById('nv-modal-root');
    if (root && backdrop.parentElement !== root) root.appendChild(backdrop);
  }

  document.getElementById('nv-modal-close').addEventListener('click', hideModal);
  document.addEventListener('click', function(evt){
    var backdrop = document.getElementById('nv-modal-backdrop');
    if (!backdrop) return;
    if (evt.target === backdrop) hideModal();
  });

  document.querySelectorAll('.ev-tab').forEach(function(btn) {
    btn.addEventListener('click', function() {
      document.querySelectorAll('.ev-tab').forEach(function(b){ b.classList.remove('active'); });
      this.classList.add('active');
      renderList(this.getAttribute('data-filter'));
    });
  });

  loadNotifs();
</script>
