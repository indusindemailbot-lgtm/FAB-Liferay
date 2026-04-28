<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="org.apache.commons.lang3.StringEscapeUtils" %>
<%@ taglib uri="http://java.sun.com/portlet_2_0" prefix="portlet" %>
<%@ page contentType="text/html; charset=UTF-8" %>
<%

List<Map<String,String>> birthdayRows = (List<Map<String,String>>) request.getAttribute("birthdayRows");

List<Map<String,String>> anniversaryRows = (List<Map<String,String>>) request.getAttribute("anniversaryRows");

List<Map<String,String>> upcomingBirthdayRows = (List<Map<String,String>>) request.getAttribute("upcomingBirthdayRows");

List<Map<String,String>> upcomingAnniversaryRows = (List<Map<String,String>>) request.getAttribute("upcomingAnniversaryRows");

String error = (String) request.getAttribute("birthdayError");

final String TITLE_ICON_URL = "/static-images/cake.gif";

final String BALLOON_BG_1 = "/documents/d/guest/ballon-1";

final String BALLOON_BG_2 = "/documents/d/guest/ballon-2";

%>
<portlet:resourceURL var="sendEmailUrl" />
<style>

.widget-header-standard{ position:absolute; top:10px; left:10px; display:flex; align-items:center; }

.widget-header-icon{ width:56px; height:56px; border-radius:8px; overflow:hidden; }

.widget-header-icon img{ width:100%; height:100%; object-fit:cover; }

.widget-header-title{

    font-family:Barlow,system-ui,-apple-system;

    font-size:18px; font-weight:600;

    margin-left:16px; display:flex; gap:18px;

}

.bdp-tab{ cursor:pointer; }

.bdp-tab.active{ color:#0c4da2; border-bottom:2px solid #97262a; }

.bdp-upcoming-btn{

    position:absolute; right:16px; top:55px;

    background:none; border:none; color:#0c4da2;

    cursor:pointer;

}

.bdp-card{

    width:388px; height:365px;

    background:#fff; border-radius:16px;

    padding:16px; position:relative;

}

.bdp-viewport{

    height:calc(100% - 64px);

    margin-top:64px;

    overflow-y:auto;

}

.bdp-section{ display:none; }

.bdp-section.active{ display:block; }

.bdp-list{ display:flex; flex-direction:column; gap:8px; }

/* ITEM STYLES */

.bdp-item{

    display:flex; gap:10px; align-items: center;

    background:#F1F5FB;

    border-radius:12px;

    padding:8px 12px;

    background-size:cover;

    background-position:center;

    background-repeat:no-repeat;

}

.bdp-info { flex: 1; }

.bdp-avatar{ width:40px; height:40px; border-radius:10px; }

.bdp-name{ font-weight:600; font-size: 14px; }

.bdp-sub{ font-size:12px; color: #475569; font-weight:500;}

.bdp-date-heading{

    margin:12px 0 6px;

    font-weight:600;

    color:#97262a;

}

/* WISH BUTTON */

.bdp-wish-btn {

    background: linear-gradient(-3.79deg, #16B2DE -1.77%, #009ED5 -41.54%, #008ACB -0.31%, #0076BF 34.92%, #0C4DA2 69.37%);

    color: #fff;

    border: none;

    border-radius: 6px;

    padding: 6px 10px;

    font-size: 12px;

    font-weight:500;

    cursor: pointer;

    white-space: nowrap;

}

.bdp-wish-btn:hover {

    background-color: #7a1e22;

}

/* ===== GREETING GALLERY ===== */

.bdp-greeting-gallery {

    display: flex;

    overflow-x: auto;

    gap: 12px;

    padding-bottom: 12px;

    padding-top: 12px;

    margin-top: 15px;

    scrollbar-width: thin;

    scrollbar-color: rgba(255, 255, 255, 0.6) transparent;

}

.bdp-greeting-gallery::-webkit-scrollbar {

    height: 6px;

}

.bdp-greeting-gallery::-webkit-scrollbar-thumb {

    background: rgba(255, 255, 255, 0.6);

    border-radius: 4px;

}

.bdp-greeting-img {

    width: 120px;

    height: 110px;

    object-fit: cover;

    border-radius: 8px;

    cursor: pointer;

    border: 2px solid transparent;

    transition: transform 0.3s cubic-bezier(0.25, 0.8, 0.25, 1), border-color 0.2s ease;

    flex-shrink: 0;

}

.bdp-greeting-img:hover {

    transform: scale(1.05);

}

.bdp-greeting-img.selected {

    border-color: #0c4da2;

    transform: scale(1.05);

    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);

}

/* ===== MODAL ===== */

.bdp-modal{

    display:none;

    position:fixed;

    inset:0;

    background:rgba(0,0,0,0.4);

    align-items:center;

    justify-content:center;

    z-index:9999;

}

.bdp-modal-content{

    width:420px;

    background:#fff;

    border-radius:16px;

    padding:20px;

    position:relative;

    max-height:500px;

    overflow-y:auto;

}

.bdp-modal-close{

    position:absolute;

    right:16px;

    top:16px;

    font-size: 18px;

    font-weight: bold;

    cursor:pointer;

    color: #555;

}

.bdp-modal-close:hover {

    color: #000;

}

/* ===== MODAL TABS ===== */

.bdp-modal-tabs{

    display:flex;

    gap:20px;

    margin-bottom:10px;

}

.bdp-modal-tab{

    cursor:pointer;

    font-weight:600;

}

.bdp-modal-tab.active{

    color:#97262a;

    border-bottom:2px solid #97262a;

}

.bdp-modal-section{ display:none; }

.bdp-modal-section.active{ display:block; }

/* WISH MODAL GLASSMORPHISM overrides */

#bdpWishModal {

    background: transparent; 

}

#bdpWishModal .bdp-modal-content {

    background: rgba(255, 255, 255, 0.4);

    backdrop-filter: blur(12px);

    -webkit-backdrop-filter: blur(12px);

    border: 1px solid rgba(255, 255, 255, 0.5);

    box-shadow: 0 8px 32px 0 rgba(0, 0, 0, 0.15);

}

