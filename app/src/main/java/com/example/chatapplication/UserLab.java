package com.example.chatapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.chatapplication.UserDbSchema.UserTable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class UserLab {
    private static UserLab sUserLab;
    private Context mContext;
    private SQLiteDatabase mDatabase;

    public static UserLab get(Context context) {
        if (sUserLab == null) {
            sUserLab = new UserLab(context);
        }
        return sUserLab;
    }

    private UserLab(Context context) {
        mContext = context.getApplicationContext();
        mDatabase = new MessageBaseHelper(mContext).getWritableDatabase();
    }

    // Helper method to create ContentValues from a User object
    private static ContentValues getContentValues(User user) {
        ContentValues values = new ContentValues();
        values.put(UserTable.Cols.UUID, user.getId().toString());
        values.put(UserTable.Cols.EMAIL, user.getEmail());
        values.put(UserTable.Cols.PASSWORD, user.getPassword());
        values.put(UserTable.Cols.CREATED_DATE, user.getCreatedDate().getTime());
        values.put(UserTable.Cols.IS_LOGGED_IN, user.isLoggedIn() ? 1 : 0);
        return values;
    }

    // Create new user account
    public boolean createUser(String email, String password) {
        // Check if user already exists
        if (getUserByEmail(email) != null) {
            return false; // User already exists
        }

        User newUser = new User(email, password);
        ContentValues values = getContentValues(newUser);
        long result = mDatabase.insert(UserTable.NAME, null, values);
        return result != -1; // Return true if insert successful
    }

    // Login user - check credentials and set login status
    public User loginUser(String email, String password) {
        User user = getUserByEmail(email);
        if (user != null && user.checkPassword(password)) {
            // Set all other users to logged out
            logoutAllUsers();

            // Set this user as logged in
            user.setLoggedIn(true);
            updateUser(user);
            return user;
        }
        return null; // Login failed
    }

    // Logout current user
    public void logoutCurrentUser() {
        User currentUser = getCurrentLoggedInUser();
        if (currentUser != null) {
            currentUser.setLoggedIn(false);
            updateUser(currentUser);
        }
    }

    // Logout all users
    public void logoutAllUsers() {
        ContentValues values = new ContentValues();
        values.put(UserTable.Cols.IS_LOGGED_IN, 0);
        mDatabase.update(UserTable.NAME, values, null, null);
    }

    // Get currently logged in user
    public User getCurrentLoggedInUser() {
        UserCursorWrapper cursor = new UserCursorWrapper(
                mDatabase.query(
                        UserTable.NAME,
                        null,
                        UserTable.Cols.IS_LOGGED_IN + " = ?",
                        new String[]{"1"},
                        null,
                        null,
                        null
                )
        );

        try {
            if (cursor.getCount() == 0) {
                return null;
            }
            cursor.moveToFirst();
            return cursor.getUser();
        } finally {
            cursor.close();
        }
    }

    // Get user by email
    public User getUserByEmail(String email) {
        UserCursorWrapper cursor = new UserCursorWrapper(
                mDatabase.query(
                        UserTable.NAME,
                        null,
                        UserTable.Cols.EMAIL + " = ?",
                        new String[]{email},
                        null,
                        null,
                        null
                )
        );

        try {
            if (cursor.getCount() == 0) {
                return null;
            }
            cursor.moveToFirst();
            return cursor.getUser();
        } finally {
            cursor.close();
        }
    }

    // Update user information
    public void updateUser(User user) {
        ContentValues values = getContentValues(user);
        mDatabase.update(
                UserTable.NAME,
                values,
                UserTable.Cols.UUID + " = ?",
                new String[]{user.getId().toString()}
        );
    }

    // Check if any user is logged in
    public boolean isAnyUserLoggedIn() {
        return getCurrentLoggedInUser() != null;
    }

    // Get all users (for admin purposes - optional)
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        UserCursorWrapper cursor = new UserCursorWrapper(
                mDatabase.query(
                        UserTable.NAME,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                )
        );

        try {
            cursor.moveToFirst();
            while (!cursor.isAfterLast()) {
                users.add(cursor.getUser());
                cursor.moveToNext();
            }
        } finally {
            cursor.close();
        }
        return users;
    }
}