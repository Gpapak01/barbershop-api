package com.gpapak01.barbershop.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.gpapak01.barbershop.controller.AppointmentRequest;
import com.gpapak01.barbershop.entity.Appointment;
import com.gpapak01.barbershop.entity.AppUser;
import com.gpapak01.barbershop.entity.BarberService;
import com.gpapak01.barbershop.repository.AppointmentRepository;
import com.gpapak01.barbershop.repository.BarberServiceRepository;
import com.gpapak01.barbershop.repository.UserRepository;

@Service
public class AppointmentManager {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private BarberServiceRepository serviceRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Appointment> getAppointments(String username) {
        AppUser currentUser = getCurrentUser(username);
        if (isAdmin(currentUser)) {
            return appointmentRepository.findAll();
        }
        return appointmentRepository.findByUserId(currentUser.getId());
    }

    public Appointment getAppointmentById(Long id, String username) {
        AppUser currentUser = getCurrentUser(username);
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
        if (!isAdmin(currentUser) && !appointment.getUser().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This appointment belongs to another customer");
        }
        return appointment;
    }

    public Appointment createAppointment(AppointmentRequest request, String username) {
        AppUser currentUser = getCurrentUser(username);
        AppUser owner = currentUser;
        if (isAdmin(currentUser)) {
            if (request.getUserId() == null) {
                throw badRequest("An admin must supply the customer's userId");
            }
            owner = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> badRequest("Customer does not exist"));
            if (!"GUEST".equals(owner.getRole().getName())) {
                throw badRequest("The customer must have the GUEST role");
            }
        } else if (request.getUserId() != null) {
            throw badRequest("Guests must omit userId; the authenticated account owns the appointment");
        }
        BarberService service = validate(request, null);
        Appointment appointment = new Appointment(service, owner, request.getAppointmentDateTime(), request.getNotes());
        return saveAppointment(appointment);
    }

    public Appointment updateAppointment(Long id, AppointmentRequest request, String username) {
        // Check ownership before inspecting input or changing anything.
        Appointment appointment = getAppointmentById(id, username);
        if (request.getUserId() != null) {
            throw badRequest("Omit userId when updating; an appointment's owner cannot change");
        }
        BarberService service = validate(request, appointment);
        appointment.setService(service);
        appointment.setAppointmentDateTime(request.getAppointmentDateTime());
        appointment.setNotes(request.getNotes());
        return saveAppointment(appointment);
    }

    public void deleteAppointment(Long id, String username) {
        appointmentRepository.delete(getAppointmentById(id, username));
    }

    private BarberService validate(AppointmentRequest request, Appointment existing) {
        if (request.getId() != null) {
            throw badRequest("Do not supply an ID in the request body");
        }
        if (request.getServiceId() == null || request.getAppointmentDateTime() == null) {
            throw badRequest("serviceId and appointmentDateTime are required");
        }
        if (request.getNotes() != null && request.getNotes().length() > 500) {
            throw badRequest("Notes must not exceed 500 characters");
        }
        BarberService service = serviceRepository.findById(request.getServiceId())
                .orElseThrow(() -> badRequest("Service does not exist"));
        LocalDateTime time = request.getAppointmentDateTime();
        if (time.getMinute() != 0 || time.getSecond() != 0 || time.getNano() != 0) {
            throw badRequest("Appointments must start on a whole hour and last one hour");
        }
        if (time.getHour() < 9 || time.getHour() > 17) {
            throw badRequest("Opening hours are 09:00 to 18:00 daily; last appointment starts at 17:00");
        }
        boolean bookingChanged = existing == null
                || !time.equals(existing.getAppointmentDateTime())
                || !service.getId().equals(existing.getService().getId());
        if (bookingChanged) {
            if (!time.isAfter(LocalDateTime.now(ZoneId.of("Europe/Bucharest")))) {
                throw badRequest("New or rescheduled appointments must be in the future");
            }
            if (!Boolean.TRUE.equals(service.getActive())) {
                throw badRequest("This service is inactive and cannot accept new bookings");
            }
        }
        boolean slotTaken = existing == null
                ? appointmentRepository.existsByAppointmentDateTime(time)
                : appointmentRepository.existsByAppointmentDateTimeAndIdNot(time, existing.getId());
        if (slotTaken) {
            throw badRequest("This appointment slot is already booked");
        }
        return service;
    }

    private Appointment saveAppointment(Appointment appointment) {
        try {
            return appointmentRepository.saveAndFlush(appointment);
        } catch (DataIntegrityViolationException exception) {
            // The SQL unique constraint also protects simultaneous requests.
            throw badRequest("Appointment could not be saved: the slot is booked or a linked record no longer exists");
        }
    }

    private AppUser getCurrentUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user no longer exists"));
    }

    private boolean isAdmin(AppUser user) {
        return "ADMIN".equals(user.getRole().getName());
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
