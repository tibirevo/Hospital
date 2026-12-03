package org.example.hospital.repository.file;

import org.example.hospital.model.Patient;
import org.example.hospital.repository.InFileRepository;
import org.example.hospital.repository.PatientRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class FilePatientRepository extends InFileRepository<Patient> implements PatientRepository {
    public FilePatientRepository() { super("patient.json", Patient.class); }
}
