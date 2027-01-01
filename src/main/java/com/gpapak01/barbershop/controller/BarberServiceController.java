package com.gpapak01.barbershop.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.gpapak01.barbershop.entity.BarberService;
import com.gpapak01.barbershop.service.BarberServiceManager;

@RestController
@RequestMapping("/api/services")
public class BarberServiceController {

    @Autowired
    private BarberServiceManager serviceManager;

    @GetMapping
    public ResponseEntity<List<BarberService>> getServices(@RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(serviceManager.getServices(active));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BarberService> getService(@PathVariable Long id) {
        return ResponseEntity.ok(serviceManager.getServiceById(id));
    }

    @PostMapping
    public ResponseEntity<BarberService> createService(@RequestBody BarberService request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(serviceManager.createService(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BarberService> updateService(@PathVariable Long id, @RequestBody BarberService request) {
        return ResponseEntity.ok(serviceManager.updateService(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteService(@PathVariable Long id) {
        serviceManager.deleteService(id);
        return ResponseEntity.noContent().build();
    }
}
