package org.example.hospital.repository.file;

import org.example.hospital.model.Appointment;
import org.example.hospital.repository.AppointmentRepository;
import org.example.hospital.repository.InFileRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class FileAppointmentRepository extends InFileRepository<Appointment> implements AppointmentRepository {
    public FileAppointmentRepository() { super("appointment.json", Appointment.class); }
}
