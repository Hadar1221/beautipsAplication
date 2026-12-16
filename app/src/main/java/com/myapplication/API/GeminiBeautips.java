
package com.myapplication.API;

import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.myapplication.BuildConfig;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class GeminiBeautips {

    private static final String TAG = "GeminiBeautips";

    private static final String MODEL_NAME =
            "gemini-3.5-flash-lite";

    private static final String GENERATE_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/"
                    + MODEL_NAME + ":generateContent";

    private static final String UPLOAD_URL =
            "https://generativelanguage.googleapis.com/upload/v1beta/files";

    private final OkHttpClient client =
            new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(120, TimeUnit.SECONDS)
                    .writeTimeout(120, TimeUnit.SECONDS)
                    .build();

    private final Gson gson = new Gson();

    public interface BeautipsCallback {

        void onResult(String answer);

        void onError(String errorMessage);
    }

    public void getRecommendation(
            String question,
            BeautipsCallback callback) {

        String prompt =
                "You are the AI assistant of Beautips, "
                        + "an inspiration app for fashion, beauty, "
                        + "food, room design and travel. "
                        + "Give helpful, safe and age-appropriate recommendations. "
                        + "Do not judge physical appearance. "
                        + "Answer in Hebrew. "
                        + question;

        GeminiRequest geminiRequest =
                new GeminiRequest(prompt);

        sendGenerateRequest(geminiRequest, callback);
    }

    public void analyzeImage(
            File imageFile,
            String mimeType,
            String question,
            BeautipsCallback callback) {

        String effectiveMimeType =
                (mimeType != null && !mimeType.trim().isEmpty())
                        ? mimeType.trim()
                        : "image/jpeg";

        if (!effectiveMimeType.startsWith("image/")) {

            callback.onError("ניתן להעלות תמונות בלבד");

            return;
        }

        String prompt =
                "Analyze this image for Beautips. "
                        + "Describe relevant objects, colors and styles. "
                        + "Do not identify people or judge their appearance. "
                        + "Answer in Hebrew. "
                        + question;

        new Thread(() -> {

            if (imageFile == null || !imageFile.exists()) {

                callback.onError("קובץ התמונה לא נמצא");

                return;
            }

            if (imageFile.length() > 10 * 1024 * 1024) {

                callback.onError("התמונה גדולה מדי");

                return;
            }

            byte[] imageBytes;

            try (InputStream inputStream =
                         new FileInputStream(imageFile);

                 ByteArrayOutputStream buffer =
                         new ByteArrayOutputStream()) {

                byte[] chunk = new byte[8192];

                int bytesRead;

                while ((bytesRead =
                        inputStream.read(chunk)) != -1) {

                    buffer.write(chunk, 0, bytesRead);
                }

                imageBytes = buffer.toByteArray();

            } catch (IOException e) {

                Log.e(TAG, "Failed to read image", e);

                callback.onError("שגיאה בקריאת התמונה");

                return;
            }

            Request uploadRequest =
                    new Request.Builder()

                            .url(UPLOAD_URL)

                            .addHeader(
                                    "x-goog-api-key",
                                    BuildConfig.GEMINI_API_KEY)

                            .addHeader(
                                    "X-Goog-Upload-Protocol",
                                    "raw")

                            .addHeader(
                                    "Content-Type",
                                    effectiveMimeType)

                            .post(RequestBody.create(
                                    imageBytes,
                                    MediaType.parse(effectiveMimeType)))

                            .build();

            try (Response uploadResponse =
                         client.newCall(uploadRequest).execute()) {

                if (!uploadResponse.isSuccessful()
                        || uploadResponse.body() == null) {

                    callback.onError(
                            "שגיאה בהעלאת התמונה: "
                                    + uploadResponse.code());

                    return;
                }

                String uploadJson =
                        uploadResponse.body().string();

                JsonObject root =
                        gson.fromJson(
                                uploadJson,
                                JsonObject.class);

                JsonObject fileObj =
                        (root != null
                                && root.has("file")
                                && root.get("file").isJsonObject())

                                ? root.getAsJsonObject("file")

                                : null;

                String fileUri =
                        (fileObj != null
                                && fileObj.has("uri")
                                && !fileObj.get("uri").isJsonNull())

                                ? fileObj.get("uri").getAsString()

                                : null;

                if (fileUri == null || fileUri.isEmpty()) {

                    callback.onError(
                            "לא התקבל מזהה לתמונה");

                    return;
                }

                GeminiRequest geminiRequest =
                        new GeminiRequest(
                                prompt,
                                effectiveMimeType,
                                fileUri);

                sendGenerateRequest(
                        geminiRequest,
                        callback);

            } catch (IOException | RuntimeException e) {

                Log.e(TAG, "Image upload failed", e);

                callback.onError(
                        "שגיאה בעת העלאת התמונה");
            }

        }).start();
    }

    private void sendGenerateRequest(
            GeminiRequest geminiRequest,
            BeautipsCallback callback) {

        String json = gson.toJson(geminiRequest);

        MediaType jsonType =
                MediaType.get(
                        "application/json; charset=utf-8");

        RequestBody body =
                RequestBody.create(json, jsonType);

        Request request =
                new Request.Builder()

                        .url(GENERATE_URL)

                        .addHeader(
                                "x-goog-api-key",
                                BuildConfig.GEMINI_API_KEY)

                        .post(body)

                        .build();

        client.newCall(request).enqueue(new Callback() {

            @Override
            public void onFailure(
                    Call call,
                    IOException e) {

                Log.e(TAG, "Network request failed", e);

                callback.onError(
                        "שגיאת תקשורת ברשת");
            }

            @Override
            public void onResponse(
                    Call call,
                    Response response) {

                try (Response res = response) {

                    if (res.isSuccessful()
                            && res.body() != null) {

                        String jsonResponse =
                                res.body().string();

                        GeminiResponse geminiResponse =
                                gson.fromJson(
                                        jsonResponse,
                                        GeminiResponse.class);

                        String answer =
                                geminiResponse != null

                                        ? geminiResponse.getAnswer()

                                        : "לא התקבלה תשובה";

                        callback.onResult(answer);

                    } else {

                        callback.onError(
                                "שגיאה מהשרת: "
                                        + res.code());
                    }

                } catch (IOException | RuntimeException e) {

                    Log.e(TAG, "Response error", e);

                    callback.onError(
                            "שגיאה בקריאת תשובת השרת");
                }
            }
        });
    }
}
