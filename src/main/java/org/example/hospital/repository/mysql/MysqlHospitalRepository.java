package org.example.hospital.repository.mysql;

import org.example.hospital.model.Hospital;
import org.example.hospital.repository.HospitalRepository;
import org.example.hospital.repository.MysqlRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("sqlserver")
public class MysqlHospitalRepository extends MysqlRepository<Hospital> implements HospitalRepository {
    public MysqlHospitalRepository(JpaHospitalRepository jpaRepository) { super(jpaRepository); }
}