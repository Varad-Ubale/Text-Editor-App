package com.vktech.texteditorapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;

public class MainActivity extends AppCompatActivity {
    Button btnOpen, btnCreate, btnSave, btnShare;
    EditText inputText;
    private static final int CREATE_FILE = 2;
    private static final int PICK_TEXT_FILE = 1;
    private Uri currentUri = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        btnOpen = findViewById(R.id.btnOpen);
        btnCreate = findViewById(R.id.btnCreate);
        btnSave = findViewById(R.id.btnSave);
        btnShare = findViewById(R.id.btnShare);
        inputText = findViewById(R.id.textInput);

        btnCreate.setOnClickListener(v->createNewFile());
        btnOpen.setOnClickListener(v->openFilePicker());
        btnSave.setOnClickListener(v->saveFile());
        btnShare.setOnClickListener(v->shareFile());
    }

    private void shareFile() {
        try {
            // Save text to cache file
            File cacheFile = new File(getCacheDir(), "shared_text.txt");
            try (FileOutputStream fos = new FileOutputStream(cacheFile);
                 OutputStreamWriter writer = new OutputStreamWriter(fos)) {
                writer.write(inputText.getText().toString());
            }

            // Create URI using FileProvider
            Uri contentUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".provider",
                    cacheFile
            );

            // Share intent
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(Intent.createChooser(shareIntent, "Share text via"));

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to Share File", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveFile() {
        if(currentUri != null)
        {
            try {
                FileUtils.writeTextToUri(this, currentUri, inputText.getText().toString());
                Toast.makeText(this, "File Saved", Toast.LENGTH_SHORT).show();
            }catch (Exception e){
                e.printStackTrace();
                Toast.makeText(this, "Failed to Save File", Toast.LENGTH_SHORT).show();
            }
        }
        else
        {
            Toast.makeText(this, "No File Opened", Toast.LENGTH_SHORT).show();
        }
    }

    private void openFilePicker() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("text/plain");
        startActivityForResult(i, PICK_TEXT_FILE);
    }


    private void createNewFile() {
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TITLE,"newFile.txt");
        startActivityForResult(i, CREATE_FILE);
    }

    @Override
    protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode, resultCode, data);
        if(data != null && resultCode == RESULT_OK)
        {
            Uri uri = data.getData();
            if(requestCode == CREATE_FILE)
            {
                currentUri = uri;
                try {
                    FileUtils.writeTextToUri(this,uri,"");
                    inputText.setText("");
                    RecentFileManager.addRecentFile(this,uri.toString());
                    Toast.makeText(this, "File Created Successfully", Toast.LENGTH_SHORT).show();
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
            else if(requestCode == PICK_TEXT_FILE)
            {
                currentUri = uri;
                try {
                    String content = FileUtils.readTextFromUri(this, uri);
                    inputText.setText(content);
                    RecentFileManager.addRecentFile(this, uri.toString());
                    Toast.makeText(this, "File Loaded", Toast.LENGTH_SHORT).show();
                }catch (Exception e){
                    e.printStackTrace();
                    Toast.makeText(this, "Failed to Load File", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }
}