
package com.mycompany.auth.custom;
import static com.mycompany.auth.constants.CustomApiAuthenticatorConstants.API_BASE_URL;
import static com.mycompany.auth.constants.CustomApiAuthenticatorConstants.DB_PASSWORD;
import static com.mycompany.auth.constants.CustomApiAuthenticatorConstants.DB_URL;
import static com.mycompany.auth.constants.CustomApiAuthenticatorConstants.DB_USER;
import static com.mycompany.auth.constants.CustomApiAuthenticatorConstants.DEFAULT_USER_PASSWORD;
import static com.mycompany.auth.constants.CustomApiAuthenticatorConstants.FETCH_USER_DETAILS_QUERY;
import com.liferay.portal.kernel.exception.NoSuchUserException;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.UserConstants;
import com.liferay.portal.kernel.security.auth.AuthException;
import com.liferay.portal.kernel.security.auth.Authenticator;
import com.liferay.portal.kernel.service.GroupLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.PortalClassLoaderUtil;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Base64;
import java.util.Map;
import java.util.Random;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import com.liferay.expando.kernel.service.ExpandoValueLocalService;

@Component(
		immediate = true,
		property = {
				
				"service.ranking:Integer=0"
		},
		service = Authenticator.class
)

public class CustomApiAuthenticator implements Authenticator {

	private static final Log _log = LogFactoryUtil.getLog(CustomApiAuthenticator.class);

	@Reference
	private ExpandoValueLocalService _expandoValueLocalService;
	@Reference
	private GroupLocalService _groupLocalService;
	@Reference
	private RoleLocalService _roleLocalService;
	@Reference
	private UserLocalService _userLocalService;

	@Override
	public int authenticateByEmailAddress(
			long companyId, String emailAddress, String password,
			Map<String, String[]> headerMap, Map<String, String[]> parameterMap) throws AuthException {
		return Authenticator.FAILURE;
	}

	@Override
	public int authenticateByUserId(
			long companyId, long liferayUserId, String password,
			Map<String, String[]> headerMap, Map<String, String[]> parameterMap) throws AuthException {
		return Authenticator.FAILURE;
	}

	// ---------- Provisioning Logic ----------

	private void provisionLiferayUser(long companyId, String screenName) throws PortalException {
		_log.info("[PROVISION] Begin for screenName=" + screenName);
		String firstName = "";
		String middleName = "";
		String lastName = "";
		String email = "";
		String jobTitle = "";
		String department = "";
		String band = "";
		String grade = "";
		boolean male = true;
		int bMonth = 0, bDay = 1, bYear = 1970; // Default birthday
		try {
			ClassLoader portalCL = PortalClassLoaderUtil.getClassLoader();
			Class.forName("com.mysql.cj.jdbc.Driver", true, portalCL);
			try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
					PreparedStatement ps = conn.prepareStatement(FETCH_USER_DETAILS_QUERY)) {
				ps.setString(1, screenName);
				try (ResultSet rs = ps.executeQuery()) {
					if (!rs.next()) {
						_log.warn("[PROVISION] No DB record for Employee_Code=" + screenName);
						throw new PortalException("No user found in external DB for screenName=" + screenName);
					}
					// Map fields from your database
					firstName = safe(rs.getString("First_Name"));
					middleName = safe(rs.getString("Middle_Name"));
					lastName = safe(rs.getString("Last_Name"));
					email = safe(rs.getString("EMail"));
					jobTitle = safe(rs.getString("Employee_Designation"));
					department = safe(rs.getString("Employee_Department"));
					grade = safe(rs.getString("grade"));
					band = safe(rs.getString("band"));

					String g = safe(rs.getString("Gendor")).toUpperCase();
					if (!g.isEmpty()) {
						male = g.startsWith("M");
					}
					// --- Birthday Processing Logic ---
					Object dobObj = rs.getObject("Date_of_Birth");
					_log.debug("[PROVISION] Raw Date_of_Birth object from DB: " + dobObj); // Debugging line
					LocalDate dob = toLocalDate(dobObj);
					if (dob == null) {
						// Fallback for string-based dates
						dob = parseDobFallback(safe(rs.getString("Date_of_Birth")));
					}
					if (dob != null) {
						bYear = dob.getYear();
						bMonth = dob.getMonthValue() - 1; // Liferay month is 0-based
						bDay = dob.getDayOfMonth();
						_log.info("[PROVISION] Parsed birthday as: " + bYear + "-" + (bMonth + 1) + "-" + bDay);
					} else {
						_log.warn("[PROVISION] Could not parse Date_of_Birth. Using default birthday.");
					}
				}
			}
		} catch (Exception e) {
			_log.error("[PROVISION] DB error for screenName=" + screenName, e);
			throw new PortalException("DB connection/query failed", e);
		}
		Group defaultSite = _groupLocalService.getCompanyGroup(companyId);
		long[] groupIds = { defaultSite.getGroupId() };
		ServiceContext serviceContext = new ServiceContext();
		serviceContext.setWorkflowAction(WorkflowConstants.ACTION_PUBLISH);
		serviceContext.setScopeGroupId(defaultSite.getGroupId());
		
		// Create the user using the all-in-one method
		User newUser = _userLocalService.addUserWithWorkflow(_userLocalService.getDefaultUserId(companyId), companyId,
				false, DEFAULT_USER_PASSWORD, DEFAULT_USER_PASSWORD, false, screenName, email, LocaleUtil.getDefault(),
				firstName, middleName, lastName, 0L, 0L, male, bMonth, bDay, bYear, jobTitle,
				UserConstants.TYPE_REGULAR, groupIds, new long[0], new long[0], new long[0], false, serviceContext);
		_log.info("[PROVISION] Liferay user created for screenName=" + screenName);
		