#bdpWishModal h3 {

    text-shadow: 0 1px 2px rgba(255,255,255,0.8);

}
</style>
<div class="bdp-root-wrapper" data-send-url="<%= sendEmailUrl %>">
<div class="bdp-card">
<div class="widget-header-standard">
<div class="widget-header-icon">
<img src="<%= TITLE_ICON_URL %>" />
</div>
<div class="widget-header-title">
<span class="bdp-tab active" data-tab="birthday">Birthday Today</span>
<span class="bdp-tab" data-tab="anniversary">Work Anniversary</span>
</div>
</div>
<button class="bdp-upcoming-btn">View Upcoming →</button>
<div class="bdp-viewport">
<div id="birthdaySection" class="bdp-section active">
<div class="bdp-list">
<%

                     if (birthdayRows != null)

                       for (int i = 0; i < birthdayRows.size(); i++) {

                         Map<String,String> m = birthdayRows.get(i);

                         String bg = (i % 2 == 0) ? BALLOON_BG_1 : BALLOON_BG_2;

                   %>
<div class="bdp-item" style="background-image:url('<%= bg %>');">
<img class="bdp-avatar" src="<%= m.get("avatar") %>">
<div class="bdp-info">
<div class="bdp-name"><%= m.get("name") %></div>
<div class="bdp-sub"><%= m.get("designation") %> - <%= m.get("channel") %></div>
</div>
<button class="bdp-wish-btn" data-name="<%= m.get("name") %>" data-email="<%= m.get("email") %>" data-type="birthday">Send a wish</button>
</div>
<% } %>
</div>
</div>
<div id="anniversarySection" class="bdp-section">
<div class="bdp-list">
<%

                     if (anniversaryRows != null)

                       for (int i = 0; i < anniversaryRows.size(); i++) {

                         Map<String,String> m = anniversaryRows.get(i);

                         String bg = (i % 2 == 0) ? BALLOON_BG_1 : BALLOON_BG_2;

                   %>
<div class="bdp-item" style="background-image:url('<%= bg %>');">
<img class="bdp-avatar" src="<%= m.get("avatar") %>">
<div class="bdp-info">
<div class="bdp-name"><%= m.get("name") %></div>
<div class="bdp-sub">
<%= m.get("designation") %> - <%= m.get("channel") %> - 🎉 <%= m.get("years") %> Years
</div>
</div>
<button class="bdp-wish-btn" data-name="<%= m.get("name") %>" data-email="<%= m.get("email") %>" data-type="anniversary">Send a wish</button>
</div>
<% } %>
</div>
</div>
</div>
</div>
<div id="bdpUpcomingModal" class="bdp-modal">
<div class="bdp-modal-content">
<span class="bdp-modal-close">✕</span>
<div class="bdp-modal-tabs">
<span class="bdp-modal-tab active" data-modal-tab="birthday">Birthdays</span>
<span class="bdp-modal-tab" data-modal-tab="anniversary">Anniversaries</span>
</div>
<div id="modalBirthdaySection" class="bdp-modal-section active">
<%

                   if (upcomingBirthdayRows != null) {

                     String currentDate = "";

                     int i = 0;

                     for (Map<String,String> m : upcomingBirthdayRows) {

                       String eventDate = m.get("eventDate");

                       if (!eventDate.equals(currentDate)) {

                         currentDate = eventDate;

                 %>
<div class="bdp-date-heading"><%= eventDate %></div>
<%    }

                       String bg = (i % 2 == 0) ? BALLOON_BG_1 : BALLOON_BG_2;

                 %>
<div class="bdp-item" style="background-image:url('<%= bg %>');">
<img class="bdp-avatar" src="<%= m.get("avatar") %>">
<div class="bdp-info">
<div class="bdp-name"><%= m.get("name") %></div>
<div class="bdp-sub"><%= m.get("designation") %> - <%= m.get("channel") %></div>
</div>
</div>
<% i++; } } %>
</div>
<div id="modalAnniversarySection" class="bdp-modal-section">
<%

                   if (upcomingAnniversaryRows != null) {

                     String currentDate = "";

                     int i = 0;

                     for (Map<String,String> m : upcomingAnniversaryRows) {

                       String eventDate = m.get("eventDate");

                       if (!eventDate.equals(currentDate)) {

                         currentDate = eventDate;

                 %>
<div class="bdp-date-heading"><%= eventDate %></div>
<%    }

                       String bg = (i % 2 == 0) ? BALLOON_BG_1 : BALLOON_BG_2;

                 %>
<div class="bdp-item" style="background-image:url('<%= bg %>');">
<img class="bdp-avatar" src="<%= m.get("avatar") %>">
<div class="bdp-info">
<div class="bdp-name"><%= m.get("name") %></div>
<div class="bdp-sub">
<%= m.get("designation") %> - <%= m.get("channel") %> - 🎉 <%= m.get("years") %> Years
</div>
</div>
</div>
<% i++; } } %>
</div>
</div>
</div>
<div id="bdpWishModal" class="bdp-modal">
<div class="bdp-modal-content">
<span class="bdp-modal-close">✕</span>
<h3 class="bdp-wish-modal-title">Send a Wish 🎉</h3>
<input type="hidden" class="bdp-wish-to-email">
<input type="hidden" class="bdp-wish-to-name">
<input type="hidden" class="bdp-wish-image-url">
<div class="bdp-greeting-gallery"></div>
<textarea class="bdp-wish-message" placeholder="Write your message here (optional)..." style="width:100%;height:100px; padding: 10px; margin-top: 10px; border-radius: 8px; border: 1px solid #ccc; background: rgba(255,255,255,0.7);"></textarea>
<button class="bdp-send-wish-action" style="margin-top: 12px; padding: 8px 16px;font-weight:500; background: linear-gradient(-3.79deg, #16B2DE -1.77%, #009ED5 -41.54%, #008ACB -0.31%, #0076BF 34.92%, #0C4DA2 69.37%); color: white; border: none; border-radius: 6px; cursor: pointer;">Send Wish</button>
<div class="bdp-wish-status" style="margin-top: 10px; font-weight: 600; font-size: 14px;"></div>
</div>
</div>
</div>
<script>

