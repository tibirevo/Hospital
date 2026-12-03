package org.example.hospital.repository.memory;

import org.example.hospital.model.Hospital;
import org.example.hospital.repository.HospitalRepository;
import org.example.hospital.repository.InMemoryRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class InMemoryHospitalRepository extends InMemoryRepository<Hospital> implements HospitalRepository {}
