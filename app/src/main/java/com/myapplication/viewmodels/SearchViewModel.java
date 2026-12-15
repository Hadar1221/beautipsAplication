
package com.myapplication.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.myapplication.activities.Post;
import com.myapplication.firebase.IFirestoreCallback;
import com.myapplication.firebase.IFirestoreImageCallback;
import com.myapplication.repositories.SearchRepository;

import java.util.ArrayList;

public class SearchViewModel extends ViewModel {

    private final SearchRepository repository;

    private final MutableLiveData<ArrayList<Post>> searchResults =
            new MutableLiveData<>(new ArrayList<>());

    private final MutableLiveData<ArrayList<String>> searchHistory =
            new MutableLiveData<>(new ArrayList<>());

    private final MutableLiveData<Boolean> isLoading =
            new MutableLiveData<>(false);

    private final MutableLiveData<Boolean> isHistoryUpdating =
            new MutableLiveData<>(false);

    private final MutableLiveData<String> errorMessage =
            new MutableLiveData<>();

    private ArrayList<Post> allPosts = new ArrayList<>();

    private String selectedCategory = "הכל";

    private String searchText = "";

    private boolean historyLoaded = false;

    public SearchViewModel() {

        repository = new SearchRepository();
    }

    // החזרת תוצאות החיפוש

    public LiveData<ArrayList<Post>> getSearchResults() {

        return searchResults;
    }

    // החזרת היסטוריית החיפושים

    public LiveData<ArrayList<String>> getSearchHistory() {

        return searchHistory;
    }

    // מצב טעינה

    public LiveData<Boolean> getIsLoading() {

        return isLoading;
    }

    public LiveData<Boolean> getIsHistoryUpdating() {

        return isHistoryUpdating;
    }

    // הודעות שגיאה

    public LiveData<String> getErrorMessage() {

        return errorMessage;
    }

    // טעינת כל הפוסטים

    public void loadPosts() {

        if (Boolean.TRUE.equals(isLoading.getValue())) {

            return;
        }

        isLoading.setValue(true);

        repository.getAllPosts(

                new IFirestoreCallback() {

                    @Override
                    public void onDataReceived(
                            ArrayList<Post> posts) {

                        allPosts = posts == null
                                ? new ArrayList<>()
                                : posts;

                        filterPosts();

                        isLoading.setValue(false);
                    }
                });
    }

    // טעינת היסטוריית החיפושים

    public void loadSearchHistory() {

        if (Boolean.TRUE.equals(
                isHistoryUpdating.getValue())) {

            return;
        }

        isHistoryUpdating.setValue(true);

        repository.getSearchHistory(

                new IFirestoreImageCallback<ArrayList<String>>() {

                    @Override
                    public void onSuccess(
                            ArrayList<String> result) {

                        historyLoaded = true;

                        searchHistory.setValue(result);

                        isHistoryUpdating.setValue(false);
                    }

                    @Override
                    public void onFailure(Exception error) {

                        historyLoaded = false;

                        isHistoryUpdating.setValue(false);

                        errorMessage.setValue(
                                "לא ניתן לטעון את היסטוריית החיפושים");
                    }
                });
    }

    // ביצוע חיפוש

    public void search(String text) {

        searchText = text == null
                ? ""
                : text.trim();

        filterPosts();

        if (!searchText.isEmpty()) {

            saveSearch(searchText);
        }
    }

    // בחירת קטגוריה

    public void selectCategory(String category) {

        selectedCategory = category;

        filterPosts();
    }

    public String getSelectedCategory() {

        return selectedCategory;
    }

    public String getSearchText() {

        return searchText;
    }

    // סינון הפוסטים

    private void filterPosts() {

        ArrayList<Post> results =
                repository.searchPosts(
                        allPosts,
                        searchText,
                        selectedCategory);

        searchResults.setValue(results);
    }

    // שמירת חיפוש בהיסטוריה

    private void saveSearch(String text) {

        if (!historyLoaded
                || Boolean.TRUE.equals(
                isHistoryUpdating.getValue())) {

            return;
        }

        ArrayList<String> currentHistory =
                searchHistory.getValue();

        if (currentHistory == null) {

            currentHistory = new ArrayList<>();
        }

        isHistoryUpdating.setValue(true);

        repository.addSearch(

                text,

                currentHistory,

                new IFirestoreImageCallback<ArrayList<String>>() {

                    @Override
                    public void onSuccess(
                            ArrayList<String> result) {

                        searchHistory.setValue(result);

                        isHistoryUpdating.setValue(false);
                    }

                    @Override
                    public void onFailure(Exception error) {

                        isHistoryUpdating.setValue(false);

                        errorMessage.setValue(
                                "לא ניתן לשמור את החיפוש");
                    }
                });
    }

    // מחיקת היסטוריית החיפושים

    public void clearSearchHistory() {

        if (Boolean.TRUE.equals(
                isHistoryUpdating.getValue())) {

            return;
        }

        isHistoryUpdating.setValue(true);

        repository.clearSearchHistory(

                new IFirestoreImageCallback<Void>() {

                    @Override
                    public void onSuccess(Void result) {

                        historyLoaded = true;

                        searchHistory.setValue(
                                new ArrayList<>());

                        isHistoryUpdating.setValue(false);
                    }

                    @Override
                    public void onFailure(Exception error) {

                        isHistoryUpdating.setValue(false);

                        errorMessage.setValue(
                                "לא ניתן למחוק את ההיסטוריה");
                    }
                });
    }
}
