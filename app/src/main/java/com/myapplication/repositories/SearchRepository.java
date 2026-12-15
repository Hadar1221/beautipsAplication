
package com.myapplication.repositories;

import com.myapplication.activities.Post;
import com.myapplication.firebase.FirestoreDAO;
import com.myapplication.firebase.IFirestoreCallback;
import com.myapplication.firebase.IFirestoreImageCallback;
import com.myapplication.firebase.SearchHistoryDAO;

import java.util.ArrayList;

public class SearchRepository {

    private final FirestoreDAO firestoreDAO;

    private final SearchHistoryDAO searchHistoryDAO;

    public SearchRepository() {

        firestoreDAO = new FirestoreDAO();

        searchHistoryDAO = new SearchHistoryDAO();
    }

    // טעינת כל הפוסטים

    public void getAllPosts(IFirestoreCallback callback) {

        firestoreDAO.readAllDocuments(callback);
    }

    // חיפוש פוסטים לפי טקסט וקטגוריה

    public ArrayList<Post> searchPosts(
            ArrayList<Post> posts,
            String searchText,
            String category) {

        ArrayList<Post> results = new ArrayList<>();

        String query = searchText == null
                ? ""
                : searchText.trim().toLowerCase();

        for (Post post : posts) {

            if (post == null) {

                continue;
            }

            String title = post.getTitle() == null
                    ? ""
                    : post.getTitle().toLowerCase();

            String description = post.getDescription() == null
                    ? ""
                    : post.getDescription().toLowerCase();

            String postCategory = post.getCategory() == null
                    ? ""
                    : post.getCategory();

            boolean matchesText =
                    query.isEmpty()
                            || title.contains(query)
                            || description.contains(query)
                            || postCategory.toLowerCase().contains(query);

            boolean matchesCategory =
                    category == null
                            || category.equals("הכל")
                            || category.equals(postCategory);

            if (matchesText && matchesCategory) {

                results.add(post);
            }
        }

        return results;
    }

    // קריאת היסטוריית החיפושים

    public void getSearchHistory(
            IFirestoreImageCallback<ArrayList<String>> callback) {

        searchHistoryDAO.readHistory(callback);
    }

    // הוספת חיפוש חדש להיסטוריה

    public void addSearch(
            String searchText,
            ArrayList<String> currentHistory,
            IFirestoreImageCallback<ArrayList<String>> callback) {

        String query = searchText == null
                ? ""
                : searchText.trim();

        ArrayList<String> history =
                new ArrayList<>(currentHistory);

        if (query.isEmpty()) {

            callback.onSuccess(history);

            return;
        }

        // מניעת כפילויות

        for (int i = history.size() - 1; i >= 0; i--) {

            if (history.get(i).equalsIgnoreCase(query)) {

                history.remove(i);
            }
        }

        // הוספת החיפוש החדש בתחילת הרשימה

        history.add(0, query);

        // שמירת עשרת החיפושים האחרונים בלבד

        while (history.size() > 10) {

            history.remove(history.size() - 1);
        }

        searchHistoryDAO.saveHistory(

                history,

                new IFirestoreImageCallback<Void>() {

                    @Override
                    public void onSuccess(Void result) {

                        callback.onSuccess(history);
                    }

                    @Override
                    public void onFailure(Exception error) {

                        callback.onFailure(error);
                    }
                });
    }

    // מחיקת היסטוריית החיפושים

    public void clearSearchHistory(
            IFirestoreImageCallback<Void> callback) {

        searchHistoryDAO.clearHistory(callback);
    }
}
