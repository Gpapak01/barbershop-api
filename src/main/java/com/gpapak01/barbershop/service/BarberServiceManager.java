package com.gpapak01.barbershop.service;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.gpapak01.barbershop.entity.BarberService;
import com.gpapak01.barbershop.repository.BarberServiceRepository;

@Service
public class BarberServiceManager {

    @Autowired
    private BarberServiceRepository serviceRepository;

    public List<BarberService> getServices(Boolean active) {
        if (active == null) {
            return serviceRepository.findAll();
        }
        return serviceRepository.findByActive(active);
    }

    public BarberService getServiceById(Long id) {
        return serviceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found"));
    }

    public BarberService createService(BarberService request) {
        validate(request, false);
        Boolean active = request.getActive() == null ? Boolean.TRUE : request.getActive();
        BarberService service = new BarberService(request.getName().trim(), request.getDescription(),
                request.getPrice().setScale(2), active);
        return serviceRepository.save(service);
    }

    public BarberService updateService(Long id, BarberService request) {
        BarberService service = getServiceById(id);
        validate(request, true);

        // Copy only modifiable fields after all validation has passed.
        service.setName(request.getName().trim());
        service.setDescription(request.getDescription());
        service.setPrice(request.getPrice().setScale(2));
        service.setActive(request.getActive());
        return serviceRepository.save(service);
    }

    public void deleteService(Long id) {
        BarberService service = getServiceById(id);
        try {
            serviceRepository.delete(service);
        } catch (DataIntegrityViolationException exception) {
            // The database foreign key preserves existing appointments.
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Service has appointments and cannot be deleted");
        }
    }

    private void validate(BarberService request, boolean updating) {
        if (request.getId() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Do not supply an ID in the request body");
        }
        if (request.getName() == null || request.getName().isBlank()
                || request.getName().trim().length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name must contain 1 to 100 characters");
        }
        if (request.getDescription() != null && request.getDescription().length() > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Description must not exceed 500 characters");
        }
        BigDecimal price = request.getPrice();
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0
                || price.compareTo(new BigDecimal("999999.99")) > 0
                || price.stripTrailingZeros().scale() > 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Price must be between 0.01 and 999999.99 euros, with at most two decimal places");
        }
        if (updating && request.getActive() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Active is required when updating a service");
        }
    }
}
