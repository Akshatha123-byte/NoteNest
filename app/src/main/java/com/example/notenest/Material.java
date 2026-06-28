package com.example.notenest;

public class Material {

    private String id;
    private String subject;
    private String description;
    private String url;
    private String uploadedBy;
    private long timestamp;

    // Empty constructor (required for Firestore)
    public Material() {}

    public Material(String subject, String description, String url, String uploadedBy, long timestamp) {
        this.subject = subject;
        this.description = description;
        this.url = url;
        this.uploadedBy = uploadedBy;
        this.timestamp = timestamp;
    }

    // Getters
    public String getId() { return id; }
    public String getSubject() { return subject; }
    public String getDescription() { return description; }
    public String getUrl() { return url; }
    public String getUploadedBy() { return uploadedBy; }
    public long getTimestamp() { return timestamp; }

    // Setters
    public void setId(String id) { this.id = id; }
    public void setSubject(String subject) { this.subject = subject; }
    public void setDescription(String description) { this.description = description; }
    public void setUrl(String url) { this.url = url; }
    public void setUploadedBy(String uploadedBy) { this.uploadedBy = uploadedBy; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}