package com.example.chatapplication;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class EditMessageActivity extends AppCompatActivity {

    private static final String EXTRA_MESSAGE_ID = "com.example.chatapplication.message_id";
    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_SELECT_IMAGE = 2;
    private static final int REQUEST_CAMERA_PERMISSION = 100;
    private static final int REQUEST_STORAGE_PERMISSION = 101;

    private ImageView mCloseButton;
    private EditText mMessageTextInput;
    private Button mCancelButton;
    private Button mUpdateButton;
    private ImageView mCameraIcon;
    private ImageView mGalleryIcon;
    private ImageView mImagePreview;
    private View imagePreviewCard;

    private UUID mMessageId;
    private Chat mChat;
    private String mCurrentPhotoPath;

    public static Intent newIntent(Context packageContext, UUID messageId) {
        Intent intent = new Intent(packageContext, EditMessageActivity.class);
        intent.putExtra(EXTRA_MESSAGE_ID, messageId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_message);

        mMessageId = (UUID) getIntent().getSerializableExtra(EXTRA_MESSAGE_ID);

        if (mMessageId == null) {
            Toast.makeText(this, "Error: Message ID not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        mChat = ChatLab.get(this).getChat(mMessageId);

        if (mChat == null) {
            Toast.makeText(this, "Error: Message not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize UI elements
        mCloseButton = findViewById(R.id.close_button);
        mMessageTextInput = findViewById(R.id.message_text_input);
        mCancelButton = findViewById(R.id.cancel_button);
        mUpdateButton = findViewById(R.id.update_button);
        imagePreviewCard = findViewById(R.id.image_preview_card);
        mCameraIcon = findViewById(R.id.camera_icon);
        mGalleryIcon = findViewById(R.id.gallery_icon);
        mImagePreview = findViewById(R.id.message_image_preview);

        // Populate existing message data
        mMessageTextInput.setText(mChat.getMessageContent());
        mCurrentPhotoPath = mChat.getImagePath();

        // Display existing image if available
        if (mChat.hasImage() && mImagePreview != null) {
            // Show the image preview card
            if (imagePreviewCard != null) {
                imagePreviewCard.setVisibility(View.VISIBLE);
            }
            mImagePreview.setVisibility(View.VISIBLE);

            String imagePath = mChat.getImagePath();

            if (imagePath.startsWith("content://")) {
                Glide.with(this)
                        .load(Uri.parse(imagePath))
                        .into(mImagePreview);
            } else {
                File imageFile = new File(imagePath);
                if (imageFile.exists()) {
                    Glide.with(this)
                            .load(imageFile)
                            .into(mImagePreview);
                } else {
                    Toast.makeText(this, "Image file not found", Toast.LENGTH_SHORT).show();
                }
            }
        } else {
            // Hide image preview if no image
            if (imagePreviewCard != null) {
                imagePreviewCard.setVisibility(View.GONE);
            }
        }

        // Click listeners
        mCloseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        mCancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        mCameraIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkCameraPermissionAndTakePhoto();
            }
        });

        mGalleryIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkStoragePermissionAndSelectPhoto();
            }
        });

        mUpdateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String updatedMessage = mMessageTextInput.getText().toString().trim();

                if (updatedMessage.isEmpty()) {
                    Toast.makeText(EditMessageActivity.this, "Message cannot be empty", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Update message with new content and photo
                mChat.setMessageContent(updatedMessage);
                mChat.setImagePath(mCurrentPhotoPath);
                updateChatInDatabase(mChat);

                Toast.makeText(EditMessageActivity.this, "Message updated!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(EditMessageActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    private void checkCameraPermissionAndTakePhoto() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION);
        } else {
            dispatchTakePictureIntent();
        }
    }

    private void checkStoragePermissionAndSelectPhoto() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            dispatchSelectPictureIntent();
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        REQUEST_STORAGE_PERMISSION);
            } else {
                dispatchSelectPictureIntent();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        switch (requestCode) {
            case REQUEST_CAMERA_PERMISSION:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    dispatchTakePictureIntent();
                } else {
                    Toast.makeText(this, "Camera permission is required to take photos", Toast.LENGTH_LONG).show();
                }
                break;

            case REQUEST_STORAGE_PERMISSION:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    dispatchSelectPictureIntent();
                } else {
                    Toast.makeText(this, "Storage permission is required to select photos", Toast.LENGTH_LONG).show();
                }
                break;
        }
    }

    private void dispatchTakePictureIntent() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                ex.printStackTrace();
                Toast.makeText(this, "Error creating image file: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }

            if (photoFile != null) {
                Uri photoUri = FileProvider.getUriForFile(this,
                        "com.example.chatapplication.fileprovider",
                        photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
            }
        } else {
            Toast.makeText(this, "No camera app available", Toast.LENGTH_SHORT).show();
        }
    }

    private void dispatchSelectPictureIntent() {
        Intent selectPictureIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        if (selectPictureIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(selectPictureIntent, REQUEST_SELECT_IMAGE);
        } else {
            Toast.makeText(this, "No gallery app available", Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws IOException {
        // Create image file name
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "IMG_" + timeStamp + "_";

        // Use internal storage
        File storageDir = new File(getFilesDir(), "pictures");
        if (!storageDir.exists()) {
            storageDir.mkdirs();
        }

        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        mCurrentPhotoPath = image.getAbsolutePath();
        return image;
    }

    private String copyImageToInternalStorage(Uri imageUri) {
        try {
            String fileName = "IMG_" + System.currentTimeMillis() + ".jpg";
            File picturesDir = new File(getFilesDir(), "pictures");
            if (!picturesDir.exists()) {
                picturesDir.mkdirs();
            }

            File destinationFile = new File(picturesDir, fileName);
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            if (inputStream == null) {
                Toast.makeText(this, "Cannot access image", Toast.LENGTH_SHORT).show();
                return null;
            }

            FileOutputStream outputStream = new FileOutputStream(destinationFile);
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            inputStream.close();
            outputStream.close();

            return destinationFile.getAbsolutePath();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error copying image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK) {
            return;
        }

        if (requestCode == REQUEST_IMAGE_CAPTURE) {
            // Camera photo
            if (mCurrentPhotoPath != null) {
                File photoFile = new File(mCurrentPhotoPath);
                if (photoFile.exists()) {
                    // Show the image preview card
                    if (imagePreviewCard != null) {
                        imagePreviewCard.setVisibility(View.VISIBLE);
                    }
                    mImagePreview.setVisibility(View.VISIBLE);

                    // Load image with Glide
                    Glide.with(this)
                            .load(photoFile)
                            .into(mImagePreview);

                    Toast.makeText(this, "Photo captured successfully!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error: Photo file not found", Toast.LENGTH_SHORT).show();
                }
            }
        } else if (requestCode == REQUEST_SELECT_IMAGE && data != null) {
            // Gallery photo - copy to internal storage
            Uri selectedImageUri = data.getData();
            if (selectedImageUri != null) {
                String internalImagePath = copyImageToInternalStorage(selectedImageUri);

                if (internalImagePath != null) {
                    mCurrentPhotoPath = internalImagePath;

                    // Show the image preview card
                    if (imagePreviewCard != null) {
                        imagePreviewCard.setVisibility(View.VISIBLE);
                    }
                    mImagePreview.setVisibility(View.VISIBLE);

                    // Load image with Glide
                    Glide.with(this)
                            .load(new File(internalImagePath))
                            .into(mImagePreview);

                    Toast.makeText(this, "Photo selected and saved!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void updateChatInDatabase(Chat chat) {
        ChatLab chatLab = ChatLab.get(this);
        chatLab.deleteChat(chat.getId());
        chatLab.addChat(chat);
    }
}