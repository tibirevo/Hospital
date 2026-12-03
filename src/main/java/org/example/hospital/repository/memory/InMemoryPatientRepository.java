package org.example.hospital.repository.memory;

import org.example.hospital.model.Patient;
import org.example.hospital.repository.InMemoryRepository;
import org.example.hospital.repository.PatientRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class InMemoryPatientRepository extends InMemoryRepository<Patient> implements PatientRepository {}
