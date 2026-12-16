
package com.myapplication.repositories;

import com.myapplication.activities.InspirationFolder;
import com.myapplication.activities.Post;
import com.myapplication.firebase.FoldersDAO;
import com.myapplication.firebase.FirestoreDAO;
import com.myapplication.firebase.IFirestoreCallback;
import com.myapplication.firebase.IFirestoreImageCallback;

import java.util.ArrayList;

public class FoldersRepository {

    private final FoldersDAO foldersDAO;

    private final FirestoreDAO firestoreDAO;

    public FoldersRepository() {

        foldersDAO = new FoldersDAO();

        firestoreDAO = new FirestoreDAO();
    }

    // יצירת תיקייה

    public void addFolder(
            String name,
            IFirestoreImageCallback<Void> callback) {

        foldersDAO.addFolder(name, callback);
    }

    // קבלת כל התיקיות

    public void getAllFolders(
            IFirestoreImageCallback<
                    ArrayList<InspirationFolder>> callback) {

        foldersDAO.getAllFolders(callback);
    }

    // שינוי שם תיקייה

    public void renameFolder(
            String folderId,
            String newName,
            IFirestoreImageCallback<Void> callback) {

        foldersDAO.renameFolder(
                folderId,
                newName,
                callback);
    }

    // מחיקת תיקייה

    public void deleteFolder(
            String folderId,
            IFirestoreImageCallback<Void> callback) {

        foldersDAO.deleteFolder(
                folderId,
                callback);
    }

    // הוספת פוסט לתיקייה

    public void addPostToFolder(
            String folderId,
            String postId,
            IFirestoreImageCallback<Void> callback) {

        foldersDAO.addPostToFolder(
                folderId,
                postId,
                callback);
    }

    // הסרת פוסט מתיקייה

    public void removePostFromFolder(
            String folderId,
            String postId,
            IFirestoreImageCallback<Void> callback) {

        foldersDAO.removePostFromFolder(
                folderId,
                postId,
                callback);
    }

    // קבלת הפוסטים שנמצאים בתיקייה

    public void getFolderPosts(
            InspirationFolder folder,
            IFirestoreCallback callback) {

        ArrayList<Post> folderPosts =
                new ArrayList<>();

        if (folder == null
                || folder.getPostIds() == null
                || folder.getPostIds().isEmpty()) {

            callback.onDataReceived(folderPosts);

            return;
        }

        firestoreDAO.readAllDocuments(

                new IFirestoreCallback() {

                    @Override
                    public void onDataReceived(
                            ArrayList<Post> posts) {

                        if (posts != null) {

                            for (Post post : posts) {

                                if (post != null
                                        && folder.getPostIds()
                                        .contains(post.getPostId())) {

                                    folderPosts.add(post);
                                }
                            }
                        }

                        callback.onDataReceived(folderPosts);
                    }
                });
    }
}
