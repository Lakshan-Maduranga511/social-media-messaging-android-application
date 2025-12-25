package com.example.chatapplication;

import android.database.Cursor;
import android.database.CursorWrapper;
import com.example.chatapplication.UserDbSchema.UserTable;

import java.util.Date;
import java.util.UUID;

public class UserCursorWrapper extends CursorWrapper {

    public UserCursorWrapper(Cursor cursor) {
        super(cursor);
    }

    public User getUser() {
        String uuidString = getString(getColumnIndex(UserTable.Cols.UUID));
        String email = getString(getColumnIndex(UserTable.Cols.EMAIL));
        String password = getString(getColumnIndex(UserTable.Cols.PASSWORD));
        long createdDate = getLong(getColumnIndex(UserTable.Cols.CREATED_DATE));
        int isLoggedInInt = getInt(getColumnIndex(UserTable.Cols.IS_LOGGED_IN));

        User user = new User(UUID.fromString(uuidString));
        user.setEmail(email);
        user.setPassword(password);
        user.setCreatedDate(new Date(createdDate));
        user.setLoggedIn(isLoggedInInt == 1);

        return user;
    }
}