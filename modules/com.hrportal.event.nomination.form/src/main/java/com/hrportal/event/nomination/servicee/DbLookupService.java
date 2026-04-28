package com.hrportal.event.nomination.servicee;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;

import com.hrportal.event.nomination.constants.JdbcConfig;

import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;

import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Lightweight DB lookup service for employee information.
 *
 * This class registers the MySQL driver using a DriverShim so the driver loaded from a bundle
 * can be used by DriverManager inside OSGi. If you already register the driver elsewhere, you
 * may remove the registration code.
 *
 * Add this class to a module and annotate as @Component so it becomes an OSGi service you can @Reference.
 */
@Component(service = DbLookupService.class, immediate = true)
public class DbLookupService {

    private static final Log _log = LogFactoryUtil.getLog(DbLookupService.class);

    private static volatile boolean driverRegistered = false;

    @Activate
    protected void activate() {
        _log.info("[DB] Activating DbLookupService...");
        ensureMySqlDriverRegistered();
    }

    private void ensureMySqlDriverRegistered() {
        if (driverRegistered) {
            _log.debug("[DB] MySQL driver already registered.");
            return;
        }
        synchronized (DbLookupService.class) {
            if (driverRegistered) return;
            try {
                // Load the MySQL driver class using this classloader
                Class<?> clazz = Class.forName("com.mysql.cj.jdbc.Driver", true, this.getClass().getClassLoader());
                Driver driver = (Driver) clazz.getDeclaredConstructor().newInstance();
                DriverManager.registerDriver(new DriverShim(driver));
                driverRegistered = true;
                _log.info("[DB] MySQL JDBC driver registered via OSGi bundle classloader.");
            } catch (Throwable t) {
                _log.error("[DB] Failed to register MySQL driver. Ensure the MySQL connector JAR is in the bundle classpath.", t);
                // Fail fast - activation can't proceed without JDBC driver
                throw new RuntimeException("MySQL JDBC driver not available in bundle classpath", t);
            }
        }
    }

    // Driver shim to allow DriverManager to delegate to classloader-isolated driver
    private static final class DriverShim implements java.sql.Driver {
        private final java.sql.Driver d;
        DriverShim(java.sql.Driver d) { this.d = d; }
        public boolean acceptsURL(String url) throws SQLException { return d.acceptsURL(url); }
        public Connection connect(String url, java.util.Properties p) throws SQLException { return d.connect(url, p); }
        public int getMajorVersion() { return d.getMajorVersion(); }
        public int getMinorVersion() { return d.getMinorVersion(); }
        public java.util.logging.Logger getParentLogger() {
            try { return d.getParentLogger(); } catch (SQLFeatureNotSupportedException e) { return java.util.logging.Logger.getAnonymousLogger(); }
        }
        public java.sql.DriverPropertyInfo[] getPropertyInfo(String url, java.util.Properties p) throws SQLException { return d.getPropertyInfo(url, p); }
        public boolean jdbcCompliant() { return d.jdbcCompliant(); }
    }

    /**
     * Simple immutable holder for employee data rows.
     */
    public static class EmployeeRecord {
        public final String id;
        public final String email;
        public final String managerId;
        public final String name;
        public final String designation;

        public EmployeeRecord(String id, String email, String managerId, String name, String designation) {
            this.id = id;
            this.email = email;
            this.managerId = managerId;
            this.name = name;
            this.designation = designation;
        }
    }

    /**
     * Find a single employee row by employeeId.
     */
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

        _log.debug("[DB] findEmployeeById SQL=" + sql + " id=" + employeeId);

