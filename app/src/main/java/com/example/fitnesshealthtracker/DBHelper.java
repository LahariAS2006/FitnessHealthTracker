package com.example.fitnesshealthtracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "FitnessTracker.db";
    private static final int DATABASE_VERSION = 4;

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT," +
                "age INTEGER," +
                "gender TEXT," +
                "height REAL," +
                "weight REAL," +
                "bmi REAL," +
                "status TEXT)");

        db.execSQL("CREATE TABLE login_users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "first_name TEXT," +
                "last_name TEXT," +
                "phone TEXT," +
                "email TEXT UNIQUE," +
                "password TEXT)");

        db.execSQL("CREATE TABLE workouts (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "workout_type TEXT," +
                "duration INTEGER," +
                "date_time TEXT)");

        db.execSQL("CREATE TABLE workout_history (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "workout_type TEXT," +
                "duration INTEGER," +
                "date_key TEXT," +
                "month_key TEXT)");

        db.execSQL("CREATE TABLE exercise_history (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "date_key TEXT UNIQUE," +
                "month_key TEXT," +
                "completed_count INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("CREATE TABLE IF NOT EXISTS workouts (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "workout_type TEXT," +
                "duration INTEGER," +
                "date_time TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS workout_history (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "workout_type TEXT," +
                "duration INTEGER," +
                "date_key TEXT," +
                "month_key TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS exercise_history (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "date_key TEXT UNIQUE," +
                "month_key TEXT," +
                "completed_count INTEGER)");
    }

    public boolean insertUser(String name, int age, String gender,
                              double height, double weight,
                              double bmi, String status) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("age", age);
        values.put("gender", gender);
        values.put("height", height);
        values.put("weight", weight);
        values.put("bmi", bmi);
        values.put("status", status);

        long result = db.insert("users", null, values);
        db.close();

        return result != -1;
    }

    public boolean registerUser(String firstName, String lastName,
                                String phone, String email, String password) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("first_name", firstName);
        values.put("last_name", lastName);
        values.put("phone", phone);
        values.put("email", email);
        values.put("password", password);

        long result = db.insert("login_users", null, values);
        db.close();

        return result != -1;
    }

    public boolean checkUser(String email, String password) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM login_users WHERE email=? AND password=?",
                new String[]{email, password}
        );

        boolean exists = cursor.getCount() > 0;

        cursor.close();
        db.close();

        return exists;
    }

    public Cursor getUserProfile(String email) {
        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT first_name, last_name, phone, email FROM login_users WHERE email=?",
                new String[]{email}
        );
    }

    public boolean updateUserProfile(String oldEmail,
                                     String firstName,
                                     String lastName,
                                     String phone,
                                     String newEmail) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("first_name", firstName);
        values.put("last_name", lastName);
        values.put("phone", phone);
        values.put("email", newEmail);

        int result = db.update(
                "login_users",
                values,
                "email=?",
                new String[]{oldEmail}
        );

        db.close();

        return result > 0;
    }

    public Cursor getBMIHistory() {
        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT name, age, gender, height, weight, bmi, status FROM users ORDER BY id DESC",
                null
        );
    }

    public Cursor getBMIHistoryWithId() {
        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT id, name, age, gender, height, weight, bmi, status FROM users ORDER BY id DESC",
                null
        );
    }

    public Cursor getLatestBMIRecord() {
        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT name, age, gender, height, weight, bmi, status FROM users ORDER BY id DESC LIMIT 1",
                null
        );
    }

    public Cursor searchBMIRecords(String keyword) {
        SQLiteDatabase db = getReadableDatabase();

        String searchText = "%" + keyword + "%";

        return db.rawQuery(
                "SELECT name, age, gender, height, weight, bmi, status FROM users " +
                        "WHERE name LIKE ? OR gender LIKE ? OR status LIKE ? " +
                        "ORDER BY id DESC",
                new String[]{searchText, searchText, searchText}
        );
    }

    public boolean deleteBMIRecord(int id) {
        SQLiteDatabase db = getWritableDatabase();

        int result = db.delete(
                "users",
                "id=?",
                new String[]{String.valueOf(id)}
        );

        db.close();

        return result > 0;
    }

    public boolean deleteAllBMIRecords() {
        SQLiteDatabase db = getWritableDatabase();

        int result = db.delete("users", null, null);

        db.close();

        return result > 0;
    }

    public boolean insertWorkout(String workoutType, int duration, String dateTime) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("workout_type", workoutType);
        values.put("duration", duration);
        values.put("date_time", dateTime);

        long result = db.insert("workouts", null, values);
        db.close();

        return result != -1;
    }

    public boolean insertWorkoutHistory(String workoutType,
                                        int duration,
                                        String dateKey,
                                        String monthKey) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("workout_type", workoutType);
        values.put("duration", duration);
        values.put("date_key", dateKey);
        values.put("month_key", monthKey);

        long result = db.insert("workout_history", null, values);
        db.close();

        return result != -1;
    }

    public Cursor getWorkoutDayWise() {
        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT date_key, SUM(duration) FROM workout_history " +
                        "GROUP BY date_key ORDER BY id ASC",
                null
        );
    }

    public Cursor getWorkoutMonthWise() {
        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT month_key, SUM(duration) FROM workout_history " +
                        "GROUP BY month_key ORDER BY id ASC",
                null
        );
    }

    public void saveExerciseHistory(String dateKey,
                                    String monthKey,
                                    int completedCount) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("date_key", dateKey);
        values.put("month_key", monthKey);
        values.put("completed_count", completedCount);

        db.insertWithOnConflict(
                "exercise_history",
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
        );

        db.close();
    }

    public Cursor getExerciseDayWise() {
        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT date_key, completed_count FROM exercise_history ORDER BY id ASC",
                null
        );
    }

    public Cursor getExerciseMonthWise() {
        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT month_key, SUM(completed_count) FROM exercise_history " +
                        "GROUP BY month_key ORDER BY id ASC",
                null
        );
    }
}