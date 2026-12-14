package com.myapplication;

import java.util.ArrayList;

public interface IFirestoreCallback {

    void onDataReceived(ArrayList<Post> posts);
}