package com.fab.employee.appreciation.service;
	
import com.fab.employee.appreciation.constants.JdbcConfig;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;

import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.Optional;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;

@Component(service = DbLookupService.class, immediate = true)
public class DbLookupService {

	private static final Log _log = LogFactoryUtil.getLog(DbLookupService.class);

	// ---- Driver bootstrap in OSGi ------------------------------------------
	// 1) Force-load the class (bypasses ServiceLoader issues in OSGi)
	// 2) Register with DriverManager (so getConnection finds it)
	@Activate
	protected void activate() {
		ensureMySqlDriverRegistered();
	}

	private static volatile boolean driverRegistered = false;

	private void ensureMySqlDriverRegistered() {
		if (driverRegistered) return;
		synchronized (DbLookupService.class) {
			if (driverRegistered) return;
			try {
				// Make sure class exists in this bundle
				Class<?> clazz = Class.forName("com.mysql.cj.jdbc.Driver", true, this.getClass().getClassLoader());
				Driver driver  = (Driver) clazz.getDeclaredConstructor().newInstance();

				// Register a shim to avoid classloader leaks on uninstall
				DriverManager.registerDriver(new DriverShim(driver));
				driverRegistered = true;

				if (_log.isInfoEnabled()) {
					_log.info("MySQL JDBC driver registered via bundle classloader. " +
							"Driver: " + driver.getClass() + ", major=" + driver.getMajorVersion() +
							", minor=" + driver.getMinorVersion());
				}
			} catch (Throwable t) {
				_log.error("Failed to register MySQL JDBC driver. " +
						"Check that mysql-connector-java is embedded in this bundle.", t);
				throw new RuntimeException("MySQL JDBC driver not available", t);
			}
		}
	}

	// Tiny shim to avoid classloader leaks with DriverManager in OSGi
	private static final class DriverShim implements java.sql.Driver {
		private final Driver d;
		DriverShim(Driver d) { this.d = d; }
		public boolean acceptsURL(String u) throws SQLException { return d.acceptsURL(u); }
		public Connection connect(String u, java.util.Properties p) throws SQLException { return d.connect(u, p); }
		public int getMajorVersion() { return d.getMajorVersion(); }
		public int getMinorVersion() { return d.getMinorVersion(); }
		public java.util.logging.Logger getParentLogger() { try { return d.getParentLogger(); } catch (SQLFeatureNotSupportedException e) { return java.util.logging.Logger.getAnonymousLogger(); } }
		public java.sql.DriverPropertyInfo[] getPropertyInfo(String u, java.util.Properties p) throws SQLException { return d.getPropertyInfo(u, p); }
		public boolean jdbcCompliant() { return d.jdbcCompliant(); }
	}
	// ------------------------------------------------------------------------

	public static class EmployeeRecord {
		public final String id;
		public final String email;
		public final String managerId;
		public final String name;		// NEW
		public final String designation; // NEW

		public EmployeeRecord(String id, String email, String managerId, String name, String designation) {
			this.id = id;
			this.email = email;
			this.managerId = managerId;
			this.name = name;
			this.designation = designation;
		}
	}

	public Optional<EmployeeRecord> findEmployeeById(String employeeId) {
		final String sql =
			"SELECT "
			+ JdbcConfig.COL_EMP_ID + ", "
			+ JdbcConfig.COL_EMAIL + ", "
			+ JdbcConfig.COL_MANAGER_ID + ", "
			+ JdbcConfig.COL_EMP_NAME + ", "
			+ JdbcConfig.COL_EMP_DESIGNATION +
			" FROM " + JdbcConfig.TABLE_NAME +
			" WHERE " + JdbcConfig.COL_EMP_ID + " = ?";

		if (_log.isDebugEnabled()) _log.debug("DB findEmployeeById SQL: " + sql);

		try (Connection con = DriverManager.getConnection(JdbcConfig.JDBC_URL, JdbcConfig.JDBC_USERNAME, JdbcConfig.JDBC_PASSWORD);
			PreparedStatement ps = con.prepareStatement(sql)) {

			if (_log.isDebugEnabled()) _log.debug("DB connected. catalog=" + con.getCatalog());

			ps.setString(1, employeeId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					String id	 = rs.getString(JdbcConfig.COL_EMP_ID);
					String email = rs.getString(JdbcConfig.COL_EMAIL);
					String mgr	 = rs.getString(JdbcConfig.COL_MANAGER_ID);
					String name	 = null;
					String desig = null;
					try {
						name	= rs.getString(JdbcConfig.COL_EMP_NAME);
					} catch (SQLException e) {
						_log.warn("Column " + JdbcConfig.COL_EMP_NAME + " not present in result set", e);
					}
					try {
						// === FETCH NEW COLUMN ===
						desig = rs.getString(JdbcConfig.COL_EMP_DESIGNATION);
					} catch (SQLException e) {
						_log.warn("Column " + JdbcConfig.COL_EMP_DESIGNATION + " not present in result set", e);
					}

					if (_log.isInfoEnabled()) _log.info("DB found employee id=" + id + ", email=" + email + ", managerId=" + mgr + ", name=" + name + ", desig=" + desig);
					return Optional.of(new EmployeeRecord(id, email, mgr, name, desig));
				} else {
					if (_log.isWarnEnabled()) _log.warn("DB no employee for id=" + employeeId);
				}
			}
		} catch (SQLException e) {
			_log.error("DB error in findEmployeeById(" + employeeId + "). URL=" + JdbcConfig.JDBC_URL +
						", user=" + JdbcConfig.JDBC_USERNAME + " — Check driver visibility / host / creds.", e);
			throw new RuntimeException("DB error while fetching employee " + employeeId, e);
		}
		return Optional.empty();
	}

	public Optional<String> findEmailByEmployeeId(String employeeId) {
		final String sql =
			"SELECT " + JdbcConfig.COL_EMAIL +
			" FROM " + JdbcConfig.TABLE_NAME + " WHERE " + JdbcConfig.COL_EMP_ID + " = ?";

		if (_log.isDebugEnabled()) _log.debug("DB findEmailByEmployeeId SQL: " + sql);

		try (Connection con = DriverManager.getConnection(JdbcConfig.JDBC_URL, JdbcConfig.JDBC_USERNAME, JdbcConfig.JDBC_PASSWORD);
			PreparedStatement ps = con.prepareStatement(sql)) {

			if (_log.isDebugEnabled()) _log.debug("DB connected. catalog=" + con.getCatalog());

			ps.setString(1, employeeId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					String email = rs.getString(JdbcConfig.COL_EMAIL);
					if (_log.isInfoEnabled()) _log.info("DB found manager email=" + email + " for id=" + employeeId);
					return Optional.ofNullable(email);
				} else {
					if (_log.isWarnEnabled()) _log.warn("DB no manager found for id=" + employeeId);
				}
			}
		} catch (SQLException e) {
			_log.error("DB error in findEmailByEmployeeId(" + employeeId + "). URL=" + JdbcConfig.JDBC_URL +
						", user=" + JdbcConfig.JDBC_USERNAME, e);
			throw new RuntimeException("DB error while fetching email for " + employeeId, e);
		}
		return Optional.empty();
	}
}