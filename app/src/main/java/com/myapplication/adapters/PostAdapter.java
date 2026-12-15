
package com.myapplication.adapters;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.myapplication.R;
import com.myapplication.activities.Post;
import com.myapplication.activities.PostActivity;
import com.myapplication.firebase.FirestoreImageDAO;
import com.myapplication.firebase.IFirestoreImageCallback;
import com.myapplication.firebase.ImageUtils;
import com.myapplication.firebase.PostActionsDAO;

import java.util.ArrayList;

public class PostAdapter
        extends RecyclerView.Adapter<PostAdapter.ViewHolder> {

    private ArrayList<Post> posts;

    private final FirestoreImageDAO firestoreImageDAO;

    private final PostActionsDAO postActionsDAO;

    public PostAdapter(ArrayList<Post> posts) {

        this.posts = posts;

        firestoreImageDAO = new FirestoreImageDAO();

        postActionsDAO = new PostActionsDAO();
    }

    public static class ViewHolder
            extends RecyclerView.ViewHolder {

        ImageView ivPostImage;

        TextView tvPostTitle;
        TextView tvPostCategory;
        TextView tvPostLikes;

        public ViewHolder(View view) {

            super(view);

            ivPostImage =
                    view.findViewById(R.id.ivPostImage);

            tvPostTitle =
                    view.findViewById(R.id.tvPostTitle);

            tvPostCategory =
                    view.findViewById(R.id.tvPostCategory);

            tvPostLikes =
                    view.findViewById(R.id.tvPostLikes);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.item_post, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {

        Post post = posts.get(position);

        holder.tvPostTitle.setText(post.getTitle());

        holder.tvPostCategory.setText(post.getCategory());

        holder.tvPostLikes.setText("♡ ...");

        // טעינת מספר הלייקים

        String postId = post.getPostId();

        holder.tvPostLikes.setTag(postId);

        if (postId != null && !postId.isEmpty()) {

            postActionsDAO.getLikesCount(

                    postId,

                    new IFirestoreImageCallback<Integer>() {

                        @Override
                        public void onSuccess(Integer count) {

                            if (!postId.equals(
                                    holder.tvPostLikes.getTag())) {

                                return;
                            }

                            post.setLikes(count);

                            holder.tvPostLikes.setText(
                                    "♡ " + count);
                        }

                        @Override
                        public void onFailure(Exception error) {

                            if (postId.equals(
                                    holder.tvPostLikes.getTag())) {

                                holder.tvPostLikes.setText("♡ —");
                            }

                            Log.e("BEAUTIPS",
                                    "Likes loading failed", error);
                        }
                    });
        }

        // עיצוב התמונה

        int height = 180 + (position % 3) * 45;

        float density = holder.itemView
                .getResources()
                .getDisplayMetrics().density;

        ViewGroup.LayoutParams params =
                holder.ivPostImage.getLayoutParams();

        params.height = (int) (height * density);

        holder.ivPostImage.setLayoutParams(params);

        GradientDrawable background =
                new GradientDrawable();

        background.setColor(
                Color.parseColor("#F5C9DA"));

        background.setCornerRadius(18 * density);

        holder.ivPostImage.setBackground(background);

        holder.ivPostImage.setClipToOutline(true);

        holder.ivPostImage.setImageResource(
                android.R.drawable.ic_menu_gallery);

        // טעינת התמונה מ-Firebase

        String imageName = post.getImageUrl();

        holder.ivPostImage.setTag(imageName);

        if (imageName != null && !imageName.isEmpty()) {

            firestoreImageDAO.readFromFirestore(

                    imageName,

                    new IFirestoreImageCallback<String>() {

                        @Override
                        public void onSuccess(String base64) {

                            if (!imageName.equals(
                                    holder.ivPostImage.getTag())) {

                                return;
                            }

                            Bitmap bitmap =
                                    ImageUtils.convertBase64ToBitmap(
                                            base64);

                            if (bitmap != null) {

                                holder.ivPostImage
                                        .setImageBitmap(bitmap);
                            }
                        }

                        @Override
                        public void onFailure(Exception error) {

                            Log.e("BEAUTIPS",
                                    "Image loading failed", error);
                        }
                    });
        }

        // פתיחת הפוסט

        holder.itemView.setOnClickListener(view -> {

            Intent intent = new Intent(
                    view.getContext(),
                    PostActivity.class);

            intent.putExtra("postId", post.getPostId());

            intent.putExtra("title", post.getTitle());

            intent.putExtra(
                    "description",
                    post.getDescription());

            intent.putExtra(
                    "category",
                    post.getCategory());

            intent.putExtra(
                    "imageUrl",
                    post.getImageUrl());

            intent.putExtra(
                    "likes",
                    post.getLikes());

            intent.putExtra(
                    "userId",
                    post.getUserId());

            view.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {

        return posts.size();
    }

    public void setPosts(ArrayList<Post> posts) {

        this.posts = posts;

        notifyDataSetChanged();
    }
}
