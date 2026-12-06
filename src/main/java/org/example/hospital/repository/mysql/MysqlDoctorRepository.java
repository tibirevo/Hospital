package org.example.hospital.repository.mysql;

import org.example.hospital.model.Doctor;
import org.example.hospital.repository.DoctorRepository;
import org.example.hospital.repository.MysqlRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("sqlserver")
public class MysqlDoctorRepository extends MysqlRepository<Doctor> implements DoctorRepository {
    public MysqlDoctorRepository(JpaDoctorRepository jpaRepository) { super(jpaRepository); }
}
