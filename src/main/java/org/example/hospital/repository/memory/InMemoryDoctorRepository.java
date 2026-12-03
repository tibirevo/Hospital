package org.example.hospital.repository.memory;

import org.example.hospital.model.Doctor;
import org.example.hospital.repository.DoctorRepository;
import org.example.hospital.repository.InMemoryRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class InMemoryDoctorRepository extends InMemoryRepository<Doctor> implements DoctorRepository {
}