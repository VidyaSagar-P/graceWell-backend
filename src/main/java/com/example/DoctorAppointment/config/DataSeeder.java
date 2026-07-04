package com.example.DoctorAppointment.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.DoctorAppointment.model.Doctor;
import com.example.DoctorAppointment.repo.DoctorMasterRepository;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private DoctorMasterRepository doctorMasterRepository;

    @Override
    public void run(String... args) {
        if (doctorMasterRepository.count() == 0) {
            doctorMasterRepository.save(new Doctor("Dr. Gouthami Bijje", "Psychiatrist and Sexologist"));
            doctorMasterRepository.save(new Doctor("Dr. Ramesh Kumar", "General Physician"));
            doctorMasterRepository.save(new Doctor("Dr. Anjali Sharma", "Dermatologist"));
            doctorMasterRepository.save(new Doctor("Dr. Suresh Reddy", "Orthopedic"));
        }
    }
}