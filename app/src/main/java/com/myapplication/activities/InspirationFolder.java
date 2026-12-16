
package com.myapplication.activities;

import java.util.ArrayList;

public class InspirationFolder {

    private String folderId;

    private String name;

    private ArrayList<String> postIds;

    public InspirationFolder() {

        postIds = new ArrayList<>();
    }

    public InspirationFolder(String name) {

        this.name = name;

        this.postIds = new ArrayList<>();
    }

    public String getFolderId() {

        return folderId;
    }

    public void setFolderId(String folderId) {

        this.folderId = folderId;
    }

    public String getName() {

        return name;
    }

    public void setName(String name) {

        this.name = name;
    }

    public ArrayList<String> getPostIds() {

        return postIds;
    }

    public void setPostIds(ArrayList<String> postIds) {

        this.postIds = postIds;
    }
}
