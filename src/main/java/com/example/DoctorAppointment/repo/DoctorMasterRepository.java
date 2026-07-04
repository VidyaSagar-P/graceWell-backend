package com.example.DoctorAppointment.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.DoctorAppointment.model.Doctor;

public interface DoctorMasterRepository extends JpaRepository<Doctor, Long> {

}