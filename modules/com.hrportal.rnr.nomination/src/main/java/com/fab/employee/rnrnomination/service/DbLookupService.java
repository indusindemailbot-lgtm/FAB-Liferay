package com.fab.employee.rnrnomination.service;

import com.fab.employee.rnrnomination.constants.JdbcConfig;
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

    private static volatile boolean driverRegistered = false;

    @Activate
    protected void activate() {
        _log.info("--- [DB] DbLookupService activating... ---");
        ensureMySqlDriverRegistered();
    }

    private void ensureMySqlDriverRegistered() {
        if (driverRegistered) {
            _log.info("--- [DB] MySQL driver already registered. Skipping. ---");
            return;
        }
        synchronized (DbLookupService.class) {
            if (driverRegistered) return;
            try {
                Class<?> clazz = Class.forName("com.mysql.cj.jdbc.Driver", true, this.getClass().getClassLoader());
                Driver driver = (Driver) clazz.getDeclaredConstructor().newInstance();
                DriverManager.registerDriver(new DriverShim(driver));
                driverRegistered = true;
                _log.warn("--- [DB] SUCCESS: MySQL JDBC driver registered via OSGi bundle classloader. ---");
            } catch (Throwable t) {
                _log.error("--- [DB] FATAL ERROR: Failed to register MySQL JDBC driver. Check module dependencies. ---", t);
                // Throwing a RuntimeException will cause the component to fail activation
                throw new RuntimeException("MySQL JDBC driver not available in bundle classpath", t);
            }
        }
    }

    // DriverShim implementation remains the same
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

        _log.info("--- [DB] Executing Query for ID: " + employeeId + ". SQL: " + sql);

        try (Connection con = DriverManager.getConnection(JdbcConfig.JDBC_URL, JdbcConfig.JDBC_USERNAME, JdbcConfig.JDBC_PASSWORD);
             PreparedStatement ps = con.prepareStatement(sql)) {

            _log.info("--- [DB] Successfully established DB connection. ---");
            ps.setString(1, employeeId);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String id = rs.getString(JdbcConfig.COL_EMP_ID);
                    String em = rs.getString(JdbcConfig.COL_EMAIL);
                    String mgr = rs.getString(JdbcConfig.COL_MANAGER_ID);
                    String name = rs.getString(JdbcConfig.COL_EMP_NAME);
                    String desig = rs.getString(JdbcConfig.COL_EMP_DESIGNATION);

                    _log.info("--- [DB] FOUND: Employee ID=" + id + ", Name=" + name + ", Desig=" + desig);
                    return Optional.of(new EmployeeRecord(id, em, mgr, name, desig));
                } else {
                    _log.warn("--- [DB] NOT FOUND: Query returned no results for ID: " + employeeId);
                }
            }
        } catch (SQLException e) {
            _log.error("--- [DB] FATAL SQL ERROR: Cannot connect or execute query for ID: " + employeeId + " ---", e);
            throw new RuntimeException("Database access error for employee " + employeeId, e);
        }
        return Optional.empty();
    }
    
    public Optional<String> findEmailByEmployeeId(String employeeId) {
        final String sql =
            "SELECT " + JdbcConfig.COL_EMAIL +
            " FROM " + JdbcConfig.TABLE_NAME +
            " WHERE " + JdbcConfig.COL_EMP_ID + " = ?";

        if (_log.isDebugEnabled()) _log.debug("SQL (findEmailByEmployeeId): " + sql);

        try (Connection con = DriverManager.getConnection(JdbcConfig.JDBC_URL, JdbcConfig.JDBC_USERNAME, JdbcConfig.JDBC_PASSWORD);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String email = rs.getString(JdbcConfig.COL_EMAIL);
                    if (_log.isInfoEnabled()) _log.info("Found email=" + email + " for id=" + employeeId);
                    return Optional.ofNullable(email);
                } else if (_log.isWarnEnabled()) {
                    _log.warn("No email for employee id=" + employeeId);
                }
            }
        } catch (SQLException e) {
            _log.error("DB error in findEmailByEmployeeId(" + employeeId + ")", e);
            throw new RuntimeException("DB error while fetching email for " + employeeId, e);
        }
        return Optional.empty();
    }
}
