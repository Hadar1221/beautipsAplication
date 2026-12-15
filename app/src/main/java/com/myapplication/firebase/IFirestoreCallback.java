package com.myapplication.firebase;

import com.myapplication.activities.Post;

import java.util.ArrayList;

public interface IFirestoreCallback {

    void onDataReceived(ArrayList<Post> posts);
}