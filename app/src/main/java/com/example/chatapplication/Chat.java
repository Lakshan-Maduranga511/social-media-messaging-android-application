package com.example.chatapplication;

import java.util.UUID;
import java.util.Date;

public class Chat {
    private UUID mId;
    private String mName;
    private String mLastMessage;
    private Date mDate;
    private String mMessageContent;
    private String mImagePath;

    // Constructor to create a new chat message with all parameters
    public Chat(String name, String lastMessage, String messageContent, String imagePath) {
        mId = UUID.randomUUID();
        mName = name;
        mLastMessage = lastMessage;
        mMessageContent = messageContent;
        mImagePath = imagePath;
        mDate = new Date();
    }

    // Constructor for an existing chat (used by MessageCursorWrapper)
    public Chat(UUID id) {
        mId = id;
        mDate = new Date();
    }

    // Constructor with just message content (used in AddMessageActivity)
    public Chat(String name, String messageContent, String imagePath) {
        mId = UUID.randomUUID();
        mName = name;
        mLastMessage = messageContent != null && messageContent.length() > 50
                ? messageContent.substring(0, 50) + "..."
                : messageContent;
        mMessageContent = messageContent;
        mImagePath = imagePath;
        mDate = new Date();
    }

    // Getters and Setters
    public UUID getId() {
        return mId;
    }

    public String getName() {
        return mName;
    }

    public void setName(String name) {
        mName = name;
    }

    public String getLastMessage() {
        return mLastMessage;
    }

    public void setLastMessage(String lastMessage) {
        mLastMessage = lastMessage;
    }

    public Date getDate() {
        return mDate;
    }

    public void setDate(Date date) {
        mDate = date;
    }

    public String getMessageContent() {
        return mMessageContent;
    }

    public void setMessageContent(String messageContent) {
        mMessageContent = messageContent;
        // Update last message when content changes
        mLastMessage = messageContent != null && messageContent.length() > 50
                ? messageContent.substring(0, 50) + "..."
                : messageContent;
    }

    public String getImagePath() {
        return mImagePath;
    }

    public void setImagePath(String imagePath) {
        mImagePath = imagePath;
    }
    public boolean hasImage() {
        return mImagePath != null && !mImagePath.isEmpty();
    }
}