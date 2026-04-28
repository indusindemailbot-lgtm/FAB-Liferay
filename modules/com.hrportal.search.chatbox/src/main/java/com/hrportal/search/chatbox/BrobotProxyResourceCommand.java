package com.hrportal.search.chatbox;

import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCResourceCommand;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.PortalUtil;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.portlet.ResourceRequest;
import javax.portlet.ResourceResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.osgi.service.component.annotations.Component;

@Component(
    property = {
        "javax.portlet.name=com_liferay_asset_publisher_web_portlet_AssetPublisherPortlet",
        "mvc.command.name=/brobot/chat"
    },
    service = MVCResourceCommand.class
)
public class BrobotProxyResourceCommand implements MVCResourceCommand {

    private static final String LOGIN_URL = "https://genai.brobotinsurance.com/ragsearch/api/login";
    private static final String QUERY_URL = "https://genai.brobotinsurance.com/ragsearch/api/query";

    private static final String LOGIN_USERNAME = "admin";
    private static final String LOGIN_PASSWORD = "admin123";

    private static final String TOPIC_ID = "ab29b5ac-2bf3-4de8-89ab-875a5f85ced7";

    @Override
    public boolean serveResource(ResourceRequest resourceRequest, ResourceResponse resourceResponse) {
        System.out.println(">>> START: BrobotProxyResourceCommand received resource request.");
        HttpServletResponse httpResponse = null;

        try {
            httpResponse = PortalUtil.getHttpServletResponse(resourceResponse);
            httpResponse.setCharacterEncoding(StandardCharsets.UTF_8.name());
            httpResponse.setContentType("application/json");

            String userQuery = ParamUtil.getString(resourceRequest, "query");

            if (userQuery == null || userQuery.trim().isEmpty()) {
                try {
                    HttpServletRequest httpReq = PortalUtil.getHttpServletRequest(resourceRequest);
                    String body = new BufferedReader(new InputStreamReader(httpReq.getInputStream(), StandardCharsets.UTF_8))
                            .lines()
                            .collect(Collectors.joining("\n"));

                    if (body != null && !body.trim().isEmpty()) {
                        try {
                            JSONObject parsed = JSONFactoryUtil.createJSONObject(body);
                            if (parsed.has("query")) {
                                userQuery = parsed.getString("query");
                            }
                        } catch (Exception je) {
                            try {
                                String decoded = java.net.URLDecoder.decode(body, StandardCharsets.UTF_8.name());
                                int idx = decoded.indexOf("query=");
                                if (idx != -1) {
                                    String after = decoded.substring(idx + "query=".length());
                                    int amp = after.indexOf('&');
                                    if (amp != -1) after = after.substring(0, amp);
                                    userQuery = after;
                                } else {
                                    userQuery = decoded.trim();
                                }
                            } catch (Exception ue) {
                                // ignore
                            }
                        }
                    }
                } catch (Exception e) {
                    System.out.println(">>> DEBUG: Could not read raw request body: " + e.getMessage());
                }
            }

            if (userQuery == null || userQuery.trim().isEmpty()) {
                JSONObject emptyJson = JSONFactoryUtil.createJSONObject();
                emptyJson.put("answer", "");
                emptyJson.put("sources", JSONFactoryUtil.createJSONArray());
                byte[] bytes = emptyJson.toString().getBytes(StandardCharsets.UTF_8);

                httpResponse.setStatus(HttpServletResponse.SC_OK);
                httpResponse.setContentLength(bytes.length);
                try (OutputStream out = httpResponse.getOutputStream()) {
                    out.write(bytes);
                    out.flush();
                }

                System.out.println(">>> WARN: Query empty -> returned minimal JSON to avoid frontend parse error.");
                return true;
            }

            System.out.println(">>> INFO: Received query: " + userQuery);

            String cookieHeader = performLoginAndGetCookieHeader();

            JSONObject jsonPayload = JSONFactoryUtil.createJSONObject();
            jsonPayload.put("query", userQuery);
            jsonPayload.put("k", 5);
            jsonPayload.put("topic_ids", JSONFactoryUtil.createJSONArray().put(TOPIC_ID));
            String payloadString = jsonPayload.toString();
            System.out.println(">>> DEBUG: Query payload: " + payloadString);

            URL url = new URL(QUERY_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Accept", "application/json");
            if (cookieHeader != null && !cookieHeader.isEmpty()) {
                conn.setRequestProperty("Cookie", cookieHeader);
                System.out.println(">>> DEBUG: Sending Cookie header to query: " + cookieHeader);
            }
            conn.setRequestProperty("User-Agent", "BrobotProxy/1.0");
            conn.setDoOutput(true);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(30000);

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = payloadString.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
                os.flush();
            }

            int status = conn.getResponseCode();
            System.out.println(">>> INFO: Received HTTP Status from Brobot API (query): " + status);

            InputStream inputStream = (status >= 200 && status < 300) ? conn.getInputStream() : conn.getErrorStream();
            String responseBody = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))
                    .lines()
                    .collect(Collectors.joining("\n"));

