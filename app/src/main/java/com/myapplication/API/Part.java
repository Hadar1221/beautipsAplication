
package com.myapplication.API;

public class Part {

    private String text;

    private FileData file_data;

    public Part(String text) {

        this.text = text;
    }

    public Part(String mimeType, String fileUri) {

        this.file_data = new FileData(mimeType, fileUri);
    }

    private static class FileData {

        private String mime_type;

        private String file_uri;

        public FileData(String mimeType, String fileUri) {

            this.mime_type = mimeType;

            this.file_uri = fileUri;
        }
    }
}
