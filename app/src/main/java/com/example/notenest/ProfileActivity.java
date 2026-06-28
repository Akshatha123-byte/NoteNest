package com.example.notenest;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    TextView tvProfileName, tvProfileEmail;
    RecyclerView rvStarred;
    Button btnProfileBack, btnLogoutProfile;
    FirebaseFirestore db;
    FirebaseAuth auth;
    MaterialAdapter adapter;
    List<Material> starredList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        starredList = new ArrayList<>();

        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        rvStarred = findViewById(R.id.rvStarred);
        btnProfileBack = findViewById(R.id.btnProfileBack);
        btnLogoutProfile = findViewById(R.id.btnLogoutProfile);

        adapter = new MaterialAdapter(this, starredList);
        rvStarred.setLayoutManager(new LinearLayoutManager(this));
        rvStarred.setAdapter(adapter);

        loadUserProfile();
        loadStarredNotes();

        btnProfileBack.setOnClickListener(v -> finish());

        btnLogoutProfile.setOnClickListener(v -> {
            auth.signOut();
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadUserProfile() {
        if (auth.getCurrentUser() != null) {
            String uid = auth.getCurrentUser().getUid();
            String email = auth.getCurrentUser().getEmail();
            
            // Set email immediately from Auth
            tvProfileEmail.setText("Email: " + (email != null ? email : "Not available"));

            // Fetch name from Firestore
            db.collection("users").document(uid).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String name = documentSnapshot.getString("name");
                            tvProfileName.setText("Name: " + (name != null ? name : "User"));
                        } else {
                            tvProfileName.setText("Name: User");
                        }
                    })
                    .addOnFailureListener(e -> {
                        tvProfileName.setText("Name: Error loading");
                    });
        }
    }

    private void loadStarredNotes() {
        if (auth.getCurrentUser() != null) {
            String uid = auth.getCurrentUser().getUid();
            db.collection("users").document(uid).collection("starred")
                    .addSnapshotListener((snapshot, e) -> {
                        if (snapshot != null) {
                            starredList.clear();
                            for (QueryDocumentSnapshot doc : snapshot) {
                                Material m = doc.toObject(Material.class);
                                m.setId(doc.getId());
                                starredList.add(m);
                            }
                            adapter.updateList(starredList);
                        }
                    });
        }
    }
}