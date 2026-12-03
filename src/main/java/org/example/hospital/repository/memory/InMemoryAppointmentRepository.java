package org.example.hospital.repository.memory;

import org.example.hospital.model.Appointment;
import org.example.hospital.repository.AppointmentRepository;
import org.example.hospital.repository.InMemoryRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class InMemoryAppointmentRepository extends InMemoryRepository<Appointment> implements AppointmentRepository {}
