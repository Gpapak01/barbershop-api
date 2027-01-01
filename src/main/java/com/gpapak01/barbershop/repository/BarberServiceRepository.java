package com.gpapak01.barbershop.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.gpapak01.barbershop.entity.BarberService;

@Repository
public interface BarberServiceRepository extends JpaRepository<BarberService, Long> {

    List<BarberService> findByActive(Boolean active);
}
