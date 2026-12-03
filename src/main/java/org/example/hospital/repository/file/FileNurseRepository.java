package org.example.hospital.repository.file;

import org.example.hospital.model.Nurse;
import org.example.hospital.repository.InFileRepository;
import org.example.hospital.repository.NurseRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class FileNurseRepository extends InFileRepository<Nurse> implements NurseRepository {
    public FileNurseRepository() { super("nurse.json", Nurse.class); }
}
