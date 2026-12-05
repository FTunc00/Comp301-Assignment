package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient;
import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.repository.*;
import org.springframework.boot.availability.AvailabilityState;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.*;
import java.time.LocalDate;
import java.util.*;

@Service
public class AppointmentService {
    private final CustomerRepository customers;
    private final VehicleRepository vehicles;
    private final ServiceAppointmentRepository appointments;
    private final PartsInventoryClient inventory;

    public AppointmentService(CustomerRepository c, VehicleRepository v, ServiceAppointmentRepository a, PartsInventoryClient i) {
        customers = c;
        vehicles = v;
        appointments = a;
        inventory = i;
    } // TODO: create/retrieve appointment, validate customer/vehicle ownership, check every part remotely, calculate server-side totals and persist only if all stock checks pass. public List<ServiceAppointment> byCustomer(Long id){return appointments.findByCustomerIdJpql(id);} public List<ServiceAppointment> byVehicle(Long id){return appointments.findByVehicleOrdered(id);} public BigDecimal totalForCustomer(Long id){return appointments.totalByCustomer(id);} }

    public List<ServiceAppointment> byCustomer(Long id) {
        return appointments.findByCustomerIdJpql(id);
    }

    public List<ServiceAppointment> byVehicle(Long id) {
        return appointments.findByVehicleOrdered(id);
    }

    public BigDecimal totalForCustomer(Long id) {
        return appointments.totalByCustomer(id);
    }
    public ServiceAppointment getAppointment(Long id){
        return appointments.findById(id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
    }

    public ServiceAppointment createAppointment(AppointmentRequest request) {
        Customer c = customers.findById(request.customerId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer Not Found"));
        Vehicle v = vehicles.findById(request.vehicleId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle Not Found"));
        if (!c.getId().equals(v.getCustomer().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vehicle does not belong to this customer"
            );
        }
        ServiceAppointment serv = new ServiceAppointment(request.appointmentDate(), "Pending", c, v);
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < request.items().size(); i++) {
            AppointmentRequest.ItemRequest item = request.items().get(i);
            PartsInventoryClient.PartResponse part = inventory.getPart(item.partId());
            PartsInventoryClient.AvailabilityResponse availabilityResponse = inventory.checkAvailability(item.partId(), item.quantity());
            if (!availabilityResponse.available()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Out of stocks");
            }
            BigDecimal subtotal = part.unitPrice().multiply(BigDecimal.valueOf(item.quantity()));
            total = total.add(subtotal);
            AppointmentItem appointmentItem = new AppointmentItem(item.description(), item.partId(), item.quantity(), part.unitPrice());
            serv.addItem(appointmentItem);


        }
        serv.setEstimatedTotal(total);
        return appointments.save(serv);


    }
}