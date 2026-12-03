package org.example.hospital.repository.memory;

import org.example.hospital.model.Nurse;
import org.example.hospital.repository.InMemoryRepository;
import org.example.hospital.repository.NurseRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class InMemoryNurseRepository extends InMemoryRepository<Nurse> implements NurseRepository {}
