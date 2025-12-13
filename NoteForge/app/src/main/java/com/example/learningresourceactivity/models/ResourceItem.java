package com.example.learningresourceactivity.models;

import androidx.annotation.NonNull;

public class ResourceItem {

    public String title;
    public String description;
    public String subject;
    public String fileUrl;
    public String fileType;
    public String uploader;
    public String uploaderType;
    public long timestamp;

    public ResourceItem() {}

    public ResourceItem(String title, String description, String subject,
                        String fileUrl, String fileType,
                        String uploader, String uploaderType,
                        long timestamp) {
        this.title = title;
        this.description = description;
        this.subject = subject;
        this.fileUrl = fileUrl;
        this.fileType = fileType;
        this.uploader = uploader;
        this.uploaderType = uploaderType;
        this.timestamp = timestamp;
    }

    @NonNull
    @Override
    public String toString() {
        return "ResourceItem{" +
                "title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", subject='" + subject + '\'' +
                ", fileUrl='" + fileUrl + '\'' +
                ", fileType='" + fileType + '\'' +
                ", uploader='" + uploader + '\'' +
                ", uploaderType='" + uploaderType + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
