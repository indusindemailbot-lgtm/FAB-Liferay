package com.mycompany.auth.constants;

public class CustomApiAuthenticatorConstants {

    // --- API Configuration ---
    public static final String API_BASE_URL = "http://10.65.5.73:8081/api/Values/";

    // --- External Database Configuration ---
    public static final String DB_URL = "jdbc:mysql://localhost/mom_master?characterEncoding=UTF-8&serverTimezone=GMT";
    public static final String DB_USER = "root";
    public static final String DB_PASSWORD = "root";

    // --- New User Configuration ---
    public static final String DEFAULT_USER_PASSWORD = "defaultPassword123!";
    
    // --- SQL Query to Fetch User Details ---
    public static final String FETCH_USER_DETAILS_QUERY =
    		   "SELECT Grade,Band, Employee_Code, First_Name, Middle_Name, Last_Name, EMail, " +
    		   "Date_of_Birth, Gendor,Employee_Department, Employee_Designation " +
    		   "FROM employee_master WHERE Employee_Code = ?";

}