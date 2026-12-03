package org.example.hospital.repository.file;

import jakarta.persistence.criteria.CriteriaBuilder;
import org.example.hospital.model.Department;
import org.example.hospital.repository.DepartmentRepository;
import org.example.hospital.repository.InFileRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class FileDepartmentRepository extends InFileRepository<Department> implements DepartmentRepository {
    public FileDepartmentRepository() { super("department.json", Department.class); }
}
