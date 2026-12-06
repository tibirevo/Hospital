package org.example.hospital.repository.mysql;

import org.example.hospital.model.Department;
import org.example.hospital.repository.DepartmentRepository;
import org.example.hospital.repository.MysqlRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("sqlserver")
public class MysqlDepartmentRepository extends MysqlRepository<Department> implements DepartmentRepository {
    public MysqlDepartmentRepository(JpaDepartmentRepository jpaRepository) { super(jpaRepository); }
}