		// Store Employee Department in Custom Field
		_expandoValueLocalService.addValue(
			    companyId,
			    User.class.getName(),
			    "CUSTOM_FIELDS",
			    "Employee_Department",
			    newUser.getUserId(),
			    department
			);
		
		// Store Employee grade in Custom Field
				_expandoValueLocalService.addValue(
					    companyId,
					    User.class.getName(),
					    "CUSTOM_FIELDS",
					    "grade",
					    newUser.getUserId(),
					    grade
					);
		// Store Employee band in Custom Field
				_expandoValueLocalService.addValue(
					    companyId,
					    User.class.getName(),
					    "CUSTOM_FIELDS",
					    "band",
					    newUser.getUserId(),
					    band
					);

		_log.info("[PROVISION] Saved Employee_Department = " + department);
		_log.info("[PROVISION] Saved grade = " + grade);
		_log.info("[PROVISION] Saved band = " + band);
		
		// Finalize the user state
		_userLocalService.updateAgreedToTermsOfUse(newUser.getUserId(), true);
		_userLocalService.updateEmailAddressVerified(newUser.getUserId(), true);
		_userLocalService.updatePasswordReset(newUser.getUserId(), false);
		Role userRole = _roleLocalService.getRole(companyId, "User");
		_roleLocalService.addUserRole(newUser.getUserId(), userRole.getRoleId());
		_log.info("[PROVISION] Finalized user state for screenName=" + screenName);
	}
	// -------- Helper Methods --------

	private boolean callExternalApi(String userId, String password) throws Exception {
		String encodedUserId = Base64.getEncoder().encodeToString(userId.getBytes(StandardCharsets.UTF_8));
		String encodedPassword = Base64.getEncoder().encodeToString(password.getBytes(StandardCharsets.UTF_8));
		String userIdPrefix = generateRandomString(10);
		String userIdSuffix = generateRandomString(5);
		String passwordPrefix = generateRandomString(10);
		String passwordSuffix = generateRandomString(5);
		String paddedUserIdComponent = "ID=" + userIdPrefix + encodedUserId + userIdSuffix;
		String paddedPasswordComponent = "value=" + passwordPrefix + encodedPassword + passwordSuffix;
		String fullUrl = API_BASE_URL + paddedUserIdComponent + "/?" + paddedPasswordComponent;
		System.out.println("fullurl"+ fullUrl);
		URL url = new URL(fullUrl);
		HttpURLConnection conn = (HttpURLConnection) url.openConnection(Proxy.NO_PROXY);
		conn.setRequestMethod("GET");
		conn.setConnectTimeout(5000);
		conn.setReadTimeout(5000);

		try (BufferedReader in = new BufferedReader(
				new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
			String result = in.readLine();
			return "true".equalsIgnoreCase(result != null ? result.trim() : "");
		}
	}

	private static String safe(String s) {
		return s == null ? "" : s.trim();
	}

	private static LocalDate toLocalDate(Object dobObj) {
		if (dobObj == null)
			return null;
		if (dobObj instanceof Date) {
			return ((Date) dobObj).toLocalDate();
		}
		if (dobObj instanceof Timestamp) {
			return ((Timestamp) dobObj).toLocalDateTime().toLocalDate();
		}
		return null;
	}

	private static LocalDate parseDobFallback(String raw) {

		if (raw == null || raw.isEmpty())
			return null;

		String[] patterns = { "yyyy-MM-dd", "dd-MM-yyyy", "dd/MM/yyyy", "MM/dd/yyyy" };
		for (String p : patterns) {
			try {
				return LocalDate.parse(raw, DateTimeFormatter.ofPattern(p));
			}
			catch (DateTimeParseException ignore) {
			}
		}
		return null;
	}

	private String generateRandomString(int length) {
		String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
		Random random = new SecureRandom();
		StringBuilder sb = new StringBuilder(length);

		for (int i = 0; i < length; i++)
			sb.append(chars.charAt(random.nextInt(chars.length())));
		return sb.toString();
	}

	@Override
	public int authenticateByScreenName(
	        long companyId,
	        String screenName,
	        String password,
	        Map<String, String[]> headerMap,
	        Map<String, String[]> parameterMap)
	        throws AuthException {

	    _log.info("[AUTH] authenticateByScreenName invoked for screenName=" + screenName);

	    try {
	        // 1️ Validate credentials using external API
	        boolean isAuthenticated = callExternalApi(screenName, password);
	        if (!isAuthenticated) {
	            _log.warn("[AUTH] AD authentication FAILED for screenName=" + screenName);
	            return Authenticator.FAILURE;
	        }
	        _log.info("[AUTH] AD authentication SUCCESS for screenName=" + screenName);

	        // 2️ Check if user already exists in Liferay
	        User liferayUser;
	        try {
	            liferayUser = _userLocalService.getUserByScreenName(companyId, screenName);
	            _log.info("[AUTH] Liferay user already exists for screenName=" + screenName);
	        }
	        catch (NoSuchUserException e) {
	            _log.info("[AUTH] No Liferay user found. Provisioning new user for screenName=" + screenName);
	            provisionLiferayUser(companyId, screenName);
	        }

	        //  Skip Liferay password check since external system authenticated user
	        return Authenticator.SKIP_LIFERAY_CHECK;
	    }
	    catch (Exception e) {
	        _log.error("[AUTH] Authentication error for screenName=" + screenName, e);
			throw new AuthException(e);
		}
	}
}
