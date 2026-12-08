package com.campus.radarapp.data.model;

public class SlotRequest {
    public String subject;
    public String locationId;
    public String status;
    public String startTime; // ISO-8601 Instant (UTC)
    public String endTime;
    public String note;
    public int maxParticipants;
}
