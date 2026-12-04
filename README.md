# Silent Signals – Non-Verbal Communication Assistant

**Silent Signals** is a beginner-friendly Java OOPS micro project designed to help people who have difficulty speaking express their emotions, basic needs, requests, and greetings using colorful visual pictogram cards and text-to-speech output.

---

## 1. Project Overview

- **Target Users:** Individuals with temporary or permanent speech difficulties (AAC – Augmentative and Alternative Communication).
- **Core Idea:** Tap visual cards across four color-coded categories to build a sequence of words in the top message bar. The Java backend combines the selected cards into a natural sentence, which can be spoken aloud using the browser's Speech Synthesis API or saved for quick reuse during the session.

---

## 2. Technology Stack

| Layer | Technology | Role |
| :--- | :--- | :--- |
| **Backend Logic & OOPS** | Java 21 (JDK Standard Library) | Domain model (`CommunicationCard`, subclasses, `MessageService`) and built-in `HttpServer` |
| **Frontend Structure** | HTML5 | Accessible communication board, message bar, keyboard, saved messages, settings |
| **Styling** | CSS3 (Responsive Grid & Flexbox) | Soft pastel category colors, high-contrast options, mobile & laptop responsiveness |
| **Client Interaction** | Vanilla JavaScript (`fetch` + Web Speech API) | Communicates with Java REST endpoints and speaks messages aloud |
| **Data Storage** | In-Memory Collections (`LinkedHashMap`, `ArrayList`) | Zero database setup required |

---

## 3. Project Structure

```text
silent-signals/
├── src/com/silentsignals/
│   ├── Main.java                       # Entry point; starts the Java HTTP server
│   ├── model/
│   │   ├── Speakable.java              # Interface (Abstraction)
│   │   ├── CommunicationCard.java      # Abstract base class (Abstraction + Encapsulation)
│   │   ├── EmotionCard.java            # Subclass for Emotions (Yellow)
│   │   ├── NeedCard.java               # Subclass for Basic Needs (Green)
│   │   ├── RequestCard.java            # Subclass for Requests (Blue)
│   │   ├── GreetingCard.java           # Subclass for Greetings (Pink)
│   │   ├── Category.java               # Encapsulated category metadata and card list
│   │   └── Message.java                # Combines selected cards polymorphically
│   ├── service/
│   │   └── MessageService.java         # Manages cards, categories, active & saved messages
│   ├── web/
│   │   ├── JsonUtil.java               # Zero-dependency JSON serializer & parser
│   │   └── SilentSignalsServer.java    # Built-in JDK HttpServer for static UI & REST API
│   └── test/
│       └── SilentSignalsTest.java      # Automated OOPS & MessageService verification tests
├── web/
│   ├── index.html                      # Application UI structure
│   ├── styles.css                      # Pastel AAC theme & responsive layout
│   └── app.js                          # Frontend state, API calls, SVG icons, TTS
├── run.bat                             # One-click Windows compile & launch script
└── README.md                           # Project documentation
```

---

## 4. How All 4 OOPS Concepts Are Implemented

### 1. Abstraction
- **`Speakable.java`** is an interface declaring `getSpokenText()` and `getDisplaySummary()`.
- **`CommunicationCard.java`** is an `abstract class` implementing `Speakable`. It defines the shared template and declares abstract methods `formatForMessage()`, `getCardColor()`, `getCardType()`, and `getBehaviorTag()` that every subclass must implement.

### 2. Encapsulation
- All fields in `CommunicationCard`, `Category`, `Message`, and `MessageService` are `private`.
- Setters validate inputs (for example, `setLabel()` throws `IllegalArgumentException` on empty labels).
- Internal lists (`Category.getCards()`, `Message.getSelectedCards()`, `MessageService.getSavedMessages()`) are returned using `Collections.unmodifiableList(...)` so external code cannot corrupt internal state.

