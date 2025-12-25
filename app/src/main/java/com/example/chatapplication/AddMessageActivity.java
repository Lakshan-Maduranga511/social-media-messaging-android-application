package com.example.chatapplication;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.Button;
import android.widget.EditText;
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

public class AddMessageActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_SELECT_IMAGE = 2;
    private static final int REQUEST_CAMERA_PERMISSION = 100;
    private static final int REQUEST_STORAGE_PERMISSION = 101;

    private ImageView mCameraIcon;
    private ImageView mGalleryIcon;
    private ImageView mImagePreview;
    private EditText mMessageEditText;
    private Button mSaveButton;
    private View imagePreviewCard;

    private String mCurrentPhotoPath;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_message);

        // Initialize views
        imagePreviewCard = findViewById(R.id.image_preview_card);
        mCameraIcon = findViewById(R.id.camera_icon);
        mGalleryIcon = findViewById(R.id.gallery_icon);
        mImagePreview = findViewById(R.id.message_image_preview);
        mMessageEditText = findViewById(R.id.message_edit_text);
        mSaveButton = findViewById(R.id.save_button);

        // Hide image preview initially
        if (imagePreviewCard != null) {
            imagePreviewCard.setVisibility(View.GONE);
        }

        // Camera icon click
        mCameraIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkCameraPermissionAndTakePhoto();
            }
        });

        // Gallery icon click
        mGalleryIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkStoragePermissionAndSelectPhoto();
            }
        });

        // Save message
        mSaveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String messageContent = mMessageEditText.getText().toString().trim();
                if (messageContent.isEmpty() && mCurrentPhotoPath == null) {
                    Toast.makeText(AddMessageActivity.this, "Cannot save an empty message.", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Save chat with absolute file path
                Chat newChat = new Chat("Me", messageContent, mCurrentPhotoPath);
                ChatLab.get(AddMessageActivity.this).addChat(newChat);

                Toast.makeText(AddMessageActivity.this, "Message saved!", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void checkCameraPermissionAndTakePhoto() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
        } else {
            dispatchTakePictureIntent();
        }
    }

    private void checkStoragePermissionAndSelectPhoto() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            dispatchSelectPictureIntent();
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_STORAGE_PERMISSION);
            } else {
                dispatchSelectPictureIntent();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                dispatchTakePictureIntent();
            } else {
                Toast.makeText(this, "Camera permission required to take photos", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == REQUEST_STORAGE_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                dispatchSelectPictureIntent();
            } else {
                Toast.makeText(this, "Storage permission required to select photos", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void dispatchTakePictureIntent() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error creating image file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
            File picturesDir = new File(getFilesDir(), "pictures");
            if (!picturesDir.exists()) {
                picturesDir.mkdirs();
            }

            String fileName = "IMG_" + System.currentTimeMillis() + ".jpg";
            File destFile = new File(picturesDir, fileName);

            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            if (inputStream == null) {
                Toast.makeText(this, "Cannot access image", Toast.LENGTH_SHORT).show();
                return null;
            }

            FileOutputStream outputStream = new FileOutputStream(destFile);
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            inputStream.close();
            outputStream.close();

            return destFile.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to copy image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
            // Camera image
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

                    Toast.makeText(this, "Photo captured!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error: Photo file not found", Toast.LENGTH_SHORT).show();
                }
            }
        } else if (requestCode == REQUEST_SELECT_IMAGE && data != null && data.getData() != null) {
            // Gallery image - copy to internal storage
            Uri selectedImageUri = data.getData();
            String internalPath = copyImageToInternalStorage(selectedImageUri);

            if (internalPath != null) {
                mCurrentPhotoPath = internalPath;

                // Show the image preview card
                if (imagePreviewCard != null) {
                    imagePreviewCard.setVisibility(View.VISIBLE);
                }
                mImagePreview.setVisibility(View.VISIBLE);

                // Load image with Glide
                Glide.with(this)
                        .load(new File(internalPath))
                        .into(mImagePreview);

                Toast.makeText(this, "Photo selected!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}