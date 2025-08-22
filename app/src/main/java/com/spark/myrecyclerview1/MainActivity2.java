package com.spark.myrecyclerview1;

import android.Manifest;
import android.annotation.TargetApi;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity2 extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FloatingActionButton fab, fabPdf;
    private RecyclerContactAdapter adapter;
    private List<item> itemList;
    private DatabaseReference databaseReference;

    private static final int STORAGE_PERMISSION_CODE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        recyclerView = findViewById(R.id.recyclerView);
        fab = findViewById(R.id.fab);
        fabPdf = findViewById(R.id.fabPdf);

        itemList = new ArrayList<>();
        adapter = new RecyclerContactAdapter(itemList);   // ✅ fixed
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        databaseReference = FirebaseDatabase.getInstance().getReference("items");

        fab.setOnClickListener(v -> showAddItemDialog());
        fabPdf.setOnClickListener(v -> checkPermissionAndGeneratePdf());

        loadItems();
    }

    private void loadItems() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                itemList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    item item = ds.getValue(item.class);
                    if (item != null) itemList.add(item);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity2.this, "Error loading data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddItemDialog() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
        builder.setTitle("Add Information");

        final EditText input = new EditText(this);
        input.setHint("Type something...");
        input.setMaxLines(1);
        builder.setView(input);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String info = input.getText().toString().trim();
            if (!info.isEmpty()) {
                addItemToFirebase(info);
            } else {
                Toast.makeText(MainActivity2.this, "Please enter info", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void addItemToFirebase(String info) {
        String id = databaseReference.push().getKey();
        String date = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(new Date());
        item item = new item(id, info, date);
        databaseReference.child(id).setValue(item)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Item added!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to add!", Toast.LENGTH_SHORT).show());
    }

    private void checkPermissionAndGeneratePdf() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            generatePdf(); // No permission needed for Android 10+
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                        STORAGE_PERMISSION_CODE);
            } else {
                generatePdf();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                generatePdf();
            } else {
                Toast.makeText(this, "Permission denied!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void generatePdf() {
        try {
            String fileName = "RecyclerView_Data_" + System.currentTimeMillis() + ".pdf";

            File privateFile = new File(getExternalFilesDir(null), fileName);
            createPdfFile(privateFile);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                savePdfUsingMediaStore(fileName, privateFile);
            }

            openPdf(privateFile);

        } catch (Exception e) {
            Toast.makeText(this, "Error creating PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @TargetApi(Build.VERSION_CODES.Q)
    private void savePdfUsingMediaStore(String fileName, File sourceFile) throws IOException {
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
        values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

        Uri uri = getContentResolver().insert(MediaStore.Files.getContentUri("external"), values);
        if (uri != null) {
            try (OutputStream outputStream = getContentResolver().openOutputStream(uri);
                 java.io.FileInputStream inputStream = new java.io.FileInputStream(sourceFile)) {

                byte[] buffer = new byte[1024];
                int length;
                while ((length = inputStream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, length);
                }
                Toast.makeText(this, "PDF also saved to Downloads folder", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void createPdfFile(File file) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            createPdfContent(fos);
        }
        Toast.makeText(this, "PDF created: " + file.getName(), Toast.LENGTH_SHORT).show();
    }

    private void createPdfContent(OutputStream outputStream) throws IOException {
        android.graphics.pdf.PdfDocument pdfDocument = new android.graphics.pdf.PdfDocument();

        android.graphics.pdf.PdfDocument.PageInfo pageInfo =
                new android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create();
        android.graphics.pdf.PdfDocument.Page page = pdfDocument.startPage(pageInfo);

        android.graphics.Canvas canvas = page.getCanvas();
        android.graphics.Paint paint = new android.graphics.Paint();

        paint.setTextSize(20);
        paint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        canvas.drawText("RecyclerView Data Export", 150, 50, paint);

        paint.setTextSize(12);
        paint.setTypeface(android.graphics.Typeface.DEFAULT);
        String dateStr = "Generated on: " + new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(new Date());
        canvas.drawText(dateStr, 150, 80, paint);

        paint.setTextSize(14);
        paint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        canvas.drawText("S.No", 50, 120, paint);
        canvas.drawText("Information", 150, 120, paint);
        canvas.drawText("Date", 350, 120, paint);

        paint.setTextSize(12);
        paint.setTypeface(android.graphics.Typeface.DEFAULT);
        int yPosition = 150;

        for (int i = 0; i < itemList.size(); i++) {
            if (yPosition > 750) break;

            item item = itemList.get(i);
            canvas.drawText(String.valueOf(i + 1), 50, yPosition, paint);

            String info = item.getInfo();
            if (info.length() > 25) {
                info = info.substring(0, 25) + "...";
            }
            canvas.drawText(info, 150, yPosition, paint);

            String date = item.getDate();
            if (date.length() > 20) {
                date = date.substring(0, 20) + "...";
            }
            canvas.drawText(date, 350, yPosition, paint);

            yPosition += 25;
        }

        pdfDocument.finishPage(page);
        pdfDocument.writeTo(outputStream);
        pdfDocument.close();
    }

    private void openPdf(File pdfFile) {
        if (!pdfFile.exists()) {
            Toast.makeText(this, "PDF file not found", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", pdfFile);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);

            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, "No app found to open PDF. Please install a PDF viewer.", Toast.LENGTH_LONG).show();
            }
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Error opening PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
