package org.example.hospital.repository.file;

import org.example.hospital.model.MedicalStaffAppointment;
import org.example.hospital.repository.InFileRepository;
import org.example.hospital.repository.MedicalStaffAppointmentRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class FileMedicalStaffAppointment extends InFileRepository<MedicalStaffAppointment> implements MedicalStaffAppointmentRepository {
    public FileMedicalStaffAppointment() { super("medicalstaffappointment.json", MedicalStaffAppointment.class); }
}
