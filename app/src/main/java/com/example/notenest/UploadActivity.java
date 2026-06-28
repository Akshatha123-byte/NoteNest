package com.example.notenest;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class UploadActivity extends AppCompatActivity {

    EditText etSubject, etDescription, etPdfLink;
    Button btnUpload;
    FirebaseFirestore db;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        etSubject = findViewById(R.id.etSubject);
        etDescription = findViewById(R.id.etDescription);
        etPdfLink = findViewById(R.id.etPdfLink);
        btnUpload = findViewById(R.id.btnUpload);

        btnUpload.setOnClickListener(v -> {
            String subject = etSubject.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String pdfLink = etPdfLink.getText().toString().trim();

            if (subject.isEmpty()) {
                Toast.makeText(this, "Enter subject", Toast.LENGTH_SHORT).show();
                return;
            }
            if (description.isEmpty()) {
                Toast.makeText(this, "Enter description", Toast.LENGTH_SHORT).show();
                return;
            }
            if (pdfLink.isEmpty()) {
                Toast.makeText(this, "Paste PDF link", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> material = new HashMap<>();
            material.put("subject", subject);
            material.put("description", description);
            material.put("url", pdfLink);
            
            // Distinguish between Admin and User
            if (auth.getCurrentUser() != null) {
                material.put("uploadedBy", auth.getCurrentUser().getUid());
            } else {
                // If it's the hardcoded admin session
                material.put("uploadedBy", "admin@1234");
            }

            material.put("timestamp", System.currentTimeMillis());

            db.collection("materials").add(material)
                    .addOnSuccessListener(ref -> {
                        Toast.makeText(this, "Uploaded Successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });
    }
}