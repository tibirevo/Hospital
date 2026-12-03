package org.example.hospital.repository.file;

import org.example.hospital.model.Doctor;
import org.example.hospital.repository.DoctorRepository;
import org.example.hospital.repository.InFileRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class FileDoctorRepository extends InFileRepository<Doctor> implements DoctorRepository {
    public FileDoctorRepository() {
        super("doctor.json", Doctor.class);
    }
}