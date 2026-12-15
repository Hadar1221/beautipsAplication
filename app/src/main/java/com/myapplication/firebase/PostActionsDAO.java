
package com.myapplication.firebase;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.CollectionReference;

import java.util.HashMap;
import java.util.Map;

public class PostActionsDAO {

    private final FirebaseFirestore db;

    public PostActionsDAO() {

        db = FirebaseFirestore.getInstance();
    }

    private DocumentReference getLikeDocument(String postId) {

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null || postId == null || postId.isEmpty()) {

            return null;
        }

        return db.collection("posts")
                .document(postId)
                .collection("likes")
                .document(user.getUid());
    }

    private DocumentReference getSavedDocument(String postId) {

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null || postId == null || postId.isEmpty()) {

            return null;
        }

        return db.collection("users")
                .document(user.getUid())
                .collection("savedPosts")
                .document(postId);
    }

    // בדיקה האם המשתמש נתן לייק

    public void isLiked(
            String postId,
            IFirestoreImageCallback<Boolean> callback) {

        DocumentReference doc = getLikeDocument(postId);

        checkDocument(doc, callback);
    }

    // הוספת לייק או ביטול לייק

    public void setLiked(
            String postId,
            boolean liked,
            IFirestoreImageCallback<Void> callback) {

        DocumentReference doc = getLikeDocument(postId);

        saveAction(doc, postId, liked, callback);
    }

    // ספירת כל הלייקים של הפוסט

    public void getLikesCount(
            String postId,
            IFirestoreImageCallback<Integer> callback) {

        if (postId == null || postId.isEmpty()) {

            callback.onFailure(
                    new Exception("מזהה פוסט לא תקין"));

            return;
        }

        CollectionReference likesCollection =
                db.collection("posts")
                        .document(postId)
                        .collection("likes");

        likesCollection.get()
                .addOnSuccessListener(query -> {

                    int count = query.size();

                    callback.onSuccess(count);
                })
                .addOnFailureListener(error -> {

                    callback.onFailure(error);
                });
    }

    // בדיקה האם הפוסט שמור

    public void isSaved(
            String postId,
            IFirestoreImageCallback<Boolean> callback) {

        DocumentReference doc = getSavedDocument(postId);

        checkDocument(doc, callback);
    }

    // שמירה או הסרה מהמועדפים

    public void setSaved(
            String postId,
            boolean saved,
            IFirestoreImageCallback<Void> callback) {

        DocumentReference doc = getSavedDocument(postId);

        saveAction(doc, postId, saved, callback);
    }

    private void checkDocument(
            DocumentReference doc,
            IFirestoreImageCallback<Boolean> callback) {

        if (doc == null) {

            callback.onFailure(
                    new Exception("משתמש או פוסט לא תקין"));

            return;
        }

        doc.get()
                .addOnSuccessListener(snapshot -> {

                    callback.onSuccess(snapshot.exists());
                })
                .addOnFailureListener(error -> {

                    callback.onFailure(error);
                });
    }

    private void saveAction(
            DocumentReference doc,
            String postId,
            boolean selected,
            IFirestoreImageCallback<Void> callback) {

        if (doc == null) {

            callback.onFailure(
                    new Exception("משתמש או פוסט לא תקין"));

            return;
        }

        if (selected) {

            Map<String, Object> data = new HashMap<>();

            data.put("postId", postId);

            doc.set(data)
                    .addOnSuccessListener(unused -> {

                        callback.onSuccess(null);
                    })
                    .addOnFailureListener(error -> {

                        callback.onFailure(error);
                    });

        } else {

            doc.delete()
                    .addOnSuccessListener(unused -> {

                        callback.onSuccess(null);
                    })
                    .addOnFailureListener(error -> {

                        callback.onFailure(error);
                    });
        }
    }
}
