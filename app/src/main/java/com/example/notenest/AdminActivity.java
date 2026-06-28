package com.example.notenest;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class AdminActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    Button btnLogoutAdmin, btnAdminUpload;
    SearchView adminSearchView;
    TabLayout adminTabLayout;
    FirebaseFirestore db;
    List<Material> allMaterials = new ArrayList<>();
    List<Material> filteredMaterials = new ArrayList<>();
    MaterialAdapter adapter;
    boolean isShowingAdminUploads = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        db = FirebaseFirestore.getInstance();

        recyclerView = findViewById(R.id.adminRecyclerView);
        btnLogoutAdmin = findViewById(R.id.btnLogoutAdmin);
        btnAdminUpload = findViewById(R.id.btnAdminUpload);
        adminSearchView = findViewById(R.id.adminSearchView);
        adminTabLayout = findViewById(R.id.adminTabLayout);

        // Search logic
        EditText searchText = adminSearchView.findViewById(androidx.appcompat.R.id.search_src_text);
        searchText.setTextColor(android.graphics.Color.BLACK);
        searchText.setHintTextColor(android.graphics.Color.GRAY);
        adminSearchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }
            @Override
            public boolean onQueryTextChange(String newText) {
                applyFilters(newText);
                return true;
            }
        });

        adapter = new MaterialAdapter(this, filteredMaterials, true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadAllMaterials();

        adminTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                isShowingAdminUploads = (tab.getPosition() == 1);
                applyFilters(adminSearchView.getQuery().toString());
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        btnLogoutAdmin.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        btnAdminUpload.setOnClickListener(v -> {
            startActivity(new Intent(this, UploadActivity.class));
        });
    }

    private void loadAllMaterials() {
        db.collection("materials")
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        return;
                    }

                    if (snapshot != null) {
                        allMaterials.clear();
                        for (QueryDocumentSnapshot doc : snapshot) {
                            try {
                                Material m = doc.toObject(Material.class);
                                m.setId(doc.getId());
                                allMaterials.add(m);
                            } catch (Exception ex) {
                                android.util.Log.e("AdminActivity", "Error parsing doc", ex);
                            }
                        }
                        applyFilters(adminSearchView.getQuery().toString());
                    }
                });
    }

    private void applyFilters(String query) {
        filteredMaterials.clear();
        String adminUid = "admin@1234"; // Consistent with your admin check in MainActivity

        for (Material m : allMaterials) {
            boolean matchesTab = isShowingAdminUploads ? 
                    "admin@1234".equals(m.getUploadedBy()) : 
                    !"admin@1234".equals(m.getUploadedBy());
            
            boolean matchesSearch = m.getSubject().toLowerCase().contains(query.toLowerCase());

            if (matchesTab && matchesSearch) {
                filteredMaterials.add(m);
            }
        }
        adapter.updateList(filteredMaterials);
    }
}