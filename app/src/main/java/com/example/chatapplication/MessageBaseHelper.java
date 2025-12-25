package com.example.chatapplication;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.chatapplication.MessageDbSchema.MessageTable;
import com.example.chatapplication.UserDbSchema.UserTable;

public class MessageBaseHelper extends SQLiteOpenHelper {
    private static final int VERSION = 2; // Increased version to add User table
    private static final String DATABASE_NAME = "messageBase.db";

    public MessageBaseHelper(Context context) {
        super(context, DATABASE_NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Messages table
        db.execSQL("create table " + MessageTable.NAME + "(" +
                " _id integer primary key autoincrement, " +
                MessageTable.Cols.UUID + ", " +
                MessageTable.Cols.MESSAGE_CONTENT + ", " +
                MessageTable.Cols.DATE + ", " +
                MessageTable.Cols.IMAGE_PATH +
                ")"
        );

        // Create Users table
        db.execSQL("create table " + UserTable.NAME + "(" +
                " _id integer primary key autoincrement, " +
                UserTable.Cols.UUID + ", " +
                UserTable.Cols.EMAIL + ", " +
                UserTable.Cols.PASSWORD + ", " +
                UserTable.Cols.CREATED_DATE + ", " +
                UserTable.Cols.IS_LOGGED_IN +
                ")"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Add Users table for existing databases
            db.execSQL("create table " + UserTable.NAME + "(" +
                    " _id integer primary key autoincrement, " +
                    UserTable.Cols.UUID + ", " +
                    UserTable.Cols.EMAIL + ", " +
                    UserTable.Cols.PASSWORD + ", " +
                    UserTable.Cols.CREATED_DATE + ", " +
                    UserTable.Cols.IS_LOGGED_IN +
                    ")"
            );
        }
    }
}