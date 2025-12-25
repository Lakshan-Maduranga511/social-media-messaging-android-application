# Social Media Messaging Application

An Android social media messaging application that allows users to create, manage, and share messages with offline capabilities. The app features local SQLite storage for offline functionality and cloud synchronization with Back4App for seamless online backup and sharing.

## 📋 Table of Contents

- [Features](#features)
- [Technologies Used](#technologies-used)
- [Architecture](#architecture)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Configuration](#configuration)
- [Usage](#usage)
- [Project Structure](#project-structure)
- [Testing](#testing)
- [Contributing](#contributing)
- [License](#license)
- [Author](#author)

## ✨ Features

### Core Functionality
- **User Authentication**: Secure login and registration system with password validation
- **Message Management**: Create, read, update, and delete (CRUD) operations for messages
- **Offline Support**: Full offline functionality with local SQLite database storage
- **Image Attachments**: Add photos from gallery or capture new images using camera
- **Search Functionality**: Search messages by keywords with highlighted matches
- **Cloud Sync**: Upload messages to Back4App cloud platform for backup and sharing
- **Share Messages**: Share messages via Android Intent (email, social media, etc.)
- **Bulk Operations**: Select and delete multiple messages at once

### User Experience
- **Splash Screen**: Professional welcome screen with smooth transitions
- **Intuitive UI**: Material Design components for modern user experience
- **Message List**: Scrollable RecyclerView with efficient data handling
- **Detailed View**: View individual messages with full details and options
- **Edit Mode**: Seamlessly edit existing messages with image replacement
- **Responsive Design**: Optimized for various screen sizes and orientations

## 🛠 Technologies Used

### Core Technologies
- **Language**: Java
- **IDE**: Android Studio
- **Android SDK**: API Level 21-33 (Android 5.0 Lollipop to Android 13)
- **Min SDK**: 21 (Android 5.0)
- **Target SDK**: 33 (Android 13)
- **Build System**: Gradle 8.1.2

### Libraries & Dependencies
- **AndroidX AppCompat** (1.6.1): Backward compatibility
- **Material Components** (1.9.0): Material Design UI components
- **ConstraintLayout** (2.1.4): Flexible layout design
- **RecyclerView** (1.3.0): Efficient list display
- **CardView** (1.0.0): Card-style UI components
- **Parse SDK** (1.24.2): Back4App cloud integration
- **OkHttp** (4.8.1): HTTP client and logging
- **CircleImageView** (3.1.0): Circular image views
- **Glide** (4.13.2): Image loading and caching
- **JUnit** (4.13.2): Unit testing framework
- **Espresso** (3.5.1): UI testing framework

### Database
- **Local Storage**: SQLite for offline data persistence
- **Cloud Storage**: Back4App for online synchronization

## 🏗 Architecture

### Design Patterns
- **MVC Pattern**: Model-View-Controller architecture
- **Singleton Pattern**: Database helper and lab classes
- **Cursor Wrapper Pattern**: Efficient database queries
- **Adapter Pattern**: RecyclerView data binding

### Database Schema

#### Messages Table
- `_id`: Primary key (auto-increment)
- `uuid`: Unique identifier (TEXT)
- `title`: Message title (TEXT)
- `description`: Message content (TEXT)
- `date`: Creation date (TEXT)
- `image_path`: Local image path (TEXT)

#### Users Table
- `_id`: Primary key (auto-increment)
- `uuid`: Unique identifier (TEXT)
- `email`: User email (TEXT)
- `password`: Hashed password (TEXT)

### Key Classes
- **Models**: `Chat`, `User` - Domain models
- **Database Helpers**: `MessageBaseHelper`, `ChatLab`, `UserLab`
- **Activities**: `MainActivity`, `AddMessageActivity`, `EditMessageActivity`, `ViewMessageActivity`
- **Authentication**: `LoginActivity`, `SignupActivity`
- **Utilities**: `MessageCursorWrapper`, `UserCursorWrapper`

## 📦 Prerequisites

### Required Software
- **Java Development Kit (JDK)**: JDK 8 or higher
- **Android Studio**: Latest stable version (recommended)
- **Android SDK**: API Level 21-33
- **Gradle**: 8.1.2 (automatically handled by Android Studio)

### Hardware Requirements
- **For Development**:
  - Minimum 8GB RAM (16GB recommended)
  - 4GB free disk space
  - Intel i5 or equivalent processor

- **For Testing**:
  - Android device running Android 5.0 or higher
  - OR Android Emulator with API Level 21+

## 🚀 Installation

### 1. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/social-media-messaging-android.git
cd social-media-messaging-android
```

### 2. Open in Android Studio

1. Launch **Android Studio**
2. Select **File** → **Open**
3. Navigate to the cloned `social-media-messaging-android` folder
4. Click **OK** to open the project
5. Wait for Gradle sync to complete

### 3. Configure Back4App (Optional)

If you want cloud sync functionality:

1. Create a free account at [Back4App](https://www.back4app.com)
2. Create a new app in Back4App dashboard
3. Get your Application ID and Client Key
4. Open `MyApplication.java`
5. Add your Back4App credentials:

```java
Parse.initialize(new Parse.Configuration.Builder(this)
    .applicationId("YOUR_APPLICATION_ID")
    .clientKey("YOUR_CLIENT_KEY")
    .server("https://parseapi.back4app.com")
    .build()
);
```

### 4. Build the Project

**Using Android Studio:**
- Click **Build** → **Make Project** (or press `Ctrl+F9`)
- Wait for build to complete

**Using Command Line:**
```bash
./gradlew build
```

## ⚙️ Configuration

### File Provider Setup

The app uses FileProvider for secure image sharing. Configuration is in `file_paths.xml`:

```xml
<paths>
    <external-files-path name="images" path="Pictures" />
    <cache-path name="cache" path="." />
</paths>
```

### Permissions

Required permissions in `AndroidManifest.xml`:
- `CAMERA`: For capturing photos
- `READ_EXTERNAL_STORAGE`: For accessing gallery
- `WRITE_EXTERNAL_STORAGE`: For saving images
- `INTERNET`: For Back4App sync

## 💻 Usage

### Running the Application

**Using Android Studio:**
1. Connect an Android device via USB (with USB debugging enabled)
   OR start an Android Emulator
2. Click the **Run** button (green play icon) or press `Shift+F10`
3. Select your device/emulator
4. Wait for app to install and launch

**Using Command Line:**
```bash
./gradlew installDebug
```

### User Flow

1. **Splash Screen**: App launches with welcome message
2. **Authentication**: 
   - Login with existing credentials
   - Register a new account
3. **Home Screen**: View all saved messages
4. **Create Message**: Tap the + button to add a new message
5. **View Message**: Tap any message to see full details
6. **Edit Message**: Tap edit icon to modify message
7. **Delete Message**: Select messages and tap delete
8. **Search**: Use search bar to find specific messages
9. **Share**: Share messages via email, social media, etc.
10. **Upload**: Sync messages to Back4App cloud

## 📁 Project Structure

```
social-media-messaging-android/
│
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/chatapplication/
│   │   │   │   ├── AddMessageActivity.java      # Add new message
│   │   │   │   ├── Chat.java                    # Message model
│   │   │   │   ├── ChatLab.java                 # Message database manager
│   │   │   │   ├── EditMessageActivity.java     # Edit existing message
│   │   │   │   ├── LoginActivity.java           # User login
│   │   │   │   ├── MainActivity.java            # Main message list
│   │   │   │   ├── MessageBaseHelper.java       # SQLite helper
│   │   │   │   ├── MessageCursorWrapper.java    # Database cursor wrapper
│   │   │   │   ├── MessageDbSchema.java         # Message table schema
│   │   │   │   ├── MyApplication.java           # App initialization
│   │   │   │   ├── SignupActivity.java          # User registration
│   │   │   │   ├── SplashActivity.java          # Welcome screen
│   │   │   │   ├── User.java                    # User model
│   │   │   │   ├── UserCursorWrapper.java       # User cursor wrapper
│   │   │   │   ├── UserDbSchema.java            # User table schema
│   │   │   │   ├── UserLab.java                 # User database manager
│   │   │   │   └── ViewMessageActivity.java     # View message details
│   │   │   │
│   │   │   ├── res/
│   │   │   │   ├── drawable/                    # Icons and drawables
│   │   │   │   ├── layout/                      # XML layouts
│   │   │   │   │   ├── activity_main.xml
│   │   │   │   │   ├── activity_add_message.xml
│   │   │   │   │   ├── activity_edit_message.xml
│   │   │   │   │   ├── activity_view_message.xml
│   │   │   │   │   ├── activity_login.xml
│   │   │   │   │   ├── activity_signup.xml
│   │   │   │   │   ├── activity_splash.xml
│   │   │   │   │   └── list_item_chat.xml
│   │   │   │   ├── values/                      # Strings, colors, themes
│   │   │   │   ├── mipmap/                      # App icons
│   │   │   │   └── xml/                         # File paths config
│   │   │   │
│   │   │   └── AndroidManifest.xml              # App manifest
│   │   │
│   │   ├── androidTest/                         # Instrumentation tests
│   │   └── test/                                # Unit tests
│   │
│   ├── build.gradle                             # Module-level Gradle
│   └── proguard-rules.pro                       # ProGuard configuration
│
├── gradle/                                      # Gradle wrapper
├── build.gradle                                 # Project-level Gradle
├── settings.gradle                              # Gradle settings
├── gradlew                                      # Gradle wrapper (Unix)
├── gradlew.bat                                  # Gradle wrapper (Windows)
└── README.md                                    # This file
```

## 🧪 Testing

### Running Tests

**Unit Tests:**
```bash
./gradlew test
```

**Instrumentation Tests:**
```bash
./gradlew connectedAndroidTest
```

**Using Android Studio:**
1. Right-click on test class
2. Select **Run 'TestClassName'**

### Test Cases Covered

The application includes 12 comprehensive test cases:
- TC-01: Login with correct credentials
- TC-02: Login with incorrect credentials
- TC-03: Password matching validation
- TC-04: User registration
- TC-05: Create new message
- TC-06: Edit existing message
- TC-07: Delete message
- TC-08: Search messages
- TC-09: Share message
- TC-10: Upload to Back4App
- TC-11: View message details
- TC-12: Delete multiple messages

## 📊 Design Diagrams

The project includes comprehensive UML diagrams:
- **Use Case Diagram**: User interactions and system features
- **Class Diagram**: Database structure and relationships
- **Activity Diagram**: Application flow and navigation

## 🤝 Contributing

Contributions are welcome! Please follow these guidelines:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

### Coding Standards
- Follow Java naming conventions
- Add comments for complex logic
- Write unit tests for new features
- Update documentation as needed
- Use Material Design guidelines for UI

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👤 Author

**M.L.M. Lakshan Perera**

## 🙏 Acknowledgments


- Android Developer Community
- Back4App for cloud infrastructure
- Material Design team for UI components

## 📞 Support

For issues, questions, or suggestions:
- Open an issue in the GitHub repository
- Contact via university email

---

**Note**: This project was developed as part of an academic assessment to demonstrate mobile application development skills including database management, cloud integration, UI/UX design, and comprehensive testing.