
package com.myapplication.repositories;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;

import com.myapplication.activities.Post;
import com.myapplication.firebase.IFirestoreImageCallback;
import com.myapplication.firebase.PostActionsDAO;

import java.util.ArrayList;

public class ProfileRepository {

    private final FirebaseFirestore db;

    private final PostActionsDAO postActionsDAO;

    public ProfileRepository() {

        db = FirebaseFirestore.getInstance();

        postActionsDAO = new PostActionsDAO();
    }

    public void getUserDetails(
            IFirestoreImageCallback<DocumentSnapshot> callback) {

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {

            callback.onFailure(
                    new Exception("משתמש לא מחובר"));

            return;
        }

        db.collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(snapshot ->
                        callback.onSuccess(snapshot))
                .addOnFailureListener(error ->
                        callback.onFailure(error));
    }

    public void getMyPosts(
            IFirestoreImageCallback<ArrayList<Post>> callback) {

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {

            callback.onFailure(
                    new Exception("משתמש לא מחובר"));

            return;
        }

        db.collection("posts")
                .whereEqualTo("userId", user.getUid())
                .get()
                .addOnSuccessListener(query -> {

                    ArrayList<Post> posts =
                            new ArrayList<>();

                    for (DocumentSnapshot document :
                            query.getDocuments()) {

                        Post post =
                                document.toObject(Post.class);

                        if (post != null) {

                            post.setPostId(document.getId());

                            posts.add(post);
                        }
                    }

                    callback.onSuccess(posts);
                })
                .addOnFailureListener(error ->
                        callback.onFailure(error));
    }

    public void getSavedPosts(
            IFirestoreImageCallback<ArrayList<Post>> callback) {

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {

            callback.onFailure(
                    new Exception("משתמש לא מחובר"));

            return;
        }

        db.collection("users")
                .document(user.getUid())
                .collection("savedPosts")
                .get()
                .addOnSuccessListener(query -> {

                    ArrayList<String> savedIds =
                            new ArrayList<>();

                    for (DocumentSnapshot document :
                            query.getDocuments()) {

                        savedIds.add(document.getId());
                    }

                    db.collection("posts")
                            .get()
                            .addOnSuccessListener(postsQuery -> {

                                ArrayList<Post> posts =
                                        new ArrayList<>();

                                for (DocumentSnapshot document :
                                        postsQuery.getDocuments()) {

                                    if (savedIds.contains(
                                            document.getId())) {

                                        Post post =
                                                document.toObject(
                                                        Post.class);

                                        if (post != null) {

                                            post.setPostId(
                                                    document.getId());

                                            posts.add(post);
                                        }
                                    }
                                }

                                callback.onSuccess(posts);
                            })
                            .addOnFailureListener(error ->
                                    callback.onFailure(error));
                })
                .addOnFailureListener(error ->
                        callback.onFailure(error));
    }

    public void getLikedPosts(
            IFirestoreImageCallback<ArrayList<Post>> callback) {

        db.collection("posts")
                .get()
                .addOnSuccessListener(query -> {

                    ArrayList<Post> allPosts =
                            new ArrayList<>();

                    for (DocumentSnapshot document :
                            query.getDocuments()) {

                        Post post =
                                document.toObject(Post.class);

                        if (post != null) {

                            post.setPostId(document.getId());

                            allPosts.add(post);
                        }
                    }

                    ArrayList<Post> likedPosts =
                            new ArrayList<>();

                    checkLikedPost(
                            allPosts,
                            likedPosts,
                            0,
                            callback);
                })
                .addOnFailureListener(error ->
                        callback.onFailure(error));
    }

    private void checkLikedPost(
            ArrayList<Post> allPosts,
            ArrayList<Post> likedPosts,
            int index,
            IFirestoreImageCallback<ArrayList<Post>> callback) {

        if (index >= allPosts.size()) {

            callback.onSuccess(likedPosts);

            return;
        }

        Post post = allPosts.get(index);

        postActionsDAO.isLiked(
                post.getPostId(),

                new IFirestoreImageCallback<Boolean>() {

                    @Override
                    public void onSuccess(Boolean result) {

                        if (result) {

                            likedPosts.add(post);
                        }

                        checkLikedPost(
                                allPosts,
                                likedPosts,
                                index + 1,
                                callback);
                    }

                    @Override
                    public void onFailure(Exception error) {

                        callback.onFailure(error);
                    }
                });
    }
}
