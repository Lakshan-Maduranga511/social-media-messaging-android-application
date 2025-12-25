package com.example.chatapplication;

import android.app.Application;
import com.parse.Parse;
import com.parse.ParseACL;

public class MyApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        Parse.initialize(new Parse.Configuration.Builder(this)
                .applicationId("NBYd5yu9TLxC9uJ73UuZ3585t6hk1SRHCxaNLP05") // <-- Replace with your Back4App Application ID
                .clientKey("mK240bqKbcZC0CKFUcYD21MY3ijQW7SyyfOr6TJ4") // <-- Replace with your Back4App Client Key
                .server("https://parseapi.back4app.com/")
                .build()
        );

        ParseACL defaultACL = new ParseACL();
        defaultACL.setPublicReadAccess(true);
        defaultACL.setPublicWriteAccess(true);
        ParseACL.setDefaultACL(defaultACL, true);
    }
}