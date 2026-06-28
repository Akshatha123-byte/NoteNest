package com.example.notenest;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    Button btnUpload;
    ImageView ivProfileIcon;
    FirebaseFirestore db;
    List<Material> materialList;
    MaterialAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        db = FirebaseFirestore.getInstance();
        materialList = new ArrayList<>();

        recyclerView = findViewById(R.id.recyclerView);
        btnUpload = findViewById(R.id.btnUpload);
        ivProfileIcon = findViewById(R.id.ivProfileIcon);

        adapter = new MaterialAdapter(this, materialList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadMaterials();

        btnUpload.setOnClickListener(v -> {
            startActivity(new Intent(this, UploadActivity.class));
        });

        ivProfileIcon.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });

        // Search
        androidx.appcompat.widget.SearchView searchView = findViewById(R.id.searchView);
        EditText searchText = searchView.findViewById(androidx.appcompat.R.id.search_src_text);
        searchText.setTextColor(android.graphics.Color.BLACK);
        searchText.setHintTextColor(android.graphics.Color.GRAY);
        searchView.setOnQueryTextListener(new androidx.appcompat.widget.SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }
            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText);
                return true;
            }
        });
    }

    void loadMaterials() {
        db.collection("materials")
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        android.util.Log.e("HomeActivity", "Listen failed.", e);
                        return;
                    }
                    if (snapshot != null) {
                        materialList.clear();
                        for (QueryDocumentSnapshot doc : snapshot) {
                            Material m = doc.toObject(Material.class);
                            m.setId(doc.getId());
                            materialList.add(m);
                        }
                        adapter.updateList(materialList);
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMaterials();
    }
}