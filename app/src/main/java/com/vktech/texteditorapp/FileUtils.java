package com.vktech.texteditorapp;

import android.content.Context;
import android.net.Uri;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

public class FileUtils {
    public static String readTextFromUri(Context c, Uri uri)throws IOException{
        StringBuilder stringBuilder = new StringBuilder();
        try(BufferedReader reader = new BufferedReader(new InputStreamReader(c.getContentResolver().openInputStream(uri)))) {
            String line;
            while((line = reader.readLine()) != null){
                stringBuilder.append(line).append("\n");
            }
        }
        return stringBuilder.toString();
    }
    public static void writeTextToUri(Context c, Uri uri, String text) throws IOException{
        try(BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(c.getContentResolver().openOutputStream(uri)))) {
            writer.write(text);
        }
    }
}