package com.example.learningresourceactivity.models;

public class UploadModel {

    private String title;
    private String fileUrl;
    private String fileType;
    private long uploadedAt;

    public UploadModel() {}

    public UploadModel(String title, String fileUrl, String fileType, long uploadedAt) {
        this.title = title;
        this.fileUrl = fileUrl;
        this.fileType = fileType;
        this.uploadedAt = uploadedAt;
    }

    public String getTitle() {
        return title;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public String getFileType() {
        return fileType;
    }

    public long getUploadedAt() {
        return uploadedAt;
    }
}
