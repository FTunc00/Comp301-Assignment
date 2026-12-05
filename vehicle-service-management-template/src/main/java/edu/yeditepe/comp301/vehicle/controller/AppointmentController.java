package edu.yeditepe.comp301.vehicle.controller;

import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.math.*;

@RestController
@RequestMapping("/api")
public class AppointmentController {
    private final AppointmentService s;

    public AppointmentController(AppointmentService s) {
        this.s = s;
    } // TODO: POST /appointments and GET /appointments/{id}. @GetMapping("/customers/{id}/appointments") public List<ServiceAppointment> customer(@PathVariable Long id){return s.byCustomer(id);} @GetMapping("/vehicles/{id}/appointments") public List<ServiceAppointment> vehicle(@PathVariable Long id){return s.byVehicle(id);} @GetMapping("/customers/{id}/appointments/total") public BigDecimal total(@PathVariable Long id){return s.totalForCustomer(id);} }

    @PostMapping("/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceAppointment appointment(@Valid @RequestBody AppointmentRequest request){
        return s.createAppointment(request);
    }

    @GetMapping("/appointments/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ServiceAppointment appointments(@PathVariable Long id){
      return s.getAppointment(id);
    }

    @GetMapping("/customers/{id}/appointments")
    @ResponseStatus(HttpStatus.OK)
    public List<ServiceAppointment> customer(@PathVariable Long id) {
        return s.byCustomer(id);
    }

    @GetMapping("/vehicles/{id}/appointments")
    @ResponseStatus(HttpStatus.OK)
    public List<ServiceAppointment> vehicle(@PathVariable Long id) {
        return s.byVehicle(id);
    }

    @GetMapping("/customers/{id}/appointments/total")
    @ResponseStatus(HttpStatus.OK)
    public BigDecimal total(@PathVariable Long id) {
        return s.totalForCustomer(id);
    }



}