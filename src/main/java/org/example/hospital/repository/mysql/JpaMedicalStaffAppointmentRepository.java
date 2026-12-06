package org.example.hospital.repository.mysql;

import org.example.hospital.model.MedicalStaffAppointment;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

@Profile("sqlserver")
public interface JpaMedicalStaffAppointmentRepository extends JpaRepository<MedicalStaffAppointment, String> {}
