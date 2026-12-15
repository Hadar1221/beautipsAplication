
package com.myapplication.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.myapplication.activities.Post;
import com.myapplication.firebase.IFirestoreCallback;
import com.myapplication.repositories.PostsRepository;

import java.util.ArrayList;

public class PostsViewModel extends ViewModel {

    private final PostsRepository repository;

    private final MutableLiveData<ArrayList<Post>> posts =
            new MutableLiveData<>();

    private int requestNumber = 0;

    public PostsViewModel() {

        repository = new PostsRepository();
    }

    public LiveData<ArrayList<Post>> getPosts() {

        return posts;
    }

    // טעינת הפיד לפי האלגוריתם

    public void loadPosts() {

        final int currentRequest = ++requestNumber;

        repository.getAllPosts(

                new IFirestoreCallback() {

                    @Override
                    public void onDataReceived(
                            ArrayList<Post> result) {

                        if (currentRequest == requestNumber) {

                            posts.setValue(result);
                        }
                    }
                });
    }

    // טעינת פוסטים לפי קטגוריה

    public void loadPostsByCategory(String category) {

        final int currentRequest = ++requestNumber;

        repository.getPostsByCategory(

                category,

                new IFirestoreCallback() {

                    @Override
                    public void onDataReceived(
                            ArrayList<Post> result) {

                        if (currentRequest == requestNumber) {

                            posts.setValue(result);
                        }
                    }
                });
    }
}
