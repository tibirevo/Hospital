package org.example.hospital.repository.mysql;

import org.example.hospital.model.Nurse;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaNurseRepository extends JpaRepository<Nurse, String> {}
