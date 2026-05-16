package utils;

import model.User;

public class Session {

    private static User currentUser;

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static int getCurrentUserId() {
        if (currentUser != null) {
            return currentUser.getId();
        }

        return 1;
    }

    public static String getCurrentUsername() {
        if (currentUser != null) {
            return currentUser.getUsername();
        }

        return "";
    }

    public static String getCurrentFullName() {
        if (currentUser != null) {
            return currentUser.getFullName();
        }

        return "";
    }

    public static String getCurrentRoleName() {
        if (currentUser != null) {
            return currentUser.getRoleName();
        }

        return "";
    }

    public static void clear() {
        currentUser = null;
    }
}