<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="org.apache.commons.lang3.StringEscapeUtils" %>
<%@ taglib uri="http://java.sun.com/portlet_2_0" prefix="portlet" %>
<%@ page contentType="text/html; charset=UTF-8" %>
<%
  List<Map<String,String>> rows = (List<Map<String,String>>) request.getAttribute("birthdayRows");
  String error = (String) request.getAttribute("birthdayError");
  // Image / icon URLs
  final String TITLE_ICON_URL   = "/static-images/hire.gif";
  final String BALLOON_ICON_URL = "/documents/d/guest/balloon-icon";
  final String BALLOON_BG_1     = "/documents/d/guest/ballon-1";
  final String BALLOON_BG_2     = "/documents/d/guest/ballon-2";
%>
<portlet:resourceURL var="sendEmailUrl" />
<style>
/* === Card UI styles (namespaced with nhh- to prevent clashes) === */
.nhh-header-standard { position:absolute; top:10px; left:10px; display:flex; align-items:center; gap:0; }
.nhh-header-icon { width:56px; height:56px; flex-shrink:0; border-radius:8px; overflow:hidden; }
.nhh-header-icon img { width:100%; height:100%; object-fit:cover; }
.nhh-header-title {
  font-family:Barlow,system-ui,-apple-system,Segoe UI,Roboto,Helvetica,Arial,sans-serif;
  font-size:18px; font-weight:600; line-height:1.2; color:#111827; text-decoration:none; margin-left:16px;
}
.nhh-card {
  width:388px; height:365px; background:#fff; border-radius:16px; padding:16px;
  box-shadow:0 2px 10px rgba(0,0,0,.06);
  font-family:Barlow,system-ui,-apple-system,Segoe UI,Roboto,Arial; color:#0A2540;
  position:relative; overflow:hidden;
}
.nhh-viewport { position:relative; height:calc(100% - 64px); margin-top:64px; overflow-y:auto; scroll-behavior:auto; }
.nhh-list { display:flex; flex-direction:column; gap:8px; }
/* Month Header Style */
.nhh-month-header {
    font-weight: 700;
    font-size: 13px;
    color: #475569;
    margin: 12px 0 4px 4px;
    text-transform: uppercase;
    letter-spacing: 0.5px;
}
.nhh-item {
  position:relative; display:flex; align-items:center; gap:10px;
  background:#F1F5FB; border-radius:12px; padding:8px 10px;
  min-height:52px; flex:0 0 auto;
  background-size:cover; background-position:center; background-repeat:no-repeat;
}
.nhh-avatar { width:40px; height:40px; border-radius:10px; object-fit:cover; }
.nhh-main { flex:1; min-width:0; }
.nhh-name-noemail { font-weight:600; font-size:14px; line-height:18px; color:#000000; display:inline-block; }
.nhh-sub { font-size:12px; color:#475569; margin-top:2px; }
.nhh-watermark {
  position:absolute; right:10px; bottom:8px; width:16px; height:16px;
  opacity:.25; background:url("<%= BALLOON_ICON_URL %>") center/contain no-repeat;
}
.nhh-emptywrap { height:calc(100% - 64px); margin-top:64px; display:flex; align-items:center; justify-content:center; }
.nhh-empty { background:#F9FBFE; color:#5C728A; border:1px dashed #D7E3F3; border-radius:12px; padding:14px 16px; font-size:12px; text-align:center; }
/* WISH BUTTONS WITH LINEAR GRADIENT */
.nhh-wish-btn, #nhhSendWishBtn {
  background: linear-gradient(-3.79deg, #16B2DE -1.77%, #009ED5 -41.54%, #008ACB -0.31%, #0076BF 34.92%, #0C4DA2 69.37%);
  color: #fff;
  border: none;
  border-radius: 6px;
  font-weight: 600;
  cursor: pointer;
  transition: opacity 0.2s ease;
}
.nhh-wish-btn {
  padding: 6px 10px;
  font-size: 12px;
  white-space: nowrap;
  z-index: 2;
}
#nhhSendWishBtn {
  margin-top: 12px;
  padding: 8px 16px;
  font-size: 14px;
}
.nhh-wish-btn:hover, #nhhSendWishBtn:hover {
  opacity: 0.9;
}
/* ===== MODAL ===== */
.nhh-modal {
  display:none; position:fixed; inset:0; background:rgba(0,0,0,0.4);
  align-items:center; justify-content:center; z-index:9999;
  font-family:Barlow,system-ui,-apple-system,Segoe UI,Roboto,Arial;
}
.nhh-modal-content {
  width:420px; background: rgba(255, 255, 255, 0.4); backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px); border: 1px solid rgba(255, 255, 255, 0.5);
  box-shadow: 0 8px 32px 0 rgba(0, 0, 0, 0.15); border-radius:16px; padding:20px;
  position:relative; max-height:500px; overflow-y:auto;
}
.nhh-modal-close {
  position:absolute; right:16px; top:16px; font-size: 18px; font-weight: bold; cursor:pointer; color: #555;
}
.nhh-modal-close:hover { color: #000; }
#nhhWishModal { background: transparent; }
#nhhWishModal h3 { margin-top: 0; color: #111827; text-shadow: 0 1px 2px rgba(255,255,255,0.8); }
/* Modal Textarea */
#nhhWishMessage {
  width: 100%; height: 100px; padding: 10px; margin-top: 10px; border-radius: 8px;
  border: 1px solid #ccc; background: rgba(255,255,255,0.7);
  font-family: inherit; resize: vertical; box-sizing: border-box;
}
.nhh-viewport::-webkit-scrollbar { width:8px }
.nhh-viewport::-webkit-scrollbar-track { background:#E9F1FB; border-radius:8px }
.nhh-viewport::-webkit-scrollbar-thumb { background:#B8C8E6; border-radius:8px }
@media (prefers-color-scheme: dark){
  .nhh-card { background:#0c0f14; color:#e6eef7 }
  .nhh-item { background:#111827 }
  .nhh-month-header { color: #94A3B8; }
  .nhh-name-noemail { color:#fff; }
}
</style>
<div class="nhh-card" role="region" aria-label="New Hire Hub">
<div class="nhh-header-standard">
<div class="nhh-header-icon">
<img src="<%= TITLE_ICON_URL %>" alt="New Hire icon" />
</div>
<span class="nhh-header-title"><span>New Hire Hub</span></span>
</div>
<% if (error != null) { %>
<div class="nhh-emptywrap">
<div class="nhh-empty">DB error: <%= StringEscapeUtils.escapeHtml4(error) %></div>
</div>
<% } else if (rows == null || rows.isEmpty()) { %>
<div class="nhh-emptywrap">
<div class="nhh-empty">No new hires in the last 30 days.</div>
</div>
<% } else { %>
<div class="nhh-viewport" id="nhhViewport">
<div class="nhh-list" id="nhhList">
<%
                  String currentMonth = "";
                  for (int i = 0; i < rows.size(); i++) {
                      Map<String,String> m = rows.get(i);
                      String name = (m.get("name") == null) ? "" : m.get("name").trim();
                      String avatar = (m.get("avatar") == null || m.get("avatar").isEmpty())
                                          ? "/o/admin-theme/images/user_icon.png" : m.get("avatar");
                      String designation = (m.get("designation") == null) ? "" : m.get("designation").trim();
                      String channel     = (m.get("channel") == null) ? "" : m.get("channel").trim();
                      String email       = (m.get("email") == null) ? "" : m.get("email").trim();
                      String monthYear   = (m.get("monthYear") == null) ? "" : m.get("monthYear").trim();
                      if (name.isEmpty()) continue;
                      if (!monthYear.equals(currentMonth)) {
                          currentMonth = monthYear;
               %>
<div class="nhh-month-header"><%= StringEscapeUtils.escapeHtml4(currentMonth) %></div>
<%
                      }
                      String bg = (i % 2 == 0) ? BALLOON_BG_1 : BALLOON_BG_2;
                      String subtitle = "";
                      if (!designation.isEmpty() && !channel.isEmpty()) {
                          subtitle = designation + " (" + channel + ")";
                      } else if (!designation.isEmpty()) {
                          subtitle = designation;
                      } else if (!channel.isEmpty()) {
                          subtitle = channel;
                      }
                      String safeName = StringEscapeUtils.escapeHtml4(name);
                      String safeEmailAttr = StringEscapeUtils.escapeHtml4(email);
               %>
<div class="nhh-item" style="background-image:url('<%= bg %>');" role="group" aria-label="Welcome for <%= safeName %>">
<img class="nhh-avatar" src="<%= avatar %>" alt="<%= safeName %>">
<div class="nhh-main">
<div>
<span class="nhh-name-noemail"><%= safeName %></span>
</div>
<% if (!subtitle.isEmpty()) { %>
<div class="nhh-sub"><%= StringEscapeUtils.escapeHtml4(subtitle) %></div>
<% } %>
</div>
<% if (email != null && !email.isEmpty()) { %>
<button class="nhh-wish-btn" data-name="<%= safeName %>" data-email="<%= safeEmailAttr %>">Send welcome</button>
<% } %>
<div class="nhh-watermark" aria-hidden="true"></div>
</div>
<% } %>
</div>
</div>
<% } %>
</div>
<div id="nhhWishModal" class="nhh-modal">
<div class="nhh-modal-content">
<span id="nhhWishClose" class="nhh-modal-close">✕</span>
<h3>Send a welcome note 🎉</h3>
<input type="hidden" id="nhhWishToEmail">
<input type="hidden" id="nhhWishToName">
<textarea id="nhhWishMessage" placeholder="Write welcome wishes..."></textarea>
<button id="nhhSendWishBtn">Send a wish</button>
<div id="nhhWishStatus" style="margin-top: 10px; font-weight: 600; font-size: 14px;"></div>
</div>
</div>
<script type="text/javascript">
(function(){
 var isHovered = false;
 var isModalActive = false;
 var viewport = document.getElementById('nhhViewport');
 var currentScrollPos = 0;
 var sendUrl = '<%= sendEmailUrl %>';
 // --- MODAL TRIGGER ---
 document.querySelectorAll('.nhh-wish-btn').forEach(function(btn) {
     btn.onclick = function(e) {
         e.stopPropagation();
         document.getElementById('nhhWishToEmail').value = btn.dataset.email;
         document.getElementById('nhhWishToName').value = btn.dataset.name;
         document.getElementById('nhhWishModal').style.display = 'flex';
         document.getElementById('nhhWishMessage').value = '';
         document.getElementById('nhhWishStatus').innerHTML = '';
         isModalActive = true;
     };
 });
 // --- MODAL CLOSE ---
 var closeBtn = document.getElementById('nhhWishClose');
 if(closeBtn) {
     closeBtn.onclick = function() {
         document.getElementById('nhhWishModal').style.display = 'none';
         isModalActive = false;
     };
 }
 // --- OUTSIDE CLICK CLOSE ---
 window.onclick = function(e) {
     if(e.target.id === "nhhWishModal") {
         document.getElementById('nhhWishModal').style.display = 'none';
         isModalActive = false;
     }
 };
 // --- AJAX FETCH LOGIC FOR SEND BUTTON ---
 var sendBtn = document.getElementById('nhhSendWishBtn');
 if(sendBtn) {
     sendBtn.onclick = function() {
         var email = document.getElementById('nhhWishToEmail').value;
         var name = document.getElementById('nhhWishToName').value;
         var message = document.getElementById('nhhWishMessage').value;
         var statusDiv = document.getElementById('nhhWishStatus');
         if (!message.trim()) {
             statusDiv.innerHTML = "<span style='color:red;'>Please type a message first.</span>";
             return;
         }
         statusDiv.innerHTML = "<span style='color:#0076BF;'>Sending...</span>";
         var data = {};
         data['<portlet:namespace/>to'] = email;
         data['<portlet:namespace/>name'] = name;
         data['<portlet:namespace/>message'] = message;
         var fetchImpl = (window.Liferay && Liferay.Util && Liferay.Util.fetch) ? Liferay.Util.fetch : fetch;
         fetchImpl(sendUrl, {
             method: 'POST',
             cache: 'no-store',
             headers: {
                 'Content-Type': 'application/x-www-form-urlencoded'
             },
             body: new URLSearchParams(data)
         })
         .then(function(response) {
             if(response.ok) {
                 statusDiv.innerHTML = "<span style='color:green;'>Sent successfully! ✔️</span>";
                 setTimeout(function() {
                     document.getElementById('nhhWishModal').style.display = 'none';
                     isModalActive = false;
                     document.getElementById('nhhWishMessage').value = '';
                     statusDiv.innerHTML = '';
                 }, 2000);
             } else {
                 throw new Error('Server error');
             }
         })
         .catch(function(error) {
             statusDiv.innerHTML = "<span style='color:red;'>Failed to send. Please try again.</span>";
             console.error("Email send error: ", error);
         });
     };
 }
 // --- CONTINUOUS SMOOTH SCROLL LOGIC ---
 if (viewport) {
     viewport.addEventListener('mouseenter', function(){ isHovered = true; });
     viewport.addEventListener('mouseleave', function(){ isHovered = false; });
     var scrollSpeed = 0.4;
     function smoothScrollLoop() {
         if (!isHovered && !isModalActive) {
             var maxScroll = viewport.scrollHeight - viewport.clientHeight;
             if (maxScroll > 0) {
                 currentScrollPos += scrollSpeed;
                 if (currentScrollPos >= maxScroll) {
                     currentScrollPos = 0;
                 }
                 viewport.scrollTop = currentScrollPos;
             }
         } else {
             currentScrollPos = viewport.scrollTop;
         }
         window.requestAnimationFrame(smoothScrollLoop);
     }
     window.requestAnimationFrame(smoothScrollLoop);
 }
})();
</script>