package com.gpapak01.barbershop.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.gpapak01.barbershop.entity.Appointment;
import com.gpapak01.barbershop.service.AppointmentManager;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentManager appointmentManager;

    @GetMapping
    public ResponseEntity<List<Appointment>> getAppointments(Authentication authentication) {
        return ResponseEntity.ok(appointmentManager.getAppointments(authentication.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getAppointment(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(appointmentManager.getAppointmentById(id, authentication.getName()));
    }

    @PostMapping
    public ResponseEntity<Appointment> createAppointment(@RequestBody AppointmentRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(appointmentManager.createAppointment(request, authentication.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Appointment> updateAppointment(@PathVariable Long id,
            @RequestBody AppointmentRequest request, Authentication authentication) {
        return ResponseEntity.ok(appointmentManager.updateAppointment(id, request, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAppointment(@PathVariable Long id, Authentication authentication) {
        appointmentManager.deleteAppointment(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
