
package com.myapplication.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.myapplication.activities.InspirationFolder;
import com.myapplication.activities.Post;
import com.myapplication.firebase.IFirestoreCallback;
import com.myapplication.firebase.IFirestoreImageCallback;
import com.myapplication.repositories.FoldersRepository;

import java.util.ArrayList;

public class FoldersViewModel extends ViewModel {

    private final FoldersRepository repository;

    private final MutableLiveData<ArrayList<InspirationFolder>>
            folders = new MutableLiveData<>(new ArrayList<>());

    private final MutableLiveData<ArrayList<Post>>
            folderPosts = new MutableLiveData<>(new ArrayList<>());

    private final MutableLiveData<Boolean>
            isLoading = new MutableLiveData<>(false);

    private final MutableLiveData<Boolean>
            isUpdating = new MutableLiveData<>(false);

    private final MutableLiveData<String>
            errorMessage = new MutableLiveData<>();

    private final MutableLiveData<String>
            successMessage = new MutableLiveData<>();

    private final MutableLiveData<InspirationFolder>
            selectedFolder = new MutableLiveData<>();

    private int requestNumber = 0;

    public FoldersViewModel() {

        repository = new FoldersRepository();
    }

    // Getters

    public LiveData<ArrayList<InspirationFolder>> getFolders() {

        return folders;
    }

    public LiveData<ArrayList<Post>> getFolderPosts() {

        return folderPosts;
    }

    public LiveData<Boolean> getIsLoading() {

        return isLoading;
    }

    public LiveData<Boolean> getIsUpdating() {

        return isUpdating;
    }

    public LiveData<String> getErrorMessage() {

        return errorMessage;
    }

    public LiveData<String> getSuccessMessage() {

        return successMessage;
    }

    public LiveData<InspirationFolder> getSelectedFolder() {

        return selectedFolder;
    }

    // טעינת כל התיקיות

    public void loadFolders() {

        if (Boolean.TRUE.equals(isLoading.getValue())) {

            return;
        }

        isLoading.setValue(true);

        repository.getAllFolders(

                new IFirestoreImageCallback<
                        ArrayList<InspirationFolder>>() {

                    @Override
                    public void onSuccess(
                            ArrayList<InspirationFolder> result) {

                        folders.setValue(result);

                        isLoading.setValue(false);

                        InspirationFolder currentFolder =
                                selectedFolder.getValue();

                        if (currentFolder != null) {

                            InspirationFolder updatedFolder = null;

                            for (InspirationFolder folder : result) {

                                if (folder.getFolderId().equals(
                                        currentFolder.getFolderId())) {

                                    updatedFolder = folder;

                                    break;
                                }
                            }

                            if (updatedFolder != null) {

                                openFolder(updatedFolder);

                            } else {

                                closeFolder();
                            }
                        }
                    }

                    @Override
                    public void onFailure(Exception error) {

                        isLoading.setValue(false);

                        errorMessage.setValue(
                                "לא ניתן לטעון את התיקיות");
                    }
                });
    }

    // יצירת תיקייה חדשה

    public void addFolder(String name) {

        if (isBusy()) {

            return;
        }

        if (name == null || name.trim().isEmpty()) {

            errorMessage.setValue(
                    "יש להזין שם לתיקייה");

            return;
        }

        isUpdating.setValue(true);

        repository.addFolder(

                name.trim(),

                createCallback("התיקייה נוצרה בהצלחה"));
    }

    // שינוי שם תיקייה

    public void renameFolder(
            String folderId,
            String newName) {

        if (isBusy()) {

            return;
        }

        if (newName == null
                || newName.trim().isEmpty()) {

            errorMessage.setValue(
                    "יש להזין שם לתיקייה");

            return;
        }

        isUpdating.setValue(true);

        repository.renameFolder(

                folderId,

                newName.trim(),

                createCallback("שם התיקייה עודכן"));
    }

    // מחיקת תיקייה

    public void deleteFolder(String folderId) {

        if (isBusy()) {

            return;
        }

        isUpdating.setValue(true);

        repository.deleteFolder(

                folderId,

                createCallback("התיקייה נמחקה"));
    }

    // הוספת פוסט לתיקייה

    public void addPostToFolder(
            String folderId,
            String postId) {

        if (isBusy()) {

            return;
        }

        isUpdating.setValue(true);

        repository.addPostToFolder(

                folderId,

                postId,

                createCallback("הפוסט נשמר בתיקייה"));
    }

    // הסרת פוסט מתיקייה

    public void removePostFromFolder(
            String folderId,
            String postId) {

        if (isBusy()) {

            return;
        }

        isUpdating.setValue(true);

        repository.removePostFromFolder(

                folderId,

                postId,

                createCallback("הפוסט הוסר מהתיקייה"));
    }

    // פתיחת תיקייה והצגת הפוסטים שלה

    public void openFolder(InspirationFolder folder) {

        if (folder == null) {

            return;
        }

        final int currentRequest = ++requestNumber;

        selectedFolder.setValue(folder);

        folderPosts.setValue(new ArrayList<>());

        repository.getFolderPosts(

                folder,

                new IFirestoreCallback() {

                    @Override
                    public void onDataReceived(
                            ArrayList<Post> posts) {

                        if (currentRequest != requestNumber) {

                            return;
                        }

                        if (posts != null) {

                            folderPosts.setValue(posts);

                        } else {

                            folderPosts.setValue(
                                    new ArrayList<>());
                        }
                    }
                });
    }

    // חזרה לרשימת התיקיות

    public void closeFolder() {

        requestNumber++;

        selectedFolder.setValue(null);

        folderPosts.setValue(new ArrayList<>());
    }

    // בדיקה האם מתבצעת פעולה

    private boolean isBusy() {

        return Boolean.TRUE.equals(isUpdating.getValue())

                || Boolean.TRUE.equals(isLoading.getValue());
    }

    // Callback משותף לפעולות העדכון

    private IFirestoreImageCallback<Void> createCallback(
            String message) {

        return new IFirestoreImageCallback<Void>() {

            @Override
            public void onSuccess(Void result) {

                isUpdating.setValue(false);

                loadFolders();

                successMessage.setValue(message);
            }

            @Override
            public void onFailure(Exception error) {

                isUpdating.setValue(false);

                errorMessage.setValue(
                        "הפעולה נכשלה, נסי שוב");
            }
        };
    }

    // ניקוי הודעות לאחר הצגתן

    public void clearMessages() {

        errorMessage.setValue(null);

        successMessage.setValue(null);
    }
}
