package com.example.chatapplication;

public class UserDbSchema {
    public static final class UserTable {
        public static final String NAME = "users";

        public static final class Cols {
            public static final String UUID = "uuid";
            public static final String EMAIL = "email";
            public static final String PASSWORD = "password"; // In real app, this should be hashed
            public static final String CREATED_DATE = "created_date";
            public static final String IS_LOGGED_IN = "is_logged_in";
        }
    }
}