package com.example.DoctorAppointment.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.DoctorAppointment.model.DoctorAppointment;

public interface DoctorRepository extends JpaRepository<DoctorAppointment, Long> {

    List<DoctorAppointment> findByDoctorIdAndAppointmentDate(Long doctorId, String appointmentDate);

    boolean existsByDoctorIdAndAppointmentDateAndAppointmentTime(Long doctorId, String appointmentDate, String appointmentTime);

    boolean existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
            Long doctorId, String appointmentDate, String appointmentTime, String status);

    List<DoctorAppointment> findByMobileNoContaining(String mobileNo);

}