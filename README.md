# My Tasks — Simple Android Task Management App (Java + XML + SQLite)

A beginner-friendly, completely offline Android application built with **Java**, **XML**, **SQLiteDatabase (`SQLiteOpenHelper`)**, and **RecyclerView**.  
This guide explains **step by step** how to recreate the exact same project from scratch in Android Studio, the important concepts to remember (especially for practical exams), and the commands to build and run the app.

---

## 1. Features & Database Design

### Features Implemented
1. **Add a task** (Title & Description, starts with `Pending` status).
2. **Display all tasks** using `RecyclerView` (or `"No tasks available. Add your first task."` when empty).
3. **Update task details** (reuses `AddTaskActivity` in Edit mode).
4. **Delete a task** from SQLite and refresh the list.
5. **Mark a task as Completed or Pending** (toggles `status` between `0` and `1`).

### Technology Stack
- **Language:** Java (Java 17)
- **UI:** XML (`LinearLayout`, `TextView`, `EditText`, `Button`, `RecyclerView`)
- **Database:** Built-in offline `SQLiteDatabase` & `SQLiteOpenHelper`
- **Dependencies:** `androidx.appcompat:appcompat:1.6.1`, `androidx.recyclerview:recyclerview:1.3.2`
- **Not used:** Kotlin, Room, Firebase, MySQL, REST APIs, Retrofit, SharedPreferences, or dark mode.

### SQLite Table Schema
- **Database Name:** `TaskDB`
- **Database Version:** `1`
- **Table Name:** `tasks`

| Column | SQLite Type | Purpose |
|---|---|---|
| `id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | Unique task ID generated automatically |
| `title` | `TEXT` | Task title (required, cannot be empty) |
| `description` | `TEXT` | Task description |
| `status` | `INTEGER` | `0` = Pending, `1` = Completed |

---

## 2. Final Project Structure

```text
app/
└── src/
    └── main/
        ├── AndroidManifest.xml
        ├── java/
        │   └── com/example/taskmanager/
        │       ├── MainActivity.java
        │       ├── AddTaskActivity.java
        │       ├── DatabaseHelper.java
        │       └── TaskAdapter.java
        └── res/
            ├── layout/
            │   ├── activity_main.xml
            │   ├── activity_add_task.xml
            │   └── item_task.xml
            └── values/
                ├── strings.xml
                └── themes.xml
```

---

## 3. Prerequisites

Before starting, make sure you have:
1. **Android Studio** installed (with Android SDK Platform 35 and Build-Tools).
2. **Java Development Kit (JDK 17)** configured in Android Studio (`Settings -> Build, Execution, Deployment -> Build Tools -> Gradle -> Gradle JDK`).
3. An **Android Emulator** (via Android Studio Device Manager) or a physical Android phone with **USB Debugging** enabled.

---

## 4. Step-by-Step Instructions to Create This Exact Project

### Step 1: Create a New Project in Android Studio
1. Open **Android Studio** -> click **New Project**.
2. Select **Empty Views Activity** -> click **Next**.
3. Fill in the details:
   - **Name:** `My Tasks`
   - **Package name:** `com.example.taskmanager`
   - **Language:** `Java`
   - **Minimum SDK:** `API 24 ("Nougat"; Android 7.0)`
   - **Build configuration language:** `Groovy DSL (build.gradle)`
4. Click **Finish** and wait for Gradle sync to finish.

---

### Step 2: Configure `app/build.gradle`
Open `app/build.gradle` and verify you have Java 17 compatibility and only `appcompat` + `recyclerview`:

```groovy
plugins {
    id 'com.android.application'
}

android {
    namespace 'com.example.taskmanager'
    compileSdk 35

    defaultConfig {
        applicationId "com.example.taskmanager"
        minSdk 24
        targetSdk 35
        versionCode 1
        versionName "1.0"
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_17
        targetCompatibility JavaVersion.VERSION_17
    }
}

