package com.hrportal.neww.hires.constants;
/**
* All configurable values kept here (BEST PRACTICE)
*/
public class NewHireConstants {
   // Timezone
   public static final String TIMEZONE_ID = "Asia/Kolkata";
   // ===== JDBC connection =====
   public static final String JDBC_URL =
       "jdbc:mysql://localhost/mom_master?characterEncoding=UTF-8&serverTimezone=GMT&useSSL=false&allowPublicKeyRetrieval=true";
   public static final String JDBC_USERNAME = "root";
   public static final String JDBC_PASSWORD = "root";
   // ===== TABLE CONFIG =====
   public static final String TABLE_NAME = "employee_master_fab";
   public static final String NAME_COLUMN = "Employee_Name";
   public static final String DOB_COLUMN = "Date_of_Birth";
   public static final String DOJ_COLUMN = "Date_of_Joining";
   public static final String GENDER_COLUMN = "Gendor";
   public static final String DESIGNATION_COLUMN = "Employee_Designation";
   // 🔥 UPDATED: Replaced Department with Channel
   public static final String CHANNEL_COLUMN = "Employee_HR_Function";
   public static final String EMAIL_COLUMN = "EMail";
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