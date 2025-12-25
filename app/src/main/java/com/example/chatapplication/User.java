package com.example.chatapplication;

import java.util.Date;
import java.util.UUID;

public class User {
    private UUID mId;
    private String mEmail;
    private String mPassword;
    private Date mCreatedDate;
    private boolean mIsLoggedIn;

    // Constructor for new user
    public User(String email, String password) {
        mId = UUID.randomUUID();
        mEmail = email;
        mPassword = password; // In real app, hash this password
        mCreatedDate = new Date();
        mIsLoggedIn = false;
    }

    // Constructor for existing user (from database)
    public User(UUID id) {
        mId = id;
        mCreatedDate = new Date();
    }

    // Getters and Setters
    public UUID getId() {
        return mId;
    }

    public String getEmail() {
        return mEmail;
    }

    public void setEmail(String email) {
        mEmail = email;
    }

    public String getPassword() {
        return mPassword;
    }

    public void setPassword(String password) {
        mPassword = password;
    }

    public Date getCreatedDate() {
        return mCreatedDate;
    }

    public void setCreatedDate(Date createdDate) {
        mCreatedDate = createdDate;
    }

    public boolean isLoggedIn() {
        return mIsLoggedIn;
    }

    public void setLoggedIn(boolean loggedIn) {
        mIsLoggedIn = loggedIn;
    }

    // Method to check if password matches
    public boolean checkPassword(String inputPassword) {
        return mPassword != null && mPassword.equals(inputPassword);
    }
}