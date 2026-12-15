
package com.myapplication.firebase;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class SearchHistoryDAO {

    private final FirebaseFirestore db;

    public SearchHistoryDAO() {

        db = FirebaseFirestore.getInstance();
    }

    // קבלת המסמך של היסטוריית המשתמש

    private DocumentReference getHistoryDocument() {

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {

            return null;
        }

        return db.collection("users")
                .document(user.getUid())
                .collection("searchHistory")
                .document("history");
    }

    // קריאת היסטוריית החיפושים

    public void readHistory(
            IFirestoreImageCallback<ArrayList<String>> callback) {

        DocumentReference document = getHistoryDocument();

        if (document == null) {

            callback.onFailure(
                    new Exception("User not connected"));

            return;
        }

        document.get()

                .addOnSuccessListener(snapshot -> {

                    ArrayList<String> history =
                            new ArrayList<>();

                    Object data = snapshot.get("searches");

                    if (data instanceof java.util.List) {

                        for (Object item :
                                (java.util.List<?>) data) {

                            if (item instanceof String) {

                                history.add((String) item);
                            }
                        }
                    }

                    callback.onSuccess(history);
                })

                .addOnFailureListener(error ->

                        callback.onFailure(error));
    }

    // שמירת היסטוריית החיפושים

    public void saveHistory(
            ArrayList<String> history,
            IFirestoreImageCallback<Void> callback) {

        DocumentReference document = getHistoryDocument();

        if (document == null) {

            callback.onFailure(
                    new Exception("User not connected"));

            return;
        }

        Map<String, Object> data = new HashMap<>();

        data.put("searches", history);

        document.set(data)

                .addOnSuccessListener(unused ->

                        callback.onSuccess(null))

                .addOnFailureListener(error ->

                        callback.onFailure(error));
    }

    // מחיקת היסטוריית החיפושים

    public void clearHistory(
            IFirestoreImageCallback<Void> callback) {

        DocumentReference document = getHistoryDocument();

        if (document == null) {

            callback.onFailure(
                    new Exception("User not connected"));

            return;
        }

        document.delete()

                .addOnSuccessListener(unused ->

                        callback.onSuccess(null))

                .addOnFailureListener(error ->

                        callback.onFailure(error));
    }
}
