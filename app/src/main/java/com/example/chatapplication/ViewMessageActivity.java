package com.example.chatapplication;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.parse.ParseException;
import com.parse.ParseFile;
import com.parse.ParseObject;
import com.parse.SaveCallback;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class ViewMessageActivity extends AppCompatActivity {

    private static final String EXTRA_MESSAGE_ID = "com.example.chatapplication.message_id";

    private UUID mMessageId;
    private Chat mChat;
    private TextView mDateTextView;
    private TextView mMessageTextView;
    private ImageView mImageView;
    private ImageView mBackButton;
    private ImageView mDeleteButton;
    private ImageView mEditButton;
    private ImageView mShareButton;
    private ImageView mCopyButton;
    private ImageView mUploadButton;

    public static Intent newIntent(Context packageContext, UUID messageId) {
        Intent intent = new Intent(packageContext, ViewMessageActivity.class);
        intent.putExtra(EXTRA_MESSAGE_ID, messageId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_message);

        mMessageId = (UUID) getIntent().getSerializableExtra(EXTRA_MESSAGE_ID);

        // Fetch the Chat object from ChatLab using mMessageId
        mChat = ChatLab.get(this).getChat(mMessageId);

        if (mChat == null) {
            Toast.makeText(this, "Message not found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // UI element references
        mDateTextView = findViewById(R.id.message_date_text_view);
        mMessageTextView = findViewById(R.id.message_content_text_view);
        mImageView = findViewById(R.id.message_image_view);
        mBackButton = findViewById(R.id.back_button);

        // Bottom action buttons
        mEditButton = findViewById(R.id.edit_button);
        mDeleteButton = findViewById(R.id.delete_button);
        mShareButton = findViewById(R.id.share_button);
        mCopyButton = findViewById(R.id.copy_button);
        mUploadButton = findViewById(R.id.upload_button);

        // Populate UI with chat data
        displayMessageData();

        // Set up click listeners
        setupClickListeners();
    }

    /**
     * Display message data including text and image
     */
    private void displayMessageData() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        mDateTextView.setText(dateFormat.format(mChat.getDate()));
        mMessageTextView.setText(mChat.getMessageContent());

        // Load image if available
        loadMessageImage();
    }

    /**
     * Load and display message image with proper error handling
     */
    // Only showing the loadMessageImage() method - replace this method in your existing code

    /**
     * Load and display message image with proper error handling
     */
    private void loadMessageImage() {
        // Get the image card (CardView wrapper)
        View imageCard = findViewById(R.id.image_card);

        if (mChat.hasImage()) {
            mImageView.setVisibility(View.VISIBLE);
            imageCard.setVisibility(View.VISIBLE); // Show the card wrapper
            String imagePath = mChat.getImagePath();

            try {
                if (imagePath.startsWith("content://")) {
                    // URI from gallery - use Glide to handle permissions properly
                    Uri imageUri = Uri.parse(imagePath);
                    Glide.with(this)
                            .load(imageUri)
                            .placeholder(android.R.drawable.ic_menu_gallery)
                            .error(android.R.drawable.ic_menu_gallery)
                            .into(mImageView);
                } else {
                    // File path from camera
                    File imageFile = new File(imagePath);
                    if (imageFile.exists()) {
                        Glide.with(this)
                                .load(imageFile)
                                .placeholder(android.R.drawable.ic_menu_gallery)
                                .error(android.R.drawable.ic_menu_gallery)
                                .into(mImageView);
                    } else {
                        mImageView.setImageResource(android.R.drawable.ic_menu_gallery);
                        Toast.makeText(this, "Image file not found", Toast.LENGTH_SHORT).show();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                mImageView.setImageResource(android.R.drawable.ic_menu_gallery);
                Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
            }
        } else {
            mImageView.setVisibility(View.GONE);
            imageCard.setVisibility(View.GONE); // Hide the card wrapper
        }
    }

    /**
     * Setup all button click listeners
     */
    private void setupClickListeners() {
        mBackButton.setOnClickListener(view -> finish());

        mEditButton.setOnClickListener(view -> {
            Intent intent = EditMessageActivity.newIntent(ViewMessageActivity.this, mMessageId);
            startActivity(intent);
        });

        mDeleteButton.setOnClickListener(view -> deleteMessage());

        mShareButton.setOnClickListener(view -> shareMessage());

        mCopyButton.setOnClickListener(view -> copyMessageToClipboard());

        mUploadButton.setOnClickListener(view -> uploadSingleMessage(mChat));
    }

    /**
     * Delete message with confirmation
     */
    private void deleteMessage() {
        ChatLab chatLab = ChatLab.get(ViewMessageActivity.this);
        chatLab.deleteChat(mMessageId);
        Toast.makeText(ViewMessageActivity.this, "Message deleted!", Toast.LENGTH_SHORT).show();
        finish();
    }

    /**
     * Share message content via Android Share Intent
     */
    private void shareMessage() {
        String messageContent = mMessageTextView.getText().toString();
        if (!messageContent.isEmpty()) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, messageContent);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Shared Message");

            // Add image to share if available
            if (mChat.hasImage()) {
                String imagePath = mChat.getImagePath();
                if (!imagePath.startsWith("content://")) {
                    File imageFile = new File(imagePath);
                    if (imageFile.exists()) {
                        Uri imageUri = androidx.core.content.FileProvider.getUriForFile(
                                this,
                                "com.example.chatapplication.fileprovider",
                                imageFile
                        );
                        shareIntent.putExtra(Intent.EXTRA_STREAM, imageUri);
                        shareIntent.setType("*/*");
                        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    }
                }
            }

            Intent chooser = Intent.createChooser(shareIntent, "Share Message via...");
            startActivity(chooser);
        } else {
            Toast.makeText(ViewMessageActivity.this, "No message to share.", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Copy message content to clipboard
     */
    private void copyMessageToClipboard() {
        String messageContent = mMessageTextView.getText().toString();
        if (!messageContent.isEmpty()) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Message", messageContent);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(ViewMessageActivity.this, "Message copied to clipboard!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(ViewMessageActivity.this, "No message to copy.", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Upload single message to Parse/Back4App
     */
    private void uploadSingleMessage(Chat localMessage) {
        Toast.makeText(this, "Uploading message...", Toast.LENGTH_SHORT).show();

        ParseObject onlineMessage = new ParseObject("Message");
        onlineMessage.put("content", localMessage.getMessageContent());
        onlineMessage.put("uuid", localMessage.getId().toString());
        onlineMessage.put("date", localMessage.getDate());
        onlineMessage.put("name", localMessage.getName());

        // Add user if authenticated
        // Uncomment if you have Parse user authentication set up
        // if (ParseUser.getCurrentUser() != null) {
        //     onlineMessage.put("sender", ParseUser.getCurrentUser());
        // }

        if (localMessage.hasImage()) {
            String imagePath = localMessage.getImagePath();

            if (imagePath.startsWith("content://")) {
                // Handle gallery images by converting to file
                uploadImageFromContentUri(onlineMessage, imagePath);
            } else {
                // Handle camera images (file path)
                uploadImageFromFilePath(onlineMessage, imagePath);
            }
        } else {
            // Upload message without image
            uploadMessageWithoutImage(onlineMessage);
        }
    }

    /**
     * Upload image from content URI (gallery images)
     */
    private void uploadImageFromContentUri(ParseObject onlineMessage, String uriString) {
        try {
            Uri imageUri = Uri.parse(uriString);
            InputStream inputStream = getContentResolver().openInputStream(imageUri);

            if (inputStream != null) {
                // Create a temporary file
                File tempFile = createTempImageFile();
                FileOutputStream outputStream = new FileOutputStream(tempFile);

                // Copy URI content to temp file
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }

                inputStream.close();
                outputStream.close();

                // Upload the temp file
                ParseFile parseFile = new ParseFile(tempFile);
                parseFile.saveInBackground(new SaveCallback() {
                    @Override
                    public void done(ParseException e) {
                        if (e == null) {
                            onlineMessage.put("imageFile", parseFile);
                            onlineMessage.saveInBackground(new SaveCallback() {
                                @Override
                                public void done(ParseException e) {
                                    if (e == null) {
                                        Toast.makeText(ViewMessageActivity.this, "Message with image uploaded successfully!", Toast.LENGTH_SHORT).show();
                                    } else {
                                        Toast.makeText(ViewMessageActivity.this, "Error uploading message: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                    }
                                    // Clean up temp file
                                    tempFile.delete();
                                }
                            });
                        } else {
                            Toast.makeText(ViewMessageActivity.this, "Error uploading image: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            tempFile.delete();
                            uploadMessageWithoutImage(onlineMessage);
                        }
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error processing gallery image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            uploadMessageWithoutImage(onlineMessage);
        }
    }

    /**
     * Upload image from file path (camera images)
     */
    private void uploadImageFromFilePath(ParseObject onlineMessage, String imagePath) {
        File imageFile = new File(imagePath);
        if (!imageFile.exists()) {
            Toast.makeText(this, "Image file not found", Toast.LENGTH_SHORT).show();
            uploadMessageWithoutImage(onlineMessage);
            return;
        }

        ParseFile parseFile = new ParseFile(imageFile);
        parseFile.saveInBackground(new SaveCallback() {
            @Override
            public void done(ParseException e) {
                if (e == null) {
                    onlineMessage.put("imageFile", parseFile);
                    onlineMessage.saveInBackground(new SaveCallback() {
                        @Override
                        public void done(ParseException e) {
                            if (e == null) {
                                Toast.makeText(ViewMessageActivity.this, "Message with image uploaded successfully!", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(ViewMessageActivity.this, "Error uploading message: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        }
                    });
                } else {
                    Toast.makeText(ViewMessageActivity.this, "Error uploading image: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    // Upload without image as fallback
                    uploadMessageWithoutImage(onlineMessage);
                }
            }
        });
    }

    /**
     * Upload message without image
     */
    private void uploadMessageWithoutImage(ParseObject onlineMessage) {
        onlineMessage.saveInBackground(new SaveCallback() {
            @Override
            public void done(ParseException e) {
                if (e == null) {
                    Toast.makeText(ViewMessageActivity.this, "Message uploaded successfully!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ViewMessageActivity.this, "Error uploading message: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    /**
     * Create temporary image file for content URI processing
     */
    private File createTempImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "TEMP_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }

    /**
     * Refresh message data when returning from edit screen
     */
    @Override
    protected void onResume() {
        super.onResume();
        Chat updatedChat = ChatLab.get(this).getChat(mMessageId);
        if (updatedChat != null) {
            mChat = updatedChat;
            displayMessageData();
        }
    }
}