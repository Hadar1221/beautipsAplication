
package com.myapplication.API;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class GeminiRequest {

    private List<Content> contents;

    public GeminiRequest(String question) {

        contents = Collections.singletonList(
                new Content(question)
        );
    }

    public GeminiRequest(
            String question,
            String mimeType,
            String fileUri) {

        contents = Collections.singletonList(
                new Content(question, mimeType, fileUri)
        );
    }

    private static class Content {

        private List<Part> parts;

        public Content(String question) {

            parts = Collections.singletonList(
                    new Part(question)
            );
        }

        public Content(
                String question,
                String mimeType,
                String fileUri) {

            parts = Arrays.asList(

                    new Part(question),

                    new Part(mimeType, fileUri)
            );
        }
    }
}
