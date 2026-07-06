package com.example.fitnesshealthtracker;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DailyDataHelper {

    private static final String PREF_NAME = "dailyPrefs";

    public static void checkAndResetDailyData(Context context) {
        SharedPreferences prefs =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        String today = new SimpleDateFormat("yyyyMMdd", Locale.getDefault())
                .format(new Date());

        String savedDate = prefs.getString("savedDate", "");

        if (!today.equals(savedDate)) {
            prefs.edit()
                    .putInt("steps", 0)
                    .putFloat("water", 0f)
                    .putInt("calories", 0)
                    .putInt("stepBase", -1)
                    .putString("savedDate", today)
                    .apply();
        }
    }

    public static int getSteps(Context context) {
        checkAndResetDailyData(context);
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getInt("steps", 0);
    }

    public static void setSteps(Context context, int steps) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt("steps", steps)
                .apply();
    }

    public static int getStepBase(Context context) {
        checkAndResetDailyData(context);
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getInt("stepBase", -1);
    }

    public static void setStepBase(Context context, int base) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt("stepBase", base)
                .apply();
    }

    public static float getWater(Context context) {
        checkAndResetDailyData(context);
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getFloat("water", 0f);
    }

    public static void setWater(Context context, float water) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putFloat("water", water)
                .apply();
    }

    public static int getCalories(Context context) {
        checkAndResetDailyData(context);
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getInt("calories", 0);
    }

    public static void setCalories(Context context, int calories) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt("calories", calories)
                .apply();
    }
}