package com.example.chatapplication;

public class MessageDbSchema {
    public static final class MessageTable {
        public static final String NAME = "messages";

        public static final class Cols {
            public static final String UUID = "uuid";
            public static final String MESSAGE_CONTENT = "message_content";
            public static final String DATE = "date";
            public static final String IMAGE_PATH = "image_path"; // For storing the path to the image
        }
    }
}