### 3. Inheritance
- **`EmotionCard`**, **`NeedCard`**, **`RequestCard`**, and **`GreetingCard`** all extend `CommunicationCard` (`extends CommunicationCard`).
- They reuse common fields (`id`, `label`, `iconKey`, `categoryId`, `custom`) via `super(...)` while adding specialized attributes (`moodTone`, `urgencyLevel`, `polite`, `socialContext`).

### 4. Polymorphism
- Each subclass overrides `formatForMessage()`, `getCardColor()`, `getCardType()`, and `getBehaviorTag()`:
  - `EmotionCard("Happy")` → `"I feel happy"` (`#FFE67D`)
  - `NeedCard("Water")` → `"I need water"` (`#7CE8A6`)
  - `RequestCard("Please help me")` → `"Please help me"` (`#8EC5FC`)
  - `GreetingCard("Hello")` → `"Hello!"` (`#FFB3D1`)
- In **`Message.buildCombinedMessage()`**, the loop iterates over `List<CommunicationCard>` and calls `card.formatForMessage()`. Java executes the correct subclass method dynamically at runtime without `if/else` type checks.

---

## 5. Features Implemented

- **4 Communication Categories:**
  1. **Emotions:** Happy, Sad, Angry, Scared, Excited
  2. **Basic Needs:** Water, Food, Restroom, Sleep, Help
  3. **Requests:** Please help me, I need something, I want to go outside
  4. **Greetings:** Hello, Thank you, Goodbye, Sorry
- **Message Builder Bar:** Tap multiple cards in any order, view selected chips + combined sentence, undo last word, remove individual chips, clear all, or speak aloud.
- **Custom Messages & Keyboard:** Type one-off phrases or create reusable custom visual cards in any category.
- **Session Saved Messages:** Save frequently used phrases, speak them directly, or reload them into the message bar.
- **Accessibility Settings:** Adjustable speech rate, extra-large cards toggle, high-contrast borders toggle, auto-speak on tap, and editable profile name.

---

## 6. How to Run Locally

### Option A: Quick Start (Windows)
Double-click `run.bat` or run it from PowerShell/CMD:
```powershell
.\run.bat
```
Then open **http://localhost:8080** in any modern browser.

### Option B: Manual Compile & Run (Any OS with JDK 17+)
1. Open a terminal inside the `silent-signals` folder.
2. Compile all Java files:
   ```bash
   mkdir out
   javac -d out src/com/silentsignals/model/*.java src/com/silentsignals/service/*.java src/com/silentsignals/web/*.java src/com/silentsignals/test/*.java src/com/silentsignals/Main.java
   ```
3. Run the OOPS unit tests:
   ```bash
   java -cp out com.silentsignals.test.SilentSignalsTest
   ```
4. Start the web server:
   ```bash
   java -cp out com.silentsignals.Main 8080
   ```
5. Open **http://localhost:8080** in your browser.

---

## 7. Short College Presentation Script (Viva / Demo Guide)

1. **Introduction (20 sec):** "Our project is *Silent Signals*, a Java OOPS web application that helps non-verbal users communicate emotions, basic needs, requests, and greetings using colorful visual cards and speech synthesis."
2. **UI Demo (45 sec):**
   - Show the 4 color-coded categories on the Home board.
   - Tap `Hello` + `Happy` + `Water` → show how they appear in sequence and combine into `"Hello! I feel happy. I need water."`, then click **Speak**.
   - Open **Keyboard**, create a custom card (e.g., `Juice` under Basic Needs), and show it appear in green with a Custom badge.
   - Save a phrase and show it in **Saved**.
3. **OOPS Explanation (45 sec):**
   - Point to `Speakable` & abstract `CommunicationCard` (**Abstraction**).
   - Point to private fields + validation + unmodifiable lists (**Encapsulation**).
   - Show `EmotionCard`, `NeedCard`, `RequestCard`, `GreetingCard` extending `CommunicationCard` (**Inheritance**).
   - Show `Message.buildCombinedMessage()` calling `card.formatForMessage()` dynamically on all subclasses (**Polymorphism**).
