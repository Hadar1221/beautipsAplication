package com.myapplication.activities;

public class Post {

    private String category;
    private String title;
    private String description;
    private int likes;
    private String imageUrl;
    private String userId;

    public Post() {}

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return "\n\n****************************\nקטגוריה: "
                + this.getCategory()
                + "\nכותרת: " + this.getTitle()
                + "\nתיאור: " + this.getDescription()
                + "\nלייקים: " + this.getLikes()
                + "\n****************************\n\n";
    }
}
