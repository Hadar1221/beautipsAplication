
package com.myapplication.firebase;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import com.myapplication.activities.InspirationFolder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class FoldersDAO {

    private final FirebaseFirestore db;

    public FoldersDAO() {

        db = FirebaseFirestore.getInstance();
    }

    // קבלת אוסף התיקיות של המשתמשת

    private CollectionReference getFoldersCollection() {

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {

            return null;
        }

        return db.collection("users")
                .document(user.getUid())
                .collection("inspirationFolders");
    }

    // יצירת תיקייה חדשה

    public void addFolder(
            String name,
            IFirestoreImageCallback<Void> callback) {

        CollectionReference folders =
                getFoldersCollection();

        if (folders == null) {

            callback.onFailure(
                    new Exception("המשתמשת אינה מחוברת"));

            return;
        }

        if (name == null || name.trim().isEmpty()) {

            callback.onFailure(
                    new Exception("יש להזין שם לתיקייה"));

            return;
        }

        Map<String, Object> data = new HashMap<>();

        data.put("name", name.trim());

        data.put("postIds", new ArrayList<String>());

        folders.document()
                .set(data)

                .addOnSuccessListener(unused -> {

                    callback.onSuccess(null);
                })

                .addOnFailureListener(error -> {

                    callback.onFailure(error);
                });
    }

    // קריאת כל התיקיות

    public void getAllFolders(
            IFirestoreImageCallback<
                    ArrayList<InspirationFolder>> callback) {

        CollectionReference folders =
                getFoldersCollection();

        if (folders == null) {

            callback.onFailure(
                    new Exception("המשתמשת אינה מחוברת"));

            return;
        }

        folders.get()

                .addOnSuccessListener(querySnapshot -> {

                    ArrayList<InspirationFolder> folderList =
                            new ArrayList<>();

                    try {

                        for (DocumentSnapshot document :
                                querySnapshot.getDocuments()) {

                            InspirationFolder folder =
                                    document.toObject(
                                            InspirationFolder.class);

                            if (folder != null) {

                                folder.setFolderId(
                                        document.getId());

                                folderList.add(folder);
                            }
                        }

                        callback.onSuccess(folderList);

                    } catch (RuntimeException error) {

                        callback.onFailure(error);
                    }
                })

                .addOnFailureListener(error -> {

                    callback.onFailure(error);
                });
    }

    // שינוי שם תיקייה

    public void renameFolder(
            String folderId,
            String newName,
            IFirestoreImageCallback<Void> callback) {

        CollectionReference folders =
                getFoldersCollection();

        if (folders == null
                || folderId == null
                || folderId.isEmpty()) {

            callback.onFailure(
                    new Exception("לא נמצאה תיקייה"));

            return;
        }

        if (newName == null
                || newName.trim().isEmpty()) {

            callback.onFailure(
                    new Exception("יש להזין שם לתיקייה"));

            return;
        }

        folders.document(folderId)

                .update("name", newName.trim())

                .addOnSuccessListener(unused -> {

                    callback.onSuccess(null);
                })

                .addOnFailureListener(error -> {

                    callback.onFailure(error);
                });
    }

    // מחיקת תיקייה

    public void deleteFolder(
            String folderId,
            IFirestoreImageCallback<Void> callback) {

        CollectionReference folders =
                getFoldersCollection();

        if (folders == null
                || folderId == null
                || folderId.isEmpty()) {

            callback.onFailure(
                    new Exception("לא נמצאה תיקייה"));

            return;
        }

        folders.document(folderId)

                .delete()

                .addOnSuccessListener(unused -> {

                    callback.onSuccess(null);
                })

                .addOnFailureListener(error -> {

                    callback.onFailure(error);
                });
    }

    // הוספת פוסט לתיקייה

    public void addPostToFolder(
            String folderId,
            String postId,
            IFirestoreImageCallback<Void> callback) {

        CollectionReference folders =
                getFoldersCollection();

        if (folders == null
                || folderId == null
                || folderId.isEmpty()
                || postId == null
                || postId.isEmpty()) {

            callback.onFailure(
                    new Exception("פרטי התיקייה או הפוסט חסרים"));

            return;
        }

        folders.document(folderId)

                .get()

                .addOnSuccessListener(document -> {

                    InspirationFolder folder =
                            document.toObject(
                                    InspirationFolder.class);

                    if (folder == null) {

                        callback.onFailure(
                                new Exception("התיקייה לא נמצאה"));

                        return;
                    }

                    ArrayList<String> postIds =
                            folder.getPostIds();

                    if (postIds == null) {

                        postIds = new ArrayList<>();
                    }

                    // מניעת שמירה כפולה

                    if (postIds.contains(postId)) {

                        callback.onSuccess(null);

                        return;
                    }

                    postIds.add(postId);

                    folders.document(folderId)

                            .update("postIds", postIds)

                            .addOnSuccessListener(unused -> {

                                callback.onSuccess(null);
                            })

                            .addOnFailureListener(error -> {

                                callback.onFailure(error);
                            });
                })

                .addOnFailureListener(error -> {

                    callback.onFailure(error);
                });
    }

    // הסרת פוסט מתיקייה

    public void removePostFromFolder(
            String folderId,
            String postId,
            IFirestoreImageCallback<Void> callback) {

        CollectionReference folders =
                getFoldersCollection();

        if (folders == null
                || folderId == null
                || folderId.isEmpty()
                || postId == null
                || postId.isEmpty()) {

            callback.onFailure(
                    new Exception("פרטי התיקייה או הפוסט חסרים"));

            return;
        }

        folders.document(folderId)

                .get()

                .addOnSuccessListener(document -> {

                    InspirationFolder folder =
                            document.toObject(
                                    InspirationFolder.class);

                    if (folder == null) {

                        callback.onFailure(
                                new Exception("התיקייה לא נמצאה"));

                        return;
                    }

                    ArrayList<String> postIds =
                            folder.getPostIds();

                    if (postIds == null
                            || !postIds.contains(postId)) {

                        callback.onSuccess(null);

                        return;
                    }

                    postIds.remove(postId);

                    folders.document(folderId)

                            .update("postIds", postIds)

                            .addOnSuccessListener(unused -> {

                                callback.onSuccess(null);
                            })

                            .addOnFailureListener(error -> {

                                callback.onFailure(error);
                            });
                })

                .addOnFailureListener(error -> {

                    callback.onFailure(error);
                });
    }
}
