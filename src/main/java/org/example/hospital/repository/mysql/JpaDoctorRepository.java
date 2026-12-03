package org.example.hospital.repository.mysql;

import org.example.hospital.model.Doctor;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

@Profile("mysql")
public interface JpaDoctorRepository extends JpaRepository<Doctor, String> {
}