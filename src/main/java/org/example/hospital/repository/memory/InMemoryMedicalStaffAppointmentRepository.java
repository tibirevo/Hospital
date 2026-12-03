package org.example.hospital.repository.memory;

import org.example.hospital.model.MedicalStaffAppointment;
import org.example.hospital.repository.InMemoryRepository;
import org.example.hospital.repository.MedicalStaffAppointmentRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class InMemoryMedicalStaffAppointmentRepository extends InMemoryRepository<MedicalStaffAppointment> implements MedicalStaffAppointmentRepository {}
