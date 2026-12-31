package com.example.taskmanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * DatabaseHelper manages all offline SQLite database operations for the app.
 *
 * What is SQLite?
 * SQLite is a lightweight, built-in relational database stored as a private file
 * inside the Android device's internal storage. It works completely offline and
 * does not require any external database server or internet connection.
 *
 * What does SQLiteOpenHelper do?
 * SQLiteOpenHelper is a helper class provided by Android that handles creating
 * the database file when the app runs for the first time, opening the database
 * safely, and upgrading the database schema when the database version changes.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // Name of the SQLite database file stored on the device
    private static final String DATABASE_NAME = "TaskDB";

    // Database version number.
    // Why is the database version important?
    // Android stores this version number inside the database file. If you later
    // change the table structure (for example, adding or changing columns) and
    // increase DATABASE_VERSION, Android automatically detects the higher version
    // and calls onUpgrade() so your database structure can be updated.
    private static final int DATABASE_VERSION = 1;

    // Name of the table inside TaskDB
    public static final String TABLE_TASKS = "tasks";

    // Column names of the "tasks" table (only the 4 required columns)
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_STATUS = "status"; // 0 = Pending, 1 = Completed

    /**
     * A. Constructor
     *
     * Calls the parent SQLiteOpenHelper constructor with:
     * 1. context: The Activity or Application context so Android knows which app
     *    owns this database and where to store its file in internal storage.
     * 2. DATABASE_NAME: The name of the database file ("TaskDB").
     * 3. factory: null means we use Android's default CursorFactory.
     * 4. DATABASE_VERSION: The integer version number of the database (1).
     */
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * B. onCreate()
     *
     * What does onCreate() do?
     * onCreate() is called automatically by Android ONLY ONCE, when the database
     * does not exist yet (the very first time getWritableDatabase() or
     * getReadableDatabase() is called). Here we run a CREATE TABLE SQL statement
     * to create the "tasks" table automatically.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableQuery = "CREATE TABLE " + TABLE_TASKS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_TITLE + " TEXT, "
                + COLUMN_DESCRIPTION + " TEXT, "
                + COLUMN_STATUS + " INTEGER"
                + ")";
        db.execSQL(createTableQuery);
    }

    /**
     * C. onUpgrade()
     *
     * What does onUpgrade() do, and when does it get called?
     * onUpgrade() is called automatically when DATABASE_VERSION is increased to a
     * number higher than the version currently saved on the device.
     * For example, if the user has version 1 installed and you release an update
     * with DATABASE_VERSION = 2, Android runs onUpgrade(db, 1, 2).
     *
     * Here we use a simple beginner-friendly upgrade approach: drop the old table
     * if it exists and recreate a fresh table by calling onCreate(db).
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        onCreate(db);
    }

    /**
     * D. insertTask()
     *
     * Inserts a new task into the "tasks" table with status = 0 (Pending).
     *
     * How it works:
     * - getWritableDatabase(): Opens (or creates) the database in read/write mode
     *   so we can insert, update, or delete rows.
     * - ContentValues: A key-value container (similar to a map) where each key is a
     *   column name and each value is the data to store in that column.
     * - insert(): Safely inserts the ContentValues as a new row into the table and
     *   returns the new row's ID (or -1 if an error occurred).
     */
    public long insertTask(String title, String description) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();

            ContentValues values = new ContentValues();
            values.put(COLUMN_TITLE, title);
            values.put(COLUMN_DESCRIPTION, description);
            values.put(COLUMN_STATUS, 0); // Every new task starts as Pending (0)

            return db.insert(TABLE_TASKS, null, values);
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * E. getAllTasks()
     *
     * Retrieves all saved tasks from the "tasks" table and returns a Cursor.
     *
     * - getReadableDatabase(): Opens the database for reading data. (If the
     *   database does not exist yet, it will still create it via onCreate()).
     * - How query() and rawQuery() work:
     *   1. rawQuery(sql, selectionArgs) runs a plain SQL SELECT statement string
     *      (e.g., "SELECT * FROM tasks ORDER BY id DESC") and returns a Cursor.
     *   2. query(table, columns, selection, selectionArgs, ...) builds the SELECT
     *      query using structured method parameters instead of a raw SQL string.
     * - What is a Cursor?
     *   A Cursor is a pointer to the result rows returned by a database query.
     *   It lets the app read each row one by one (for example with moveToNext()).
     *   Always close the Cursor after reading to avoid memory leaks.
     */
    public Cursor getAllTasks() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(
                TABLE_TASKS,   // Table to query
                null,          // null means select all columns (id, title, description, status)
                null,          // No WHERE clause (we want all tasks)
                null,          // No selection arguments
                null,          // No GROUP BY
                null,          // No HAVING
                COLUMN_ID + " DESC" // Show newest tasks first
        );
    }

    /**
     * F. updateTask()
     *
     * Updates an existing task's title and description in SQLite.
     *
     * How update() and selection arguments work:
     * - update(table, values, whereClause, whereArgs) modifies matching rows using
     *   the new values stored in ContentValues.
     * - Selection arguments (?): Instead of directly joining user input into SQL
     *   like "id = " + id (which can cause SQL errors or SQL injection), we write
     *   "id = ?" as a placeholder and pass the actual value inside String[]{...}.
     *   SQLite safely binds the value to the ? placeholder.
     *
     * Returns the number of rows updated (1 if successful, 0 if not found).
     */
    public int updateTask(int id, String title, String description) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();

            ContentValues values = new ContentValues();
            values.put(COLUMN_TITLE, title);
            values.put(COLUMN_DESCRIPTION, description);

            // "?" is replaced safely by String.valueOf(id)
            String whereClause = COLUMN_ID + " = ?";
            String[] whereArgs = new String[]{String.valueOf(id)};

            return db.update(TABLE_TASKS, values, whereClause, whereArgs);
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Updates a task's status (0 = Pending, 1 = Completed).
     *
     * How task status is updated:
     * We put only the new status integer (0 or 1) into ContentValues and call
     * db.update() for the row matching the task's id using selection arguments (?).
     */
    public int updateTaskStatus(int id, int status) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();

            ContentValues values = new ContentValues();
            values.put(COLUMN_STATUS, status);

            String whereClause = COLUMN_ID + " = ?";
            String[] whereArgs = new String[]{String.valueOf(id)};

            return db.update(TABLE_TASKS, values, whereClause, whereArgs);
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * G. deleteTask()
     *
     * Deletes a task from the "tasks" table by its ID.
     *
     * How delete() works:
     * db.delete(table, whereClause, whereArgs) removes all rows matching the
     * condition. Using "id = ?" with selection arguments ensures only the exact
     * selected task is deleted safely.
     *
     * Returns the number of rows deleted (1 if successful, 0 if not found).
     */
    public int deleteTask(int id) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();

            String whereClause = COLUMN_ID + " = ?";
            String[] whereArgs = new String[]{String.valueOf(id)};

            return db.delete(TABLE_TASKS, whereClause, whereArgs);
        } catch (Exception e) {
            return 0;
        }
    }
}
