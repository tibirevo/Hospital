package org.example.hospital.repository.memory;

import org.example.hospital.model.Department;
import org.example.hospital.repository.DepartmentRepository;
import org.example.hospital.repository.InMemoryRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class InMemoryDepartmentRepository extends InMemoryRepository<Department> implements DepartmentRepository {}
