package com.campus.radarapp.data.model;

public class ReportRequest {
    public final String targetUserId;
    public final String targetSlotId;
    public final String reason;
    public final String comment;

    public ReportRequest(String targetUserId, String targetSlotId, String reason, String comment) {
        this.targetUserId = targetUserId;
        this.targetSlotId = targetSlotId;
        this.reason = reason;
        this.comment = comment;
    }
}
