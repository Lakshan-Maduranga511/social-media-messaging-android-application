package com.example.chatapplication;

import android.database.Cursor;
import android.database.CursorWrapper;
import com.example.chatapplication.MessageDbSchema.MessageTable;

import java.util.Date;
import java.util.UUID;

public class MessageCursorWrapper extends CursorWrapper {
    public MessageCursorWrapper(Cursor cursor) {
        super(cursor);
    }

    public Chat getChat() {
        String uuidString = getString(getColumnIndex(MessageTable.Cols.UUID));
        String messageContent = getString(getColumnIndex(MessageTable.Cols.MESSAGE_CONTENT));
        long date = getLong(getColumnIndex(MessageTable.Cols.DATE));
        String imagePath = getString(getColumnIndex(MessageTable.Cols.IMAGE_PATH));

        Chat chat = new Chat(UUID.fromString(uuidString));
        chat.setMessageContent(messageContent);
        chat.setDate(new Date(date));
        chat.setImagePath(imagePath);

        // Set default name if not set
        if (chat.getName() == null) {
            chat.setName("Me");
        }

        return chat;
    }
}