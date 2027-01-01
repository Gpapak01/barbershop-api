package com.gpapak01.barbershop.controller;

import java.time.LocalDateTime;

// API input uses IDs; the manager looks up the actual database records.
public class AppointmentRequest {

    private Long id;
    private Long serviceId;
    private Long userId;
    private LocalDateTime appointmentDateTime;
    private String notes;

    public Long getId() { return id; }
    public Long getServiceId() { return serviceId; }
    public Long getUserId() { return userId; }
    public LocalDateTime getAppointmentDateTime() { return appointmentDateTime; }
    public String getNotes() { return notes; }

    public void setId(Long id) { this.id = id; }
    public void setServiceId(Long serviceId) { this.serviceId = serviceId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setAppointmentDateTime(LocalDateTime appointmentDateTime) { this.appointmentDateTime = appointmentDateTime; }
    public void setNotes(String notes) { this.notes = notes; }
}
