package com.example.DoctorAppointment.controller;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.DoctorAppointment.model.Doctor;
import com.example.DoctorAppointment.model.DoctorAppointment;
import com.example.DoctorAppointment.repo.DoctorMasterRepository;
import com.example.DoctorAppointment.repo.DoctorRepository;
import com.example.DoctorAppointment.service.SlotGroup;

@RestController
@RequestMapping("/api/HospitalAppointment/")
public class AppointmentController {

    @Autowired
    DoctorRepository doctorRepository;

    @Autowired
    DoctorMasterRepository doctorMasterRepository;

    @PostMapping("/AddNewAppointment")
    public ResponseEntity<?> bookAppointment(@RequestBody DoctorAppointment doctorAppointment) {

        if (doctorAppointment.getDoctorId() != null
                && doctorRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
                doctorAppointment.getDoctorId(),
                doctorAppointment.getAppointmentDate(),
                doctorAppointment.getAppointmentTime(),
                "CANCELLED")) {
            return new ResponseEntity<>(
                    "This slot has just been booked by someone else. Please choose another slot.",
                    HttpStatus.CONFLICT);
        }

        return new ResponseEntity<>(doctorRepository.save(doctorAppointment), HttpStatus.CREATED);
    }

    @GetMapping("/getAppointments")
    public ResponseEntity<List<DoctorAppointment>> getAppointments() {
        return new ResponseEntity<>(doctorRepository.findAll(), HttpStatus.OK);
    }

    @GetMapping("/getAppointmentsByMobile")
    public ResponseEntity<List<DoctorAppointment>> getAppointmentsByMobile(
            @RequestParam("mobile") String mobile) {
        List<DoctorAppointment> results = doctorRepository.findByMobileNoContaining(mobile);
        return new ResponseEntity<>(results, HttpStatus.OK);
    }

    @GetMapping("/getDoctors")
    public ResponseEntity<List<Doctor>> getDoctors() {
        return new ResponseEntity<>(doctorMasterRepository.findAll(), HttpStatus.OK);
    }

    @GetMapping("/getAvailableSlots")
    public ResponseEntity<List<SlotGroup>> getAvailableSlots(
            @RequestParam("doctorId") long doctorId,
            @RequestParam("date") String date) {

        List<DoctorAppointment> existing = doctorRepository.findByDoctorIdAndAppointmentDate(doctorId, date);
        Set<String> bookedTimes = existing.stream()
                .filter(a -> !"CANCELLED".equals(a.getStatus()))
                .map(DoctorAppointment::getAppointmentTime)
                .collect(Collectors.toSet());

        return new ResponseEntity<>(SlotGroup.availableSlotsFor(bookedTimes), HttpStatus.OK);
    }

    // Soft cancel — sets status to CANCELLED instead of deleting the row.
    // This preserves history and lets the list page show "Cancelled" badge.
    @PatchMapping("/cancelAppointment/{id}")
    public ResponseEntity<?> cancelAppointment(@PathVariable Long id) {

        Optional<DoctorAppointment> optional = doctorRepository.findById(id);
        if (optional.isEmpty()) {
            return new ResponseEntity<>(
                    "No appointment found with id " + id + ".",
                    HttpStatus.NOT_FOUND);
        }

        DoctorAppointment appt = optional.get();
        appt.setStatus("CANCELLED");
        doctorRepository.save(appt);
        return new ResponseEntity<>(appt, HttpStatus.OK);
    }
}