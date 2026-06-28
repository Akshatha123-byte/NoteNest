package com.example.notenest;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class MaterialAdapter extends RecyclerView.Adapter<MaterialAdapter.ViewHolder> {

    Context context;
    List<Material> materialList;
    List<Material> fullList;
    String currentUserId;
    boolean isAdmin = false;
    List<String> starredIds = new ArrayList<>();

    public MaterialAdapter(Context context, List<Material> materialList) {
        this.context = context;
        this.materialList = materialList;
        this.fullList = new ArrayList<>(materialList);
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            this.currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            fetchStarredIds();
        } else {
            // Check if it's the hardcoded admin
            this.currentUserId = "admin@1234";
            this.isAdmin = true;
        }
    }

    public MaterialAdapter(Context context, List<Material> materialList, boolean isAdmin) {
        this(context, materialList);
        this.isAdmin = isAdmin;
    }

    private void fetchStarredIds() {
        if (currentUserId == null || currentUserId.isEmpty() || isAdmin) return;
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(currentUserId)
                .collection("starred")
                .addSnapshotListener((snapshot, e) -> {
                    if (snapshot != null) {
                        starredIds.clear();
                        for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot) {
                            starredIds.add(doc.getId());
                        }
                        notifyDataSetChanged();
                    }
                });
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_material, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Material m = materialList.get(position);
        holder.tvSubject.setText(m.getSubject());
        holder.tvDescription.setText(m.getDescription());

        // Hide star for Admin
        if (isAdmin) {
            holder.ivStar.setVisibility(View.GONE);
        } else {
            holder.ivStar.setVisibility(View.VISIBLE);
            if (starredIds.contains(m.getId())) {
                holder.ivStar.setImageResource(R.drawable.ic_star_filled);
            } else {
                holder.ivStar.setImageResource(R.drawable.ic_star_outline);
            }
        }

        // Show delete button only if current user uploaded it or is admin
        if (isAdmin || (m.getUploadedBy() != null && m.getUploadedBy().equals(currentUserId))) {
            holder.btnDelete.setVisibility(View.VISIBLE);
        } else {
            holder.btnDelete.setVisibility(View.GONE);
        }

        holder.btnView.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(m.getUrl()));
            context.startActivity(intent);
        });

        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete")
                    .setMessage("Are you sure you want to delete this material?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        FirebaseFirestore.getInstance()
                                .collection("materials")
                                .document(m.getId())
                                .delete()
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(context, "Deleted!", Toast.LENGTH_SHORT).show();
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(context, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                });
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        holder.ivStar.setOnClickListener(v -> {
            if (currentUserId != null && !currentUserId.isEmpty() && !isAdmin) {
                if (starredIds.contains(m.getId())) {
                    FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(currentUserId)
                            .collection("starred")
                            .document(m.getId())
                            .delete();
                } else {
                    FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(currentUserId)
                            .collection("starred")
                            .document(m.getId())
                            .set(m);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return materialList.size();
    }

    public void updateList(List<Material> newList) {
        this.fullList = new ArrayList<>(newList);
        if (newList != this.materialList) {
            this.materialList.clear();
            this.materialList.addAll(newList);
        }
        notifyDataSetChanged();
    }

    public void filter(String query) {
        materialList.clear();
        if (query.isEmpty()) {
            materialList.addAll(fullList);
        } else {
            for (Material m : fullList) {
                if (m.getSubject().toLowerCase().contains(query.toLowerCase())) {
                    materialList.add(m);
                }
            }
        }
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubject, tvDescription;
        Button btnView, btnDelete;
        ImageView ivStar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSubject = itemView.findViewById(R.id.tvSubject);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            btnView = itemView.findViewById(R.id.btnView);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            ivStar = itemView.findViewById(R.id.ivStar);
        }
    }
}