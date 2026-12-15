
package com.myapplication.firebase;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;

import com.myapplication.activities.Post;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class FirestoreDAO {

    private static final String COLLECTION_NAME = "posts";

    private static final String USERS_COLLECTION_NAME = "users";

    private ListenerRegistration listenerRegistration;

    public void addPost(String category,
                        String title,
                        String description,
                        int likes) {

        Map<String, Object> postRecord = new HashMap<>();

        postRecord.put("category", category);
        postRecord.put("title", title);
        postRecord.put("description", description);
        postRecord.put("likes", likes);

        DocumentReference docRef =
                FirebaseFirestore.getInstance()
                        .collection(COLLECTION_NAME)
                        .document();

        docRef.set(postRecord);
    }

    public void addPost(String category,
                        String title,
                        String description,
                        int likes,
                        String imageUrl,
                        String userId,
                        IFirestoreImageCallback<Void> callback) {

        Map<String, Object> postRecord = new HashMap<>();

        postRecord.put("category", category);
        postRecord.put("title", title);
        postRecord.put("description", description);
        postRecord.put("likes", likes);
        postRecord.put("imageUrl", imageUrl);
        postRecord.put("userId", userId);

        DocumentReference docRef =
                FirebaseFirestore.getInstance()
                        .collection(COLLECTION_NAME)
                        .document();

        docRef.set(postRecord)
                .addOnSuccessListener(unused ->
                        callback.onSuccess(null))
                .addOnFailureListener(error ->
                        callback.onFailure(error));
    }

    public void createDocument(String name,
                               String id,
                               int followers) {

        Map<String, Object> userRecord = new HashMap<>();

        userRecord.put("fullName", name);
        userRecord.put("id", id);
        userRecord.put("followers", followers);

        DocumentReference docRef =
                FirebaseFirestore.getInstance()
                        .collection(USERS_COLLECTION_NAME)
                        .document(id);

        docRef.set(userRecord)
                .addOnSuccessListener(unused ->
                        Log.d("DAO_FIREBASE", "SUCCESSFUL WRITE!"))
                .addOnFailureListener(error ->
                        Log.e("DAO_FIREBASE", "WRITE FAILED", error));
    }

    public void readQueryDocuments(
            String category,
            IFirestoreCallback iFirestoreCallback) {

        CollectionReference colRef =
                FirebaseFirestore.getInstance()
                        .collection(COLLECTION_NAME);

        colRef.whereEqualTo("category", category)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    ArrayList<Post> posts = new ArrayList<>();

                    for (DocumentSnapshot docSS :
                            queryDocumentSnapshots.getDocuments()) {

                        Post post = docSS.toObject(Post.class);

                        if (post != null) {

                            post.setPostId(docSS.getId());

                            posts.add(post);
                        }
                    }

                    iFirestoreCallback.onDataReceived(posts);
                })
                .addOnFailureListener(error ->
                        Log.e("DAO_FIREBASE", "READ FAILED", error));
    }

    public void readDocumentById(
            String docID,
            IFirestoreCallback iFirestoreCallback) {

        DocumentReference docRef =
                FirebaseFirestore.getInstance()
                        .collection(COLLECTION_NAME)
                        .document(docID);

        docRef.get().addOnSuccessListener(documentSnapshot -> {

            Post post = documentSnapshot.toObject(Post.class);

            ArrayList<Post> posts = new ArrayList<>();

            if (post != null) {

                post.setPostId(documentSnapshot.getId());

                posts.add(post);
            }

            iFirestoreCallback.onDataReceived(posts);

        }).addOnFailureListener(error ->
                Log.e("DAO_FIREBASE", "READ FAILED", error));
    }

    public void readAllDocuments() {

        CollectionReference colRef =
                FirebaseFirestore.getInstance()
                        .collection(COLLECTION_NAME);

        colRef.get().addOnSuccessListener(queryDocumentSnapshots -> {

            for (DocumentSnapshot docSS :
                    queryDocumentSnapshots.getDocuments()) {

                Post post = docSS.toObject(Post.class);

                if (post != null) {

                    post.setPostId(docSS.getId());

                    Log.d("DAO_FIREBASE",
                            "SUCCESSFUL READ!" + post);
                }
            }
        });
    }

    public void readAllDocuments(
            IFirestoreCallback iFirestoreCallback) {

        CollectionReference colRef =
                FirebaseFirestore.getInstance()
                        .collection(COLLECTION_NAME);

        colRef.get().addOnSuccessListener(queryDocumentSnapshots -> {

            ArrayList<Post> posts = new ArrayList<>();

            for (DocumentSnapshot docSS :
                    queryDocumentSnapshots.getDocuments()) {

                Post post = docSS.toObject(Post.class);

                if (post != null) {

                    post.setPostId(docSS.getId());

                    posts.add(post);
                }
            }

            iFirestoreCallback.onDataReceived(posts);

        }).addOnFailureListener(error ->
                Log.e("DAO_FIREBASE", "READ FAILED", error));
    }

    public void updateDocument(
            String documentID,
            String newTitle,
            String newDescription) {

        DocumentReference docRef =
                FirebaseFirestore.getInstance()
                        .collection(COLLECTION_NAME)
                        .document(documentID);

        docRef.update(
                "title", newTitle,
                "description", newDescription
        ).addOnSuccessListener(unused ->

                Log.d("DAO_FIREBASE", "SUCCESSFUL UPDATE!")

        ).addOnFailureListener(error ->

                Log.e("DAO_FIREBASE", "UPDATE FAILED", error));
    }

    public void updateDocument(
            String documentID,
            String newTitle,
            String newDescription,
            int newLikes) {

        DocumentReference docRef =
                FirebaseFirestore.getInstance()
                        .collection(COLLECTION_NAME)
                        .document(documentID);

        docRef.update(
                "title", newTitle,
                "description", newDescription,
                "likes", newLikes
        ).addOnSuccessListener(unused ->

                Log.d("DAO_FIREBASE", "SUCCESSFUL UPDATE!")

        ).addOnFailureListener(error ->

                Log.e("DAO_FIREBASE", "UPDATE FAILED", error));
    }

    public void deleteDocument(String documentID) {

        DocumentReference docRef =
                FirebaseFirestore.getInstance()
                        .collection(COLLECTION_NAME)
                        .document(documentID);

        docRef.delete()
                .addOnSuccessListener(unused ->

                        Log.d("DAO_FIREBASE", "SUCCESSFUL DELETE!")

                ).addOnFailureListener(error ->

                        Log.e("DAO_FIREBASE", "DELETE FAILED", error));
    }

    public void listenToDocumentChange(String docID) {

        DocumentReference docRef =
                FirebaseFirestore.getInstance()
                        .collection(COLLECTION_NAME)
                        .document(docID);

        docRef.addSnapshotListener(
                new EventListener<DocumentSnapshot>() {

                    @Override
                    public void onEvent(
                            @Nullable DocumentSnapshot value,
                            @Nullable FirebaseFirestoreException error) {

                        FirestoreDAO.this.onEvent(value, error);
                    }
                });
    }

    public void onEvent(
            @Nullable DocumentSnapshot value,
            @Nullable FirebaseFirestoreException error) {

        if (value != null && value.exists()) {

            Post post = value.toObject(Post.class);

            if (post != null) {

                post.setPostId(value.getId());

                Log.d("CHANGED_DAO", post.toString());
            }
        }
    }

    public void listenToAllDocumentsChange() {

        stopListening();

        CollectionReference colRef =
                FirebaseFirestore.getInstance()
                        .collection(COLLECTION_NAME);

        listenerRegistration = colRef.addSnapshotListener(
                new EventListener<QuerySnapshot>() {

                    @Override
                    public void onEvent(
                            @Nullable QuerySnapshot value,
                            @Nullable FirebaseFirestoreException error) {

                        if (error != null || value == null) {

                            return;
                        }

                        for (DocumentChange docC :
                                value.getDocumentChanges()) {

                            Post post = docC.getDocument()
                                    .toObject(Post.class);

                            if (post != null) {

                                post.setPostId(
                                        docC.getDocument().getId());

                                Log.d("DAO_MULTIPLE_CHANGES",
                                        docC.getType() + ": " + post);
                            }
                        }
                    }
                });
    }

    public void stopListening() {

        if (listenerRegistration != null) {

            listenerRegistration.remove();

            listenerRegistration = null;
        }
    }

    public void findPostsForDelete(
            String category,
            OnSuccessListener<QuerySnapshot> listener) {

        FirebaseFirestore.getInstance()
                .collection(COLLECTION_NAME)
                .whereEqualTo("category", category)
                .get()
                .addOnSuccessListener(listener);
    }
}
