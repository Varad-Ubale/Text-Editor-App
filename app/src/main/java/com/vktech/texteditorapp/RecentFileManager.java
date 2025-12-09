package com.vktech.texteditorapp;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class RecentFileManager {
    private static final String PREFS_NAME = "RecentFilesPrefs";
    private static final String KEY_RECENT_FILES = "recent_files";
    public static void addRecentFile(Context c, String fileUri){
        SharedPreferences prefs = c.getSharedPreferences(PREFS_NAME,Context.MODE_PRIVATE);
        Set<String> recentFiles = prefs.getStringSet(KEY_RECENT_FILES, new HashSet<>());
        recentFiles.add(fileUri);
        prefs.edit().putStringSet(KEY_RECENT_FILES, recentFiles).apply();
    }

    public static Set<String> getRecentFiles(Context c){
        SharedPreferences prefs = c.getSharedPreferences(PREFS_NAME,Context.MODE_PRIVATE);
        return prefs.getStringSet(KEY_RECENT_FILES, new HashSet<>());
    }
}