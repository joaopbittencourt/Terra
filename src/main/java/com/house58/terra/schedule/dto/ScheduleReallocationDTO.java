package com.house58.terra.schedule.dto;

import com.house58.terra.schedule.entity.SShedule;
import com.house58.terra.schedule.enumm.SessionIdEnum;

import java.util.List;
import java.util.UUID;

public class ScheduleReallocationDTO {
    private UUID therapistId;
    private UUID therapyId;
    private SessionIdEnum sessionIdEnum;
    private UUID scheduleId;

    public UUID getTherapistId() {
        return therapistId;
    }

    public void setTherapistId(UUID therapistId) {
        this.therapistId = therapistId;
    }

    public UUID getTherapyId() {
        return therapyId;
    }

    public void setTherapyId(UUID therapyId) {
        this.therapyId = therapyId;
    }

    public SessionIdEnum getSessionIdEnum() {
        return sessionIdEnum;
    }

    public void setSessionIdEnum(SessionIdEnum sessionIdEnum) {
        this.sessionIdEnum = sessionIdEnum;
    }

    public UUID getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(UUID scheduleId) {
        this.scheduleId = scheduleId;
    }
}