        try (Connection con = DriverManager.getConnection(JdbcConfig.JDBC_URL, JdbcConfig.JDBC_USERNAME, JdbcConfig.JDBC_PASSWORD);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    EmployeeRecord rec = new EmployeeRecord(
                        rs.getString(JdbcConfig.COL_EMP_ID),
                        rs.getString(JdbcConfig.COL_EMAIL),
                        rs.getString(JdbcConfig.COL_MANAGER_ID),
                        rs.getString(JdbcConfig.COL_EMP_NAME),
                        rs.getString(JdbcConfig.COL_EMP_DESIGNATION)
                    );
                    _log.info("[DB] Found employee id=" + rec.id + " name=" + rec.name);
                    return Optional.of(rec);
                } else {
                    _log.warn("[DB] No employee found for id=" + employeeId);
                }
            }
        } catch (SQLException e) {
            _log.error("[DB] SQL error in findEmployeeById for id=" + employeeId, e);
            throw new RuntimeException("Database access error for employee " + employeeId, e);
        }
        return Optional.empty();
    }

    /**
     * Find email only (lighter-weight for notification lookups).
     */
    public Optional<String> findEmailByEmployeeId(String employeeId) {
        final String sql =
            "SELECT " + JdbcConfig.COL_EMAIL +
            " FROM " + JdbcConfig.TABLE_NAME +
            " WHERE " + JdbcConfig.COL_EMP_ID + " = ?";

        _log.debug("[DB] findEmailByEmployeeId SQL=" + sql + " id=" + employeeId);

        try (Connection con = DriverManager.getConnection(JdbcConfig.JDBC_URL, JdbcConfig.JDBC_USERNAME, JdbcConfig.JDBC_PASSWORD);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String email = rs.getString(JdbcConfig.COL_EMAIL);
                    _log.info("[DB] Found email=" + email + " for id=" + employeeId);
                    return Optional.ofNullable(email);
                } else {
                    _log.warn("[DB] No email for employee id=" + employeeId);
                }
            }
        } catch (SQLException e) {
            _log.error("[DB] SQL error in findEmailByEmployeeId for id=" + employeeId, e);
            throw new RuntimeException("DB error while fetching email for " + employeeId, e);
        }
        return Optional.empty();
    }

    /**
     * Return all employees whose Reporting_Employee_ID_PK equals managerId.
     * managerId should match how your DB stores manager keys (screenName, code, etc).
     */
    public Optional<List<EmployeeRecord>> findEmployeesByManager(String managerId) {
        final String sql =
            "SELECT "
            + JdbcConfig.COL_EMP_ID + ", "
            + JdbcConfig.COL_EMAIL + ", "
            + JdbcConfig.COL_MANAGER_ID + ", "
            + JdbcConfig.COL_EMP_NAME + ", "
            + JdbcConfig.COL_EMP_DESIGNATION +
            " FROM " + JdbcConfig.TABLE_NAME +
            " WHERE " + JdbcConfig.COL_MANAGER_ID + " = ?";

        _log.debug("[DB] findEmployeesByManager SQL=" + sql + " managerId=" + managerId);
        List<EmployeeRecord> list = new ArrayList<>();

        try (Connection con = DriverManager.getConnection(JdbcConfig.JDBC_URL, JdbcConfig.JDBC_USERNAME, JdbcConfig.JDBC_PASSWORD);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, managerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    EmployeeRecord rec = new EmployeeRecord(
                        rs.getString(JdbcConfig.COL_EMP_ID),
                        rs.getString(JdbcConfig.COL_EMAIL),
                        rs.getString(JdbcConfig.COL_MANAGER_ID),
                        rs.getString(JdbcConfig.COL_EMP_NAME),
                        rs.getString(JdbcConfig.COL_EMP_DESIGNATION)
                    );
                    list.add(rec);
                }
            }

            if (list.isEmpty()) {
                _log.warn("[DB] No direct reports found for managerId=" + managerId);
                return Optional.empty();
            } else {
                _log.info("[DB] Found " + list.size() + " direct reports for managerId=" + managerId);
                return Optional.of(list);
            }
        } catch (SQLException e) {
            _log.error("[DB] SQL error in findEmployeesByManager for managerId=" + managerId, e);
            throw new RuntimeException("DB error while fetching employees for manager " + managerId, e);
        }
    }
}
