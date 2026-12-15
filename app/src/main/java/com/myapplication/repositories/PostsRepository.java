
package com.myapplication.repositories;

import android.util.Log;

import com.myapplication.activities.Post;
import com.myapplication.firebase.FirestoreDAO;
import com.myapplication.firebase.IFirestoreCallback;
import com.myapplication.firebase.IFirestoreImageCallback;
import com.myapplication.firebase.PostActionsDAO;

import java.util.ArrayList;
import java.util.HashMap;

public class PostsRepository {

    private final FirestoreDAO firestoreDAO;

    private final PostActionsDAO postActionsDAO;

    public PostsRepository() {

        firestoreDAO = new FirestoreDAO();

        postActionsDAO = new PostActionsDAO();
    }

    // טעינת כל הפוסטים

    public void getAllPosts(IFirestoreCallback callback) {

        firestoreDAO.readAllDocuments(

                new IFirestoreCallback() {

                    @Override
                    public void onDataReceived(
                            ArrayList<Post> posts) {

                        HashMap<String, Integer> categoryScores =
                                new HashMap<>();

                        loadPostData(
                                posts,
                                categoryScores,
                                0,
                                callback);
                    }
                });
    }

    // טעינת נתוני הלייקים והמועדפים

    private void loadPostData(
            ArrayList<Post> posts,
            HashMap<String, Integer> categoryScores,
            int index,
            IFirestoreCallback callback) {

        if (index >= posts.size()) {

            sortPosts(posts, categoryScores);

            callback.onDataReceived(posts);

            return;
        }

        Post post = posts.get(index);

        if (post == null
                || post.getPostId() == null
                || post.getPostId().isEmpty()) {

            loadPostData(
                    posts,
                    categoryScores,
                    index + 1,
                    callback);

            return;
        }

        postActionsDAO.getLikesCount(

                post.getPostId(),

                new IFirestoreImageCallback<Integer>() {

                    @Override
                    public void onSuccess(Integer result) {

                        post.setLikes(result);

                        checkLiked(
                                posts,
                                categoryScores,
                                index,
                                callback);
                    }

                    @Override
                    public void onFailure(Exception error) {

                        Log.e(
                                "BEAUTIPS",
                                "Likes loading failed",
                                error);

                        post.setLikes(0);

                        checkLiked(
                                posts,
                                categoryScores,
                                index,
                                callback);
                    }
                });
    }

    // בדיקה אם המשתמשת אהבה את הפוסט

    private void checkLiked(
            ArrayList<Post> posts,
            HashMap<String, Integer> categoryScores,
            int index,
            IFirestoreCallback callback) {

        Post post = posts.get(index);

        postActionsDAO.isLiked(

                post.getPostId(),

                new IFirestoreImageCallback<Boolean>() {

                    @Override
                    public void onSuccess(Boolean result) {

                        if (Boolean.TRUE.equals(result)) {

                            addCategoryScore(
                                    categoryScores,
                                    post.getCategory(),
                                    3);
                        }

                        checkSaved(
                                posts,
                                categoryScores,
                                index,
                                callback);
                    }

                    @Override
                    public void onFailure(Exception error) {

                        Log.e(
                                "BEAUTIPS",
                                "Liked post loading failed",
                                error);

                        checkSaved(
                                posts,
                                categoryScores,
                                index,
                                callback);
                    }
                });
    }

    // בדיקה אם המשתמשת שמרה את הפוסט

    private void checkSaved(
            ArrayList<Post> posts,
            HashMap<String, Integer> categoryScores,
            int index,
            IFirestoreCallback callback) {

        Post post = posts.get(index);

        postActionsDAO.isSaved(

                post.getPostId(),

                new IFirestoreImageCallback<Boolean>() {

                    @Override
                    public void onSuccess(Boolean result) {

                        if (Boolean.TRUE.equals(result)) {

                            addCategoryScore(
                                    categoryScores,
                                    post.getCategory(),
                                    5);
                        }

                        loadPostData(
                                posts,
                                categoryScores,
                                index + 1,
                                callback);
                    }

                    @Override
                    public void onFailure(Exception error) {

                        Log.e(
                                "BEAUTIPS",
                                "Saved post loading failed",
                                error);

                        loadPostData(
                                posts,
                                categoryScores,
                                index + 1,
                                callback);
                    }
                });
    }

    // הוספת ניקוד לקטגוריה

    private void addCategoryScore(
            HashMap<String, Integer> categoryScores,
            String category,
            int points) {

        if (category == null || category.isEmpty()) {

            return;
        }

        int currentScore = 0;

        if (categoryScores.containsKey(category)) {

            currentScore =
                    categoryScores.get(category);
        }

        categoryScores.put(
                category,
                currentScore + points);
    }

    // חישוב הציון הסופי של הפוסט

    private long calculatePostScore(
            Post post,
            HashMap<String, Integer> categoryScores) {

        if (post == null) {

            return -1;
        }

        long popularityScore =
                (long) post.getLikes() * 2;

        int personalScore = 0;

        if (post.getCategory() != null
                && categoryScores.containsKey(
                post.getCategory())) {

            personalScore =
                    categoryScores.get(
                            post.getCategory());
        }

        return popularityScore + personalScore;
    }

    // מיון הפוסטים מהציון הגבוה לנמוך

    private void sortPosts(
            ArrayList<Post> posts,
            HashMap<String, Integer> categoryScores) {

        for (int i = 0; i < posts.size() - 1; i++) {

            for (int j = 0;
                 j < posts.size() - i - 1;
                 j++) {

                Post firstPost = posts.get(j);

                Post secondPost = posts.get(j + 1);

                long firstScore =
                        calculatePostScore(
                                firstPost,
                                categoryScores);

                long secondScore =
                        calculatePostScore(
                                secondPost,
                                categoryScores);

                if (secondScore > firstScore) {

                    posts.set(j, secondPost);

                    posts.set(j + 1, firstPost);
                }
            }
        }
    }

    // טעינת פוסטים לפי קטגוריה

    public void getPostsByCategory(
            String category,
            IFirestoreCallback callback) {

        getAllPosts(

                new IFirestoreCallback() {

                    @Override
                    public void onDataReceived(
                            ArrayList<Post> posts) {

                        ArrayList<Post> filteredPosts =
                                new ArrayList<>();

                        for (Post post : posts) {

                            if (post != null
                                    && category != null
                                    && category.equals(
                                    post.getCategory())) {

                                filteredPosts.add(post);
                            }
                        }

                        callback.onDataReceived(
                                filteredPosts);
                    }
                });
    }
}
