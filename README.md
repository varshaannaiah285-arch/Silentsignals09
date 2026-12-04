# Silent Signals – Non-Verbal Communication Assistant

**Silent Signals** is a Java OOPS web application designed to help individuals with speech difficulties express emotions, basic needs, requests, and greetings through visual pictogram cards, speech synthesis, personalised user accounts, and H2 database persistence.

---

## 1. Key Features

- **Public Landing Page (`/`)**: Introduces Silent Signals, explains how it works, includes an interactive communication-board preview, highlights accessibility features, and routes users to Sign Up or Login.
- **Authentication & Personalised Accounts (`/register`, `/login`)**:
  - BCrypt password hashing (`jBCrypt`), input validation, and `HttpOnly` random session tokens.
  - Protected dashboard (`/app`) with strict per-user data isolation.
- **Interactive Communication Board (`/app`)**:
  - **4 Color-Coded Categories:** Emotions, Basic Needs, Requests, Greetings.
  - **Sequential Message Builder:** Tap cards in order, remove individual chips, Undo, Clear, Speak via Web Speech API, or Save with a custom title.
  - **Custom Cards & Keyboard:** Type one-off phrases or create/delete reusable custom cards persisted per user.
  - **Saved Messages:** Save, speak, reload, and delete user-owned phrases.
  - **Accessibility Preferences:** Display name, voice speed (`0.6x–1.4x`), extra-large cards, high-contrast borders, auto-speak on tap, intro banner visibility, and Change Password.

---

## 2. Technology Stack

| Layer | Technology | Role |
| :--- | :--- | :--- |
| **Backend & OOPS** | Java 21 (JDK Standard Library + `HttpServer`) | Domain model, REST endpoints, protected routing |
| **Authentication** | `jBCrypt 0.4` + `SecureRandom` SHA-256 sessions | Password hashing and `HttpOnly` cookie sessions |
| **Database** | Embedded H2 (`h2-2.3.232.jar`) via JDBC | Persistent relational storage for users, preferences, cards, saved messages |
| **Frontend** | HTML5, CSS3, Vanilla JavaScript + Web Speech API | Landing page, Login/Sign Up, protected AAC dashboard |

---

## 3. Java OOPS Architecture

```mermaid
classDiagram
    class Speakable {
        <<interface>>
        +getSpokenText() String
        +getDisplaySummary() String
    }
    class CommunicationCard {
        <<abstract>>
        -String id
        -String label
        -String iconKey
        -String categoryId
        -boolean custom
        +formatForMessage()* String
        +getCardColor()* String
        +getCardType()* String
        +getBehaviorTag()* String
    }
    Speakable <|.. CommunicationCard
    Speakable <|.. Message
    CommunicationCard <|-- EmotionCard
    CommunicationCard <|-- NeedCard
    CommunicationCard <|-- RequestCard
    CommunicationCard <|-- GreetingCard
    Category o-- CommunicationCard
    Message o-- CommunicationCard
    MessageService --> Category
    MessageService --> Message
    MessageService --> UserRepository
    AuthService --> UserRepository
```

- **Abstraction:** `Speakable` interface and abstract `CommunicationCard`.
- **Encapsulation:** Private validated fields in `User`, `UserPreferences`, `CommunicationCard`, `Category`, `Message`, and `MessageService` with `Collections.unmodifiableList(...)`.
- **Inheritance:** `EmotionCard`, `NeedCard`, `RequestCard`, and `GreetingCard` extend `CommunicationCard`.
- **Polymorphism:** Runtime overriding (`formatForMessage()` dispatched dynamically in `Message.buildCombinedMessage()`) and compile-time overloading (`saveCurrentMessage(userId)` vs `saveCurrentMessage(userId, title)`).

---

## 4. Database Schema (Embedded H2)

- `users` (`id`, `full_name`, `email` UNIQUE, `password_hash`, `created_at`)
- `user_preferences` (`user_id` PK/FK, `profile_name`, `speech_rate`, `large_cards`, `high_contrast`, `auto_speak_card`, `show_intro`)
- `custom_cards` (`id`, `user_id` FK, `category_id`, `label`, `icon_key`, `created_at`)
- `saved_messages` (`id`, `user_id` FK, `title`, `created_at_label`, `created_at`)
- `saved_message_items` (`id`, `saved_message_id` FK, `position_order`, `card_id`, `category_id`, `label`, `icon_key`, `custom_flag`)
- `user_sessions` (`token_hash`, `user_id` FK, `expires_at`)

### Optional Environment Variables
No secrets are hardcoded. For custom deployments you may set:
- `SILENT_SIGNALS_SESSION_SECRET` (defaults to a secure random key generated on startup)
- `SILENT_SIGNALS_DB_URL` (defaults to `jdbc:h2:./data/silentsignals`)
- `SILENT_SIGNALS_DB_USER` / `SILENT_SIGNALS_DB_PASSWORD`

---

## 5. How to Run Locally

### Quick Start (Windows)
```powershell
.\run.bat
```

### Manual Compile, Test & Run
```powershell
javac -cp "lib/*" -d out src\com\silentsignals\model\*.java src\com\silentsignals\db\*.java src\com\silentsignals\service\*.java src\com\silentsignals\web\*.java src\com\silentsignals\test\*.java src\com\silentsignals\Main.java
java -cp "out;lib/*" com.silentsignals.test.SilentSignalsTest
java -cp "out;lib/*" com.silentsignals.Main 8080
```
Open **http://localhost:8080/** to view the landing page, sign up, log in, and launch your personalised communication board.
