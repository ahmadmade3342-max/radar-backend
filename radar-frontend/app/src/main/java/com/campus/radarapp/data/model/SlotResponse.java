package com.campus.radarapp.data.model;

public class SlotResponse {
    public String id;
    public String authorId;
    public String authorDisplayName;
    public String filiere;
    public int niveau;
    public String subject;
    public String locationId;
    public String locationName; // null si non visible
    public String status;
    public String startTime;
    public String endTime;
    public String note; // null si non visible
    public int maxParticipants;
    public long remainingParticipants;
    public String createdAt;
}
