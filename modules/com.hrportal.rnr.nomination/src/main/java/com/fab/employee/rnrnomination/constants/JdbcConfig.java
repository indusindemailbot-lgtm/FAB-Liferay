package com.fab.employee.rnrnomination.constants;

public class JdbcConfig {
    public static final String JDBC_URL =
        "jdbc:mysql://localhost/user_mock_DB?characterEncoding=UTF-8&serverTimezone=GMT&useSSL=false&allowPublicKeyRetrieval=true";
    public static final String JDBC_USERNAME = "root";
    public static final String JDBC_PASSWORD = "root";
    public static final String TABLE_NAME    = "mock_user_details";

    // Column names (match your ext table exactly)
    public static final String COL_EMP_ID      = "Employee_Code";
    public static final String COL_EMAIL       = "EMail";
    public static final String COL_MANAGER_ID  = "Reporting_Employee_ID_PK";

    // new columns
    public static final String COL_EMP_NAME        = "Employee_Name";
    public static final String COL_EMP_DESIGNATION = "Employee_Designation";
}
