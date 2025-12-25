# Contributing to Social Media Messaging Application

Thank you for your interest in contributing to the Social Media Messaging Application! This document provides guidelines and instructions for contributing.

## 📋 Table of Contents

- [Code of Conduct](#code-of-conduct)
- [How Can I Contribute?](#how-can-i-contribute)
- [Development Setup](#development-setup)
- [Coding Standards](#coding-standards)
- [Commit Guidelines](#commit-guidelines)
- [Pull Request Process](#pull-request-process)
- [Testing Guidelines](#testing-guidelines)
- [UI/UX Guidelines](#uiux-guidelines)

## 🤝 Code of Conduct

This project adheres to a code of conduct that all contributors are expected to follow:

- Be respectful and inclusive
- Welcome newcomers and help them learn
- Focus on constructive feedback
- Show empathy towards other community members
- Accept responsibility for mistakes

## 🎯 How Can I Contribute?

### Reporting Bugs

Before creating bug reports, please check existing issues. When creating a bug report, include:

- **Clear title and description**
- **Steps to reproduce** the issue
- **Expected behavior** vs actual behavior
- **Android version** and device model
- **App version**
- **Screenshots or screen recordings** if applicable
- **Logcat output** if available

### Suggesting Enhancements

Enhancement suggestions are tracked as GitHub issues. Include:

- Use a clear and descriptive title
- Provide a detailed description of the proposed feature
- Explain why this enhancement would be useful
- Include mockups or wireframes if applicable
- Consider backward compatibility

### Code Contributions

1. **Fork the repository**
2. **Create a feature branch** from `main`
3. **Make your changes** following the coding standards
4. **Write or update tests** for your changes
5. **Ensure all tests pass**
6. **Update documentation**
7. **Commit your changes** with clear messages
8. **Push to your fork**
9. **Submit a pull request**

## 🛠 Development Setup

### Prerequisites

- JDK 8 or higher
- Android Studio (latest stable version)
- Android SDK (API Level 21-33)
- Git

### Setting Up Your Development Environment

1. **Fork and clone the repository:**
   ```bash
   git clone https://github.com/YOUR_USERNAME/social-media-messaging-android.git
   cd social-media-messaging-android
   ```

2. **Open in Android Studio:**
   - File → Open
   - Navigate to the cloned directory
   - Click OK

3. **Sync Gradle:**
   - Wait for Gradle sync to complete
   - Resolve any dependency issues

4. **Configure Back4App (Optional):**
   - Create a Back4App account
   - Add your credentials in `MyApplication.java`

5. **Build the project:**
   - Build → Make Project

## 📝 Coding Standards

### Java Style Guide

Follow Android's official Java style guide and these conventions:

#### Naming Conventions

- **Classes**: PascalCase (e.g., `MainActivity`, `ChatAdapter`)
- **Methods**: camelCase (e.g., `onCreate`, `loadMessages`)
- **Variables**: camelCase (e.g., `messageList`, `userName`)
- **Constants**: UPPER_SNAKE_CASE (e.g., `MAX_MESSAGE_LENGTH`, `DATABASE_VERSION`)
- **Resources**: snake_case (e.g., `activity_main`, `ic_delete`)
- **Packages**: lowercase (e.g., `com.example.chatapplication`)

#### Code Structure

```java
// Good: Well-structured activity
public class MainActivity extends AppCompatActivity {
    // Constants
    private static final String TAG = "MainActivity";
    private static final int REQUEST_CODE = 100;
    
    // Views
    private RecyclerView recyclerView;
    private ChatAdapter adapter;
    
    // Data
    private List<Chat> chatList;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initializeViews();
        setupRecyclerView();
        loadData();
    }
    
    private void initializeViews() {
        // View initialization
    }
    
    // Other methods...
}
```

#### Method Guidelines

- **Maximum method length**: 40-50 lines
- **One responsibility per method**
- **Use meaningful names**: No ambiguous abbreviations
- **Add JavaDoc comments** for public methods
- **Handle exceptions properly**

```java
/**
 * Loads messages from the database and updates the UI.
 * 
 * @param searchQuery Optional search query to filter messages
 */
private void loadMessages(String searchQuery) {
    chatList = ChatLab.get(this).getChats(searchQuery);
    adapter.updateData(chatList);
}
```

### XML Conventions

#### Layout Files

```xml
<!-- Use descriptive IDs -->
<TextView
    android:id="@+id/textViewMessageTitle"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="@string/message_title"
    android:textSize="16sp"
    android:textColor="@color/text_primary" />
```

#### Drawable Resources

- Use vector drawables when possible
- Follow naming convention: `ic_action_description.xml`
- Examples: `ic_add_message.xml`, `ic_delete.xml`

#### String Resources

```xml
<!-- strings.xml -->
<string name="app_name">Chat Application</string>
<string name="message_deleted">Message deleted successfully</string>
<string name="error_login">Invalid email or password</string>
```

### Design Principles

- **SOLID Principles**: Follow Single Responsibility, Open/Closed, etc.
- **DRY (Don't Repeat Yourself)**: Avoid code duplication
- **KISS (Keep It Simple, Stupid)**: Write simple, clear code
- **Separation of Concerns**: Keep UI, business logic, and data separate

### Error Handling

```java
// Good: Proper error handling
try {
    ChatLab.get(this).deleteChat(chat);
    showToast("Message deleted successfully");
    refreshList();
} catch (SQLException e) {
    Log.e(TAG, "Error deleting message", e);
    showToast("Failed to delete message");
}

// Avoid: Silent failures
try {
    // code
} catch (Exception e) {
    // Empty catch block
}
```

### Resource Management

```java
// Good: Proper resource cleanup
@Override
protected void onDestroy() {
    super.onDestroy();
    if (database != null && database.isOpen()) {
        database.close();
    }
}
```

## 📤 Commit Guidelines

### Commit Message Format

```
<type>(<scope>): <subject>

<body>

<footer>
```

### Types

- **feat**: New feature
- **fix**: Bug fix
- **docs**: Documentation changes
- **style**: Code style changes (formatting, etc.)
- **refactor**: Code refactoring
- **test**: Adding or updating tests
- **chore**: Maintenance tasks
- **ui**: UI/UX changes
- **perf**: Performance improvements

### Examples

```
feat(messages): add search functionality to message list

- Added SearchView to MainActivity
- Implemented filtering logic in ChatAdapter
- Added search icon to toolbar

Closes #45
```

```
fix(database): resolve cursor leak in MessageCursorWrapper

Fixed issue where database cursors were not properly closed,
causing memory leaks and ANR errors.

Fixes #78
```

```
ui(splash): update splash screen design

- Changed background color
- Added app logo
- Improved loading animation

Implements design spec #23
```

## 🔄 Pull Request Process

### Before Submitting

1. ✅ Code follows style guidelines
2. ✅ All tests pass
3. ✅ New tests added for new features
4. ✅ Documentation updated
5. ✅ No merge conflicts
6. ✅ Screenshots included for UI changes

### PR Title Format

Use the same format as commit messages:
```
feat(scope): brief description of changes
```

### PR Description Template

```markdown
## Description
Brief description of what this PR does

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Breaking change
- [ ] Documentation update
- [ ] UI/UX improvement

## Screenshots (if applicable)
[Add screenshots here]

## Testing
- [ ] Unit tests added/updated
- [ ] Instrumentation tests added/updated
- [ ] Manual testing completed
- [ ] Tested on multiple devices/API levels

## Checklist
- [ ] Code follows project style guidelines
- [ ] Self-review completed
- [ ] Comments added for complex code
- [ ] Documentation updated
- [ ] No new warnings generated
- [ ] All existing tests pass
```

## 🧪 Testing Guidelines

### Types of Tests

1. **Unit Tests**: Test individual components
2. **Instrumentation Tests**: Test Android components and UI
3. **Manual Testing**: Test user flows on real devices

### Writing Unit Tests

```java
@Test
public void testChatCreation() {
    // Arrange
    String title = "Test Message";
    String description = "Test Description";
    
    // Act
    Chat chat = new Chat(title, description);
    
    // Assert
    assertEquals(title, chat.getTitle());
    assertEquals(description, chat.getDescription());
    assertNotNull(chat.getDate());
}
```

### Writing Instrumentation Tests

```java
@Test
public void testLoginWithValidCredentials() {
    // Type email
    onView(withId(R.id.editTextEmail))
        .perform(typeText("test@example.com"), closeSoftKeyboard());
    
    // Type password
    onView(withId(R.id.editTextPassword))
        .perform(typeText("password123"), closeSoftKeyboard());
    
    // Click login button
    onView(withId(R.id.buttonLogin))
        .perform(click());
    
    // Verify navigation to main screen
    onView(withId(R.id.recyclerViewMessages))
        .check(matches(isDisplayed()));
}
```

### Test Coverage Goals

- **Minimum 60% code coverage**
- **80%+ coverage** for business logic
- Test **happy paths and edge cases**
- Test **error conditions**

## 🎨 UI/UX Guidelines

### Material Design

- Follow Material Design guidelines
- Use Material Components library
- Maintain consistent spacing and alignment
- Use appropriate elevation and shadows

### Accessibility

- Add content descriptions to all images
- Ensure minimum touch target size (48dp)
- Provide adequate color contrast
- Support TalkBack screen reader

```xml
<!-- Good: Accessible button -->
<ImageButton
    android:id="@+id/buttonDelete"
    android:layout_width="48dp"
    android:layout_height="48dp"
    android:src="@drawable/ic_delete"
    android:contentDescription="@string/delete_message"
    android:background="?attr/selectableItemBackgroundBorderless" />
```

### Responsive Design

- Test on multiple screen sizes
- Use ConstraintLayout for flexibility
- Support both portrait and landscape
- Handle different screen densities

### Performance

- Avoid UI blocking operations
- Use AsyncTask or Coroutines for long operations
- Implement efficient RecyclerView with ViewHolder pattern
- Optimize image loading with Glide

## 📚 Documentation

### JavaDoc Comments

```java
/**
 * Retrieves a chat message by its unique identifier.
 * 
 * @param id The unique identifier of the chat message
 * @return The chat message, or null if not found
 * @throws SQLException if database access fails
 */
public Chat getChat(UUID id) throws SQLException {
    // Implementation
}
```

### README Updates

- Update features list for new functionality
- Add configuration steps for new dependencies
- Update screenshots if UI changes
- Document breaking changes

## 🐛 Debugging Tips

### Using Logcat

```java
private static final String TAG = "MainActivity";

// Verbose: Detailed information
Log.v(TAG, "Detailed debug information");

// Debug: Debug information
Log.d(TAG, "Debug information");

// Info: General information
Log.i(TAG, "User logged in: " + email);

// Warning: Potential issues
Log.w(TAG, "Database slow to respond");

// Error: Errors and exceptions
Log.e(TAG, "Failed to load messages", exception);
```

### Android Studio Debugger

- Set breakpoints strategically
- Use conditional breakpoints
- Inspect variable values
- Step through code execution

## 🤔 Questions?

If you have questions:
- Check existing issues and pull requests
- Open an issue with the `question` label
- Reach out to maintainers

## 🙏 Thank You!

Your contributions help make this project better for everyone. Thank you for taking the time to contribute!

---

**Note**: These guidelines may evolve over time. Please check back periodically for updates.