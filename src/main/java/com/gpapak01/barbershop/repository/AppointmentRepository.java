package com.gpapak01.barbershop.repository;

import java.util.List;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.gpapak01.barbershop.entity.Appointment;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByUserId(Long userId);

    boolean existsByAppointmentDateTime(LocalDateTime appointmentDateTime);

    boolean existsByAppointmentDateTimeAndIdNot(LocalDateTime appointmentDateTime, Long id);
}
