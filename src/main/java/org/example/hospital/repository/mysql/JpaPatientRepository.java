package org.example.hospital.repository.mysql;

import org.example.hospital.model.Patient;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

@Profile("sqlserver")
public interface JpaPatientRepository extends JpaRepository<Patient, String> {}
