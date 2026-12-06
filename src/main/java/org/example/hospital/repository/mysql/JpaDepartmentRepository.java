package org.example.hospital.repository.mysql;

import org.example.hospital.model.Department;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

@Profile("sqlserver")
public interface JpaDepartmentRepository extends JpaRepository<Department, String> {}
