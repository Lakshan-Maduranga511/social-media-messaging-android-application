package com.example.chatapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

//import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.SaveCallback;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import de.hdodenhof.circleimageview.CircleImageView;

public class MainActivity extends AppCompatActivity {

    private RecyclerView mChatRecyclerView;
    private ChatAdapter mAdapter;
    private FloatingActionButton mNewMessageFab;
    private EditText mSearchEditText;
    private ImageView mClearSearchIcon;
    private ImageView mUploadGroupButton;
    private List<Chat> mAllChats;
    private Set<Chat> mSelectedChats;
    private ImageView mDeleteGroupButton;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mChatRecyclerView = findViewById(R.id.chat_recycler_view);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setReverseLayout(true);
        layoutManager.setStackFromEnd(true);
        mChatRecyclerView.setLayoutManager(layoutManager);

        mSearchEditText = findViewById(R.id.search_edit_text);
        mClearSearchIcon = findViewById(R.id.clear_search_icon);
        mUploadGroupButton = findViewById(R.id.upload_group_button);

        mSelectedChats = new HashSet<>();

        mNewMessageFab = findViewById(R.id.fab_new_message);
        mNewMessageFab.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, AddMessageActivity.class);
            startActivity(intent);
        });

        mSearchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().toLowerCase();
                filterChats(query);
                mClearSearchIcon.setVisibility(query.length() > 0 ? View.VISIBLE : View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        mClearSearchIcon.setOnClickListener(v -> mSearchEditText.setText(""));

        mUploadGroupButton.setOnClickListener(v -> {
            if (!mSelectedChats.isEmpty()) {
                uploadGroupOfMessages(new ArrayList<>(mSelectedChats));
                Toast.makeText(MainActivity.this, "Uploading " + mSelectedChats.size() + " messages...", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(MainActivity.this, "No messages selected to upload.", Toast.LENGTH_SHORT).show();
            }
        });

        mDeleteGroupButton = findViewById(R.id.delete_group_button);
        mDeleteGroupButton.setOnClickListener(v -> {
            if (!mSelectedChats.isEmpty()) {
                deleteGroupOfMessages(new ArrayList<>(mSelectedChats));
            } else {
                Toast.makeText(MainActivity.this, "No messages selected to delete.", Toast.LENGTH_SHORT).show();
            }
        });


        mAllChats = ChatLab.get(this).getChats();
        updateUI(mAllChats);
    }

    @Override
    protected void onResume() {
        super.onResume();
        mAllChats = ChatLab.get(this).getChats();
        updateUI(mAllChats);
    }

    private void updateUI(List<Chat> chats) {
        if (mAdapter == null) {
            mAdapter = new ChatAdapter(chats, mSelectedChats);
            mChatRecyclerView.setAdapter(mAdapter);
        } else {
            mAdapter.setChats(chats);
        }
        if (!chats.isEmpty()) {
            mChatRecyclerView.scrollToPosition(chats.size() - 1);
        }

        // Show/hide upload button based on selection
        mUploadGroupButton.setVisibility(mSelectedChats.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void filterChats(String query) {
        List<Chat> filteredList = new ArrayList<>();
        if (query.isEmpty()) {
            filteredList.addAll(mAllChats);
        } else {
            for (Chat chat : mAllChats) {
                String name = chat.getName() != null ? chat.getName().toLowerCase() : "";
                String lastMessage = chat.getLastMessage() != null ? chat.getLastMessage().toLowerCase() : "";
                String content = chat.getMessageContent() != null ? chat.getMessageContent().toLowerCase() : "";

                if (name.contains(query) || lastMessage.contains(query) || content.contains(query)) {
                    filteredList.add(chat);
                }
            }
        }
        updateUI(filteredList);
    }

    private void uploadGroupOfMessages(List<Chat> localMessages) {
        List<ParseObject> parseObjects = new ArrayList<>();
        for (Chat localMessage : localMessages) {
            ParseObject onlineMessage = new ParseObject("Message");
            onlineMessage.put("content", localMessage.getMessageContent());
            onlineMessage.put("uuid", localMessage.getId().toString());
            // Uncomment if you have Parse user authentication set up
            // onlineMessage.put("sender", ParseUser.getCurrentUser());
            parseObjects.add(onlineMessage);
        }

        ParseObject.saveAllInBackground(parseObjects, new SaveCallback() {
            @Override
            public void done(ParseException e) {
                if (e == null) {
                    Toast.makeText(MainActivity.this, "Group of messages uploaded successfully!", Toast.LENGTH_SHORT).show();
                    // Clear selection and refresh UI after successful upload
                    mSelectedChats.clear();
                    updateUI(mAllChats);
                } else {
                    Toast.makeText(MainActivity.this, "Error uploading messages: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    // Logout functionality - properly placed inside the class
    private void logoutUser() {
        // Logout from SQLite database
        UserLab userLab = UserLab.get(this);
        userLab.logoutCurrentUser();

        // Clear SharedPreferences
        SharedPreferences.Editor editor = getSharedPreferences("app_prefs", MODE_PRIVATE).edit();
        editor.putBoolean("isLoggedIn", false);
        editor.remove("loggedInUserId");
        editor.apply();

        // Navigate back to login
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void deleteGroupOfMessages(List<Chat> selectedMessages) {
        ChatLab chatLab = ChatLab.get(this);

        for (Chat chat : selectedMessages) {
            chatLab.deleteChat(chat.getId());
        }

        mSelectedChats.clear();
        mAllChats = ChatLab.get(this).getChats();
        updateUI(mAllChats);

        mDeleteGroupButton.setVisibility(View.GONE);
        mUploadGroupButton.setVisibility(View.GONE);

        Toast.makeText(MainActivity.this, "Selected messages deleted successfully!", Toast.LENGTH_SHORT).show();
    }


    // ChatHolder class
    private class ChatHolder extends RecyclerView.ViewHolder implements View.OnClickListener, View.OnLongClickListener {
        private Chat mChat;
        private TextView mNameTextView;
        private TextView mLastMessageTextView;
        private CircleImageView mProfileImage;
        private View mItemView;
        private Set<Chat> mSelectedChats;

        public ChatHolder(@NonNull View itemView, Set<Chat> selectedChats) {
            super(itemView);
            mItemView = itemView;
            mSelectedChats = selectedChats;
            itemView.setOnClickListener(this);
            itemView.setOnLongClickListener(this);
            mNameTextView = itemView.findViewById(R.id.chat_name_text_view);
            mLastMessageTextView = itemView.findViewById(R.id.chat_last_message_text_view);
            mProfileImage = itemView.findViewById(R.id.chat_profile_image);
        }

        public void bindChat(Chat chat) {
            mChat = chat;
            mNameTextView.setText(chat.getName() != null ? chat.getName() : "Unknown");
            mLastMessageTextView.setText(chat.getLastMessage() != null ? chat.getLastMessage() : "No message");

            if (mSelectedChats.contains(mChat)) {
                mItemView.setBackgroundColor(Color.LTGRAY);
            } else {
                mItemView.setBackgroundColor(Color.TRANSPARENT);
            }
        }

        @Override
        public void onClick(View v) {
            if (!mSelectedChats.isEmpty()) {
                toggleSelection();
            } else {
                Intent intent = ViewMessageActivity.newIntent(MainActivity.this, mChat.getId());
                startActivity(intent);
            }
        }

        @Override
        public boolean onLongClick(View v) {
            toggleSelection();
            return true;
        }

        private void toggleSelection() {
            if (mSelectedChats.contains(mChat)) {
                mSelectedChats.remove(mChat);
                mItemView.setBackgroundColor(Color.TRANSPARENT);
            } else {
                mSelectedChats.add(mChat);
                mItemView.setBackgroundColor(Color.LTGRAY);
            }
            mAdapter.notifyDataSetChanged();
            int visibility = mSelectedChats.isEmpty() ? View.GONE : View.VISIBLE;
            mUploadGroupButton.setVisibility(visibility);
            mDeleteGroupButton.setVisibility(visibility);

        }
    }

    private class ChatAdapter extends RecyclerView.Adapter<ChatHolder> {
        private List<Chat> mChats;
        private Set<Chat> mSelectedChats;

        public ChatAdapter(List<Chat> chats, Set<Chat> selectedChats) {
            mChats = chats;
            mSelectedChats = selectedChats;
        }

        public void setChats(List<Chat> chats) {
            mChats = chats;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ChatHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater layoutInflater = LayoutInflater.from(MainActivity.this);
            View view = layoutInflater.inflate(R.layout.list_item_chat, parent, false);
            return new ChatHolder(view, mSelectedChats);
        }

        @Override
        public void onBindViewHolder(@NonNull ChatHolder holder, int position) {
            Chat chat = mChats.get(position);
            holder.bindChat(chat);
        }

        @Override
        public int getItemCount() {
            return mChats.size();
        }
    }
}