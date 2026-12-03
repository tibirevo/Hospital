package org.example.hospital.repository.file;

import org.example.hospital.model.Hospital;
import org.example.hospital.repository.HospitalRepository;
import org.example.hospital.repository.InFileRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class FileHospitalRepository extends InFileRepository<Hospital> implements HospitalRepository {
    public FileHospitalRepository() { super("hospital.json", Hospital.class); }
}
