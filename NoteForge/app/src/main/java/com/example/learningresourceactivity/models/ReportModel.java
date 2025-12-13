package com.example.learningresourceactivity.models;

public class ReportModel {
    private String id; // Firestore document ID
    private String title;
    private String reportedBy;
    private String reason;
    private String fileUrl;
    private String fileType;

    public ReportModel() {} // Required by Firestore

    public ReportModel(String id, String title, String reportedBy, String reason, String fileUrl, String fileType) {
        this.id = id;
        this.title = title;
        this.reportedBy = reportedBy;
        this.reason = reason;
        this.fileUrl = fileUrl;
        this.fileType = fileType;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getReportedBy() { return reportedBy; }
    public String getReason() { return reason; }
    public String getFileUrl() { return fileUrl; }
    public String getFileType() { return fileType; }
}