// ✅ This block guarantees initialization survives Liferay SPA transitions

if (!window.__bdpAppInitialized) {

    window.__bdpAppInitialized = true;

    window.__bdpModalActive = false;

    window.__bdpHovered = false;

    window.__bdpScrollPos = 0;

    const birthdayImages = [

        '/documents/d/guest/happy-birthday-1',

        '/documents/d/guest/happy-birthday-2'

    ];

    const anniversaryImages = [

        '/documents/d/guest/happy-anniversary-1',

        '/documents/d/guest/happy-anniversary-2',

        '/documents/d/guest/happy-anniversary-3'

    ];

    // ✅ GLOBAL EVENT LISTENER (Ignores DOM resets)

    document.addEventListener('click', function(e) {

        var root = e.target.closest('.bdp-root-wrapper');

        if (!root) return; // Ignore clicks outside the portlet

        // 1. Image Selection

        var imgTarget = e.target.closest('.bdp-greeting-img');

        if (imgTarget) {

            root.querySelectorAll('.bdp-greeting-img').forEach(img => img.classList.remove('selected'));

            imgTarget.classList.add('selected');

            root.querySelector('.bdp-wish-image-url').value = imgTarget.getAttribute('src');

            return;

        }

        // 2. Main Tabs

        var tabTarget = e.target.closest('.bdp-tab');

        if (tabTarget) {

            root.querySelectorAll('.bdp-tab').forEach(t => t.classList.remove('active'));

            root.querySelectorAll('.bdp-section').forEach(s => s.classList.remove('active'));

            tabTarget.classList.add('active');

            root.querySelector('#' + tabTarget.dataset.tab + 'Section').classList.add('active');

            window.__bdpScrollPos = 0;

            return;

        }

        // 3. View Upcoming Button

        var upcomingBtn = e.target.closest('.bdp-upcoming-btn');

        if (upcomingBtn) {

            root.querySelector('#bdpUpcomingModal').style.display = 'flex';

            window.__bdpModalActive = true;

            return;

        }

        // 4. Modal Tabs

        var modalTab = e.target.closest('.bdp-modal-tab');

        if (modalTab) {

            root.querySelectorAll('.bdp-modal-tab').forEach(t => t.classList.remove('active'));

            root.querySelectorAll('.bdp-modal-section').forEach(s => s.classList.remove('active'));

            modalTab.classList.add('active');

            const id = "modal" + modalTab.dataset.modalTab.charAt(0).toUpperCase() + modalTab.dataset.modalTab.slice(1) + "Section";

            root.querySelector('#' + id).classList.add('active');

            return;

        }

        // 5. Open "Send a Wish" Modal

        var wishBtn = e.target.closest('.bdp-wish-btn');

        if (wishBtn) {

            e.stopPropagation();

            root.querySelector('.bdp-wish-to-email').value = wishBtn.dataset.email;

            root.querySelector('.bdp-wish-to-name').value = wishBtn.dataset.name;

            root.querySelector('.bdp-wish-image-url').value = '';

            root.querySelector('.bdp-wish-message').value = '';

            root.querySelector('.bdp-wish-status').innerHTML = '';

            const isAnniversary = wishBtn.dataset.type === 'anniversary';

            root.querySelector('.bdp-wish-modal-title').innerText = isAnniversary ? 'Send an Anniversary Wish 🎊' : 'Send a Birthday Wish 🎉';

            const gallery = root.querySelector('.bdp-greeting-gallery');

            gallery.innerHTML = ''; 

            const imagesToLoad = isAnniversary ? anniversaryImages : birthdayImages;

            imagesToLoad.forEach(src => {

                const img = document.createElement('img');

                img.src = src;

                img.className = 'bdp-greeting-img';

                gallery.appendChild(img);

            });

            root.querySelector('#bdpWishModal').style.display = 'flex';

            window.__bdpModalActive = true;

            return;

        }

        // 6. Send the Wish (AJAX Call)

        var sendActionBtn = e.target.closest('.bdp-send-wish-action');

        if (sendActionBtn) {

            var email = root.querySelector('.bdp-wish-to-email').value;

            var name = root.querySelector('.bdp-wish-to-name').value;

            var message = root.querySelector('.bdp-wish-message').value;

            var imageUrl = root.querySelector('.bdp-wish-image-url').value;

            var statusDiv = root.querySelector('.bdp-wish-status');

            // ✅ Fetch fresh active URL to bypass stale Liferay tokens

            var activeUrl = root.getAttribute('data-send-url');

            if (!message.trim() && !imageUrl) {

                statusDiv.innerHTML = "<span style='color:red;'>Please type a message or select an image.</span>";

                return;

            }

            statusDiv.innerHTML = "<span style='color:#97262a;'>Sending wish...</span>";

            var formData = new FormData();

            formData.append('<portlet:namespace/>email', email);

            formData.append('<portlet:namespace/>name', name);

            formData.append('<portlet:namespace/>message', message);

            formData.append('<portlet:namespace/>imageUrl', imageUrl);

            fetch(activeUrl, {

                method: 'POST',

                body: formData

            })

            .then(response => {

                if(response.ok) {

                    statusDiv.innerHTML = "<span style='color:green;'>Wish sent successfully! 🎉</span>";

                    setTimeout(() => {

                        root.querySelector('#bdpWishModal').style.display = 'none';

                        window.__bdpModalActive = false;

                    }, 2000);

                } else {

                    throw new Error('Server error');

                }

            })

            .catch(error => {

                statusDiv.innerHTML = "<span style='color:red;'>Failed to send wish. Please try again.</span>";

            });

            return;

        }

        // 7. Close Modals (Button)

        var closeBtn = e.target.closest('.bdp-modal-close');

        if (closeBtn) {

            root.querySelectorAll('.bdp-modal').forEach(m => m.style.display = 'none');

            window.__bdpModalActive = false;

            return;

        }

        // 8. Close Modals (Click Outside)

        if (e.target.classList.contains('bdp-modal')) {

            e.target.style.display = 'none';

            window.__bdpModalActive = false;

            return;

        }

    }); // End global click listener

    // ✅ Mouse tracking for scrolling (Also global)

    document.addEventListener('mouseover', function(e) {

        if (e.target && e.target.closest && e.target.closest('.bdp-viewport')) {

            window.__bdpHovered = true;

        }

    });

    document.addEventListener('mouseout', function(e) {

        if (e.target && e.target.closest && e.target.closest('.bdp-viewport')) {

            window.__bdpHovered = false;

        }

    });

    // ✅ Active continuous scroll loop checking the live DOM

    function smoothScrollLoop() {

        var viewports = document.querySelectorAll('.bdp-root-wrapper .bdp-viewport');

        viewports.forEach(function(vp) {

            if (!window.__bdpHovered && !window.__bdpModalActive) {

                var maxScroll = vp.scrollHeight - vp.clientHeight;

                if (maxScroll > 0) {

                    window.__bdpScrollPos += 0.4;

                    if (window.__bdpScrollPos >= maxScroll) {

                        window.__bdpScrollPos = 0;

                    }

                    vp.scrollTop = window.__bdpScrollPos;

                }

            } else {

                window.__bdpScrollPos = vp.scrollTop;

            }

        });

        window.requestAnimationFrame(smoothScrollLoop);

    }

    window.requestAnimationFrame(smoothScrollLoop);

}
</script>
 