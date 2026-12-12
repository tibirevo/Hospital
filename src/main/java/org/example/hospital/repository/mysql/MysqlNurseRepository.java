package org.example.hospital.repository.mysql;

import org.example.hospital.model.Nurse;
import org.example.hospital.repository.MysqlRepository;
import org.example.hospital.repository.NurseRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("mysql")
public class MysqlNurseRepository extends MysqlRepository<Nurse> implements NurseRepository {
    public MysqlNurseRepository(JpaNurseRepository jpaRepository) { super(jpaRepository); }
}
