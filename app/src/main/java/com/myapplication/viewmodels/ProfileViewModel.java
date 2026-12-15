
package com.myapplication.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.firestore.DocumentSnapshot;
import com.myapplication.activities.Post;
import com.myapplication.firebase.IFirestoreImageCallback;
import com.myapplication.repositories.ProfileRepository;

import java.util.ArrayList;

public class ProfileViewModel extends ViewModel {

    private final ProfileRepository repository;

    private final MutableLiveData<DocumentSnapshot> userDetails =
            new MutableLiveData<>();

    private final MutableLiveData<ArrayList<Post>> myPosts =
            new MutableLiveData<>();

    private final MutableLiveData<ArrayList<Post>> savedPosts =
            new MutableLiveData<>();

    private final MutableLiveData<ArrayList<Post>> likedPosts =
            new MutableLiveData<>();

    private final MutableLiveData<String> errorMessage =
            new MutableLiveData<>();

    public ProfileViewModel() {

        repository = new ProfileRepository();
    }

    public LiveData<DocumentSnapshot> getUserDetails() {

        return userDetails;
    }

    public LiveData<ArrayList<Post>> getMyPosts() {

        return myPosts;
    }

    public LiveData<ArrayList<Post>> getSavedPosts() {

        return savedPosts;
    }

    public LiveData<ArrayList<Post>> getLikedPosts() {

        return likedPosts;
    }

    public LiveData<String> getErrorMessage() {

        return errorMessage;
    }

    public void loadProfile() {

        repository.getUserDetails(

                new IFirestoreImageCallback<DocumentSnapshot>() {

                    @Override
                    public void onSuccess(DocumentSnapshot result) {

                        userDetails.setValue(result);
                    }

                    @Override
                    public void onFailure(Exception error) {

                        errorMessage.setValue(
                                "טעינת פרטי המשתמש נכשלה");
                    }
                });

        repository.getMyPosts(

                new IFirestoreImageCallback<ArrayList<Post>>() {

                    @Override
                    public void onSuccess(ArrayList<Post> result) {

                        myPosts.setValue(result);
                    }

                    @Override
                    public void onFailure(Exception error) {

                        errorMessage.setValue(
                                "טעינת הפוסטים האישיים נכשלה");
                    }
                });

        repository.getSavedPosts(

                new IFirestoreImageCallback<ArrayList<Post>>() {

                    @Override
                    public void onSuccess(ArrayList<Post> result) {

                        savedPosts.setValue(result);
                    }

                    @Override
                    public void onFailure(Exception error) {

                        errorMessage.setValue(
                                "טעינת המועדפים נכשלה");
                    }
                });

        repository.getLikedPosts(

                new IFirestoreImageCallback<ArrayList<Post>>() {

                    @Override
                    public void onSuccess(ArrayList<Post> result) {

                        likedPosts.setValue(result);
                    }

                    @Override
                    public void onFailure(Exception error) {

                        errorMessage.setValue(
                                "טעינת הפוסטים שאהבת נכשלה");
                    }
                });
    }
}
