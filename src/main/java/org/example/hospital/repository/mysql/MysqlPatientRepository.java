package org.example.hospital.repository.mysql;

import org.example.hospital.model.Patient;
import org.example.hospital.repository.MysqlRepository;
import org.example.hospital.repository.PatientRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("mysql")
public class MysqlPatientRepository extends MysqlRepository<Patient> implements PatientRepository {
    public MysqlPatientRepository(JpaPatientRepository jpaRepository) { super(jpaRepository); }
}
