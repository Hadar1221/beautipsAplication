
package com.myapplication.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.myapplication.R;
import com.myapplication.activities.InspirationFolder;

import java.util.ArrayList;

public class FoldersAdapter extends
        RecyclerView.Adapter<FoldersAdapter.ViewHolder> {

    private ArrayList<InspirationFolder> folders;

    private final OnFolderClickListener listener;

    // ממשק לטיפול בלחיצות על תיקיות

    public interface OnFolderClickListener {

        void onFolderClick(InspirationFolder folder);

        void onFolderOptionsClick(InspirationFolder folder);
    }

    // בנאי

    public FoldersAdapter(
            ArrayList<InspirationFolder> folders,
            OnFolderClickListener listener) {

        this.folders = folders;

        this.listener = listener;
    }

    // ViewHolder

    public static class ViewHolder extends
            RecyclerView.ViewHolder {

        TextView tvFolderName;

        TextView tvFolderCount;

        ImageButton btnFolderOptions;

        public ViewHolder(@NonNull View itemView) {

            super(itemView);

            tvFolderName =
                    itemView.findViewById(R.id.tvFolderName);

            tvFolderCount =
                    itemView.findViewById(R.id.tvFolderCount);

            btnFolderOptions =
                    itemView.findViewById(R.id.btnFolderOptions);
        }
    }

    // יצירת תצוגה עבור תיקייה

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(
                        R.layout.item_folder,
                        parent,
                        false);

        return new ViewHolder(view);
    }

    // חיבור הנתונים לתצוגה

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {

        InspirationFolder folder =
                folders.get(position);

        // הצגת שם התיקייה

        holder.tvFolderName.setText(
                folder.getName());

        // חישוב מספר הפוסטים

        int postsCount = 0;

        if (folder.getPostIds() != null) {

            postsCount =
                    folder.getPostIds().size();
        }

        if (postsCount == 1) {

            holder.tvFolderCount.setText("פוסט אחד");

        } else {

            holder.tvFolderCount.setText(
                    postsCount + " פוסטים");
        }

        // פתיחת תיקייה

        holder.itemView.setOnClickListener(view -> {

            if (listener != null) {

                listener.onFolderClick(folder);
            }
        });

        // פתיחת אפשרויות התיקייה

        holder.btnFolderOptions
                .setOnClickListener(view -> {

                    if (listener != null) {

                        listener.onFolderOptionsClick(folder);
                    }
                });
    }

    // מספר התיקיות

    @Override
    public int getItemCount() {

        return folders.size();
    }

    // עדכון רשימת התיקיות

    public void setFolders(
            ArrayList<InspirationFolder> folders) {

        if (folders != null) {

            this.folders = folders;

        } else {

            this.folders = new ArrayList<>();
        }

        notifyDataSetChanged();
    }
}
