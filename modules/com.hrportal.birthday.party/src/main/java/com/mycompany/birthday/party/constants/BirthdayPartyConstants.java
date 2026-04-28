package com.mycompany.birthday.party.constants;

public class BirthdayPartyConstants {

    public static final String TIMEZONE_ID = "Asia/Kolkata";

    // ===== JDBC =====

    public static final String JDBC_URL =

        "jdbc:mysql://localhost/mom_master?characterEncoding=UTF-8&serverTimezone=GMT&useSSL=false&allowPublicKeyRetrieval=true";

    public static final String JDBC_USERNAME = "root";

    public static final String JDBC_PASSWORD = "root";

    // ===== TABLE =====

    public static final String TABLE_NAME = "employee_master_fab";

    // ===== COLUMNS =====

    public static final String NAME_COLUMN = "Employee_Name";

    public static final String DOB_COLUMN = "Date_of_Birth";

    public static final String DOJ_COLUMN = "Date_of_Joining";

    public static final String GENDER_COLUMN = "Gendor";

    public static final String DESIGNATION_COLUMN = "Employee_Designation";

    public static final String CHANNEL_COLUMN = "Employee_HR_Function";

    public static final String EMAIL_COLUMN = "EMail";

    // ===== QUERY =====

    public static final String FETCH_EMPLOYEE_QUERY =

        "SELECT " +

        NAME_COLUMN + ", " +

        GENDER_COLUMN + ", " +

        DESIGNATION_COLUMN + ", " +

        CHANNEL_COLUMN + ", " +

        EMAIL_COLUMN + ", " +

        DOB_COLUMN + ", " +

        DOJ_COLUMN +

        " FROM " + TABLE_NAME;

    // ===== AVATARS =====

    public static final String GENERIC_FALLBACK = "/o/admin-theme/images/user_icon.png";

    public static final String[] MALE_AVATARS = {

        "/documents/d/guest/male1",

        "/documents/d/guest/male2",

        "/documents/d/guest/male3"

    };

    public static final String[] FEMALE_AVATARS = {

        "/documents/d/guest/female1",

        "/documents/d/guest/female2",

        "/documents/d/guest/female3"

    };

}
 