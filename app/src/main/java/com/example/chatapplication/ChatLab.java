package com.example.chatapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.chatapplication.MessageDbSchema.MessageTable;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class ChatLab {
    private static ChatLab sChatLab;
    private Context mContext;
    private SQLiteDatabase mDatabase;

    public static ChatLab get(Context context) {
        if (sChatLab == null) {
            sChatLab = new ChatLab(context);
        }
        return sChatLab;
    }

    private ChatLab(Context context) {
        mContext = context.getApplicationContext();
        mDatabase = new MessageBaseHelper(mContext).getWritableDatabase();
    }

    // Helper method to create ContentValues from a Chat object
    private static ContentValues getContentValues(Chat chat) {
        ContentValues values = new ContentValues();
        values.put(MessageTable.Cols.UUID, chat.getId().toString());
        values.put(MessageTable.Cols.MESSAGE_CONTENT, chat.getMessageContent());
        values.put(MessageTable.Cols.DATE, chat.getDate().getTime());
        values.put(MessageTable.Cols.IMAGE_PATH, chat.getImagePath());
        return values;
    }

    // Insert a new chat message into the database
    public void addChat(Chat chat) {
        ContentValues values = getContentValues(chat);
        mDatabase.insert(MessageTable.NAME, null, values);
    }

    // Delete a chat message from the database
    public void deleteChat(UUID chatId) {
        String uuidString = chatId.toString();
        mDatabase.delete(
                MessageTable.NAME,
                MessageTable.Cols.UUID + " = ?",
                new String[] { uuidString }
        );
    }

    // Get all chat messages from the database
    public List<Chat> getChats() {
        List<Chat> chats = new ArrayList<>();
        MessageCursorWrapper cursor = new MessageCursorWrapper(
                mDatabase.query(
                        MessageTable.NAME,
                        null, // All columns
                        null, // No WHERE clause
                        null, // No WHERE arguments
                        null, // No groupBy
                        null, // No having
                        null  // No orderBy
                )
        );

        try {
            cursor.moveToFirst();
            while (!cursor.isAfterLast()) {
                chats.add(cursor.getChat());
                cursor.moveToNext();
            }
        } finally {
            cursor.close();
        }
        return chats;
    }

    // Get a single chat message by its UUID
    public Chat getChat(UUID id) {
        MessageCursorWrapper cursor = new MessageCursorWrapper(
                mDatabase.query(
                        MessageTable.NAME,
                        null,
                        MessageTable.Cols.UUID + " = ?",
                        new String[] { id.toString() },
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
            return cursor.getChat();
        } finally {
            cursor.close();
        }
    }
}