package util;



public class Session {

    private static String currentUserId;
    private static String currentUserName;
    private static String currentUserRole;

    public static void setSession(String userId, String userName, String userRole) {
        currentUserId = userId;
        currentUserName = userName;
        currentUserRole = userRole;
    }

    public static String getCurrentUserId() {
        return currentUserId;
    }

    public static String getCurrentUsername() {
        return currentUserName;
    }

    public static String getCurrentRole() {
        return currentUserRole;
    }

}

