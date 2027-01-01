package com.gpapak01.barbershop.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    private BarberService service;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(name = "appointment_date_time", nullable = false, unique = true)
    private LocalDateTime appointmentDateTime;

    @Column(length = 500)
    private String notes;

    public Appointment() {
    }

    public Appointment(BarberService service, AppUser user, LocalDateTime appointmentDateTime, String notes) {
        this.service = service;
        this.user = user;
        this.appointmentDateTime = appointmentDateTime;
        this.notes = notes;
    }

    public Long getId() {
        return id;
    }

    public BarberService getService() {
        return service;
    }

    public AppUser getUser() {
        return user;
    }

    public LocalDateTime getAppointmentDateTime() {
        return appointmentDateTime;
    }

    public String getNotes() {
        return notes;
    }

    public void setService(BarberService service) {
        this.service = service;
    }

    public void setUser(AppUser user) {
        this.user = user;
    }

    public void setAppointmentDateTime(LocalDateTime appointmentDateTime) {
        this.appointmentDateTime = appointmentDateTime;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
