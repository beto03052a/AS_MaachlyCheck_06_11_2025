package com.tuempresa.machlycheckplus.utils;


import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    private static final String NAME = "machly_prefs";

    public static void putString(Context ctx, String key, String val) {
        SharedPreferences sp = ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE);
        sp.edit().putString(key, val).apply();
    }

    public static String getString(Context ctx, String key, String def) {
        SharedPreferences sp = ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE);
        return sp.getString(key, def);
    }
}