            if (responseBody == null) responseBody = "";

            // 6) If downstream returned empty body, return a minimal JSON
            if (responseBody.trim().isEmpty()) {
                JSONObject emptyDownstream = JSONFactoryUtil.createJSONObject();
                emptyDownstream.put("answer", "");
                emptyDownstream.put("sources", JSONFactoryUtil.createJSONArray());

                byte[] bytes = emptyDownstream.toString().getBytes(StandardCharsets.UTF_8);
                httpResponse.setStatus(HttpServletResponse.SC_OK);
                httpResponse.setContentLength(bytes.length);
                try (OutputStream out = httpResponse.getOutputStream()) {
                    out.write(bytes);
                    out.flush();
                }

                System.out.println(">>> WARN: Downstream response empty -> returned minimal JSON.");
                return true;
            }

            // 7) Forward downstream body and status to client
            byte[] outBytes = responseBody.getBytes(StandardCharsets.UTF_8);
            httpResponse.setStatus(status);
            httpResponse.setContentLength(outBytes.length);

            try (OutputStream out = httpResponse.getOutputStream()) {
                out.write(outBytes);
                out.flush();
            }

            System.out.println(">>> END: BrobotProxyResourceCommand finished successfully.");
            return true;

        } catch (Exception e) {
            System.out.println(">>> FATAL ERROR in Brobot Proxy while serving resource.");
            e.printStackTrace();

            try {
                if (httpResponse == null) {
                    httpResponse = PortalUtil.getHttpServletResponse(resourceResponse);
                }
                JSONObject err = JSONFactoryUtil.createJSONObject();
                err.put("error", "Internal Server Error");
                err.put("message", e.getMessage() == null ? "unknown" : e.getMessage());

                byte[] bytes = err.toString().getBytes(StandardCharsets.UTF_8);
                httpResponse.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                httpResponse.setContentType("application/json");
                httpResponse.setCharacterEncoding(StandardCharsets.UTF_8.name());
                httpResponse.setContentLength(bytes.length);

                try (OutputStream out = httpResponse.getOutputStream()) {
                    out.write(bytes);
                    out.flush();
                }
            } catch (Exception inner) {
                inner.printStackTrace();
            }

            return true;
        }
    }

    /**
     * Performs login to downstream login endpoint, collects Set-Cookie headers and
     * returns a combined "cookie" header value suitable for subsequent requests.
     *
     * If login fails, this method returns null (we'll still attempt the query, but
     * you can change that behavior to abort).
     */
    private String performLoginAndGetCookieHeader() {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(LOGIN_URL);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "BrobotProxy/1.0");
            conn.setDoOutput(true);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(15000);

           
            JSONObject loginJson = JSONFactoryUtil.createJSONObject();
            loginJson.put("username", LOGIN_USERNAME);
            loginJson.put("password", LOGIN_PASSWORD);
            String payload = loginJson.toString();

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = payload.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
                os.flush();
            }

            int status = conn.getResponseCode();
            System.out.println(">>> INFO: Login HTTP status: " + status);

            // Read response body (for debugging or role checks)
            InputStream in = (status >= 200 && status < 300) ? conn.getInputStream() : conn.getErrorStream();
            String body = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                    .lines()
                    .collect(Collectors.joining("\n"));
            System.out.println(">>> DEBUG: Login response body: " + (body == null ? "" : body));

            // Collect Set-Cookie headers (may be multiple)
            Map<String, List<String>> headerFields = conn.getHeaderFields();
            List<String> setCookieList = headerFields.get("Set-Cookie");
            if (setCookieList == null) {
                // Some servers use lowercase header keys or other variations
                for (Map.Entry<String, List<String>> e : headerFields.entrySet()) {
                    if (e.getKey() != null && e.getKey().equalsIgnoreCase("Set-Cookie")) {
                        setCookieList = e.getValue();
                        break;
                    }
                }
            }

            if (setCookieList == null || setCookieList.isEmpty()) {
                System.out.println(">>> WARN: No Set-Cookie headers found on login response.");
                return null;
            }

            String cookieHeader = setCookieList.stream()
                    .map(s -> {
                        // Each Set-Cookie can be like: "JSESSIONID=abc; Path=/; HttpOnly; Secure"
                        int idx = s.indexOf(';');
                        return (idx == -1) ? s : s.substring(0, idx);
                    })
                    .collect(Collectors.joining("; "));

            System.out.println(">>> DEBUG: Assembled Cookie header from login: " + cookieHeader);
            return cookieHeader;

        } catch (Exception e) {
            System.out.println(">>> ERROR during login: " + e.getMessage());
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}