dependencies {
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
}
```

Click **Sync Now** at the top right if Android Studio prompts you.

---

### Step 3: Configure `strings.xml`, `themes.xml`, and `AndroidManifest.xml`

1. **`app/src/main/res/values/strings.xml`**:
   Set the app name to `My Tasks`:
   ```xml
   <resources>
       <string name="app_name">My Tasks</string>
   </resources>
   ```

2. **`app/src/main/res/values/themes.xml`**:
   Use a simple light theme (no dark mode):
   ```xml
   <resources>
       <style name="Theme.MyTasks" parent="Theme.AppCompat.Light.NoActionBar" />
   </resources>
   ```

3. **`app/src/main/AndroidManifest.xml`**:
   Register both `MainActivity` (with `MAIN` + `LAUNCHER` intent-filter) and `AddTaskActivity`. No internet permission is needed because the app works 100% offline.

---

### Step 4: Create the 3 XML Layout Files
Inside `app/src/main/res/layout/`, create/update:

1. **`activity_main.xml`** (Screen 1):
   - Vertical `LinearLayout` with `16dp` padding.
   - `TextView` (`@+id/tvAppTitle`) showing `"My Tasks"`.
   - `Button` (`@+id/btnAddTask`) showing `"Add Task"`.
   - `TextView` (`@+id/tvEmptyMessage`, `visibility="gone"`) showing `"No tasks available. Add your first task."`.
   - `androidx.recyclerview.widget.RecyclerView` (`@+id/recyclerViewTasks`) with `layout_height="0dp"` and `layout_weight="1"`.

2. **`activity_add_task.xml`** (Screen 2):
   - Vertical `LinearLayout` with `16dp` padding.
   - `TextView` (`@+id/tvScreenTitle`) showing `"Add Task"` (or `"Edit Task"` when editing).
   - `EditText` (`@+id/etTaskTitle`) for the task title.
   - `EditText` (`@+id/etTaskDescription`, `inputType="textMultiLine"`, `minLines="3"`) for the task description.
   - `Button` (`@+id/btnSaveTask`) showing `"Save Task"`.

3. **`item_task.xml`** (Single row inside `RecyclerView`):
   - Vertical `LinearLayout` (`layout_height="wrap_content"`, `padding="12dp"`, `background="#F5F5F5"`).
   - `TextView` (`@+id/tvTaskTitle`), `TextView` (`@+id/tvTaskDescription`), `TextView` (`@+id/tvTaskStatus`).
   - Horizontal `LinearLayout` containing three buttons:
     - `Button` (`@+id/btnEdit`) — `"Edit"`
     - `Button` (`@+id/btnDelete`) — `"Delete"`
     - `Button` (`@+id/btnComplete`) — `"Mark Completed"` / `"Mark Pending"`

---

### Step 5: Create `DatabaseHelper.java`
Create `DatabaseHelper.java` inside `app/src/main/java/com/example/taskmanager/` extending `SQLiteOpenHelper`:

- **Constants:** `DATABASE_NAME = "TaskDB"`, `DATABASE_VERSION = 1`, `TABLE_TASKS = "tasks"`, and columns `id`, `title`, `description`, `status`.
- **Constructor:** `super(context, DATABASE_NAME, null, DATABASE_VERSION);`
- **`onCreate(SQLiteDatabase db)`:** Executes `CREATE TABLE tasks (...)` so the table is created automatically on first launch.
- **`onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion)`:** Drops the old table (`DROP TABLE IF EXISTS tasks`) and calls `onCreate(db)`.
- **`insertTask(String title, String description)`:** Uses `getWritableDatabase()`, puts `title`, `description`, and `status = 0` into `ContentValues`, and calls `db.insert(TABLE_TASKS, null, values)`.
- **`getAllTasks()`:** Uses `getReadableDatabase()` and `db.query(...)` (ordered by `id DESC`) and returns a `Cursor`.
- **`updateTask(int id, String title, String description)`:** Uses `ContentValues` + `db.update(TABLE_TASKS, values, "id = ?", new String[]{String.valueOf(id)})`.
- **`updateTaskStatus(int id, int status)`:** Updates only `COLUMN_STATUS` (`0` or `1`) using `"id = ?"` and selection arguments.
- **`deleteTask(int id)`:** Calls `db.delete(TABLE_TASKS, "id = ?", new String[]{String.valueOf(id)})`.

---

### Step 6: Create `TaskAdapter.java`
Create `TaskAdapter.java` extending `RecyclerView.Adapter<TaskAdapter.TaskViewHolder>`:

- Stores `Context`, `DatabaseHelper`, the 4 parallel `ArrayList`s (`taskIds`, `taskTitles`, `taskDescriptions`, `taskStatuses`), `tvEmptyMessage`, and `recyclerViewTasks`.
- **`TaskViewHolder`:** Holds `findViewById(...)` references for the row's `TextView`s and `Button`s.
- **`onCreateViewHolder()`:** Inflates `R.layout.item_task`.
- **`onBindViewHolder()`:**
  - Sets title, description, and status text (`"Status: Pending"` or `"Status: Completed"`).
  - **Edit button:** Creates an `Intent` to `AddTaskActivity`, attaches `task_id`, `task_title`, and `task_description` via `putExtra()`, and calls `context.startActivity(intent)`.
  - **Delete button:** Calls `databaseHelper.deleteTask(taskId)`, removes the item from all 4 lists, calls `notifyDataSetChanged()`, and shows `tvEmptyMessage` if the list becomes empty.
  - **Mark Completed button:** Toggles status (`0 -> 1` or `1 -> 0`), calls `databaseHelper.updateTaskStatus(taskId, newStatus)`, updates `taskStatuses`, and calls `notifyDataSetChanged()`.
- **`getItemCount()`:** Returns `taskIds.size()`.

---

### Step 7: Create `MainActivity.java` and `AddTaskActivity.java`

1. **`MainActivity.java`**:
   - Sets `LinearLayoutManager` and `TaskAdapter` on `recyclerViewTasks`.
   - Clicking **Add Task** opens `AddTaskActivity`.
   - `onResume()` calls `loadTasksFromDatabase()` so the list loads on app startup **and** refreshes automatically after adding or editing a task.
   - `loadTasksFromDatabase()` reads rows using `while (cursor.moveToNext())`, closes `cursor` in a `finally` block, and toggles `tvEmptyMessage` vs `recyclerViewTasks`.

2. **`AddTaskActivity.java`**:
   - Checks `getIntent().hasExtra("task_id")`.
   - If present (`taskId != -1`), sets heading to `"Edit Task"` and pre-fills `etTaskTitle` and `etTaskDescription`.
   - On clicking **Save Task**:
     - Trims input and checks `if (title.isEmpty())` — shows an error and `Toast` and stops without saving.
     - Calls `insertTask()` in Add mode or `updateTask()` in Edit mode.
     - Shows a confirmation `Toast` and calls `finish()` to return to `MainActivity`.

---

## 5. Important Concepts & Things to Remember

1. **Always close the `Cursor`**:
   After reading data in `MainActivity`, close the `Cursor` in a `finally` block (`if (cursor != null) cursor.close();`) to prevent memory leaks.
2. **Always use Selection Arguments (`?`)**:
   Never concatenate IDs or user text directly into SQL like `"id = " + id`. Always write `"id = ?"` and pass `new String[]{String.valueOf(id)}` to `update()` or `delete()`.
3. **Reload in `onResume()`**:
   If you only load tasks in `onCreate()`, newly added or edited tasks from `AddTaskActivity` won't appear when you press Back or `finish()`. Loading in `onResume()` fixes this automatically.
4. **Use `getBindingAdapterPosition()` inside click listeners**:
   Inside `onBindViewHolder()` button listeners, use `holder.getBindingAdapterPosition()` (and check `!= RecyclerView.NO_POSITION`) instead of the `position` parameter, because item positions shift when rows are deleted.
5. **Validate empty input before inserting/updating**:
   Always trim strings (`.trim()`) and reject empty titles before calling SQLite.
6. **Declare every Activity in `AndroidManifest.xml`**:
   If you forget `<activity android:name=".AddTaskActivity" />`, clicking **Add Task** or **Edit** will crash with `ActivityNotFoundException`.
7. **Database upgrades (`DATABASE_VERSION`)**:
   `onCreate()` runs only once when the app is first installed. If you change the table columns later, increment `DATABASE_VERSION` (e.g., `1` -> `2`) so Android triggers `onUpgrade()`, or uninstall and reinstall the app on the emulator.
8. **RecyclerView item height**:
   In `item_task.xml`, the root `LinearLayout` MUST use `android:layout_height="wrap_content"` (never `match_parent`), otherwise a single task item fills the entire screen.

---

## 6. Commands for Building and Running the App

### Option A: Run Using Android Studio (Easiest for Beginners)
1. Open the project folder in Android Studio.
2. Select an emulator or connected phone in the top toolbar.
3. Click the green **Run** button (`Shift + F10`).

### Option B: Build & Run Using Terminal Commands (Windows PowerShell / CMD)

Run all commands from the project root folder (`d:\Task Management Application`):

1. **Build the Debug APK:**
   ```powershell
   .\gradlew.bat assembleDebug
   ```
   *(On macOS/Linux: `./gradlew assembleDebug`)*

   The compiled APK will be created at:
   `app\build\outputs\apk\debug\app-debug.apk`

2. **Clean and Rebuild (if you face resource or cache errors):**
   ```powershell
   .\gradlew.bat clean assembleDebug
   ```

3. **List Connected Devices / Running Emulators:**
   ```powershell
   adb devices
   ```

4. **Install the APK directly to a connected device/emulator (Gradle shortcut):**
   ```powershell
   .\gradlew.bat installDebug
   ```
   *(Or install directly with `adb`: `adb install -r app\build\outputs\apk\debug\app-debug.apk`)*

5. **Launch the App from Terminal using `adb`:**
   ```powershell
   adb shell am start -n com.example.taskmanager/.MainActivity
   ```

6. **View App Logs (`logcat`) for Debugging:**
   ```powershell
   adb logcat *:E
   ```

7. **Uninstall the App (useful to reset/recreate `TaskDB` from scratch):**
   ```powershell
   adb uninstall com.example.taskmanager
   ```

---

## 7. Data Flow Quick Revision

1. **User Input:** User enters title and description in `AddTaskActivity`.
2. **Read UI:** Java retrieves strings via `etTaskTitle.getText().toString().trim()` and checks that the title is not empty.
3. **Database Helper:** `AddTaskActivity` calls `databaseHelper.insertTask(...)` or `databaseHelper.updateTask(...)`.
4. **ContentValues:** `DatabaseHelper` packs column-value pairs into `ContentValues`.
5. **SQLite Execution:** `getWritableDatabase()` runs `insert()`, `update()`, or `delete()` on `TaskDB`.
6. **Read via Cursor:** `MainActivity.onResume()` calls `databaseHelper.getAllTasks()`, reads rows with `cursor.moveToNext()`, and closes the `Cursor`.
7. **Display in RecyclerView:** `TaskAdapter` binds the lists into `item_task.xml` rows via `TaskViewHolder` and `onBindViewHolder()`.
8. **Refresh UI:** `notifyDataSetChanged()` updates the screen immediately after every add, edit, status change, or delete.
