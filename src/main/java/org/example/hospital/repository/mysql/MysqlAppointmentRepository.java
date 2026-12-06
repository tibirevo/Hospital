package org.example.hospital.repository.mysql;

import org.example.hospital.model.Appointment;
import org.example.hospital.repository.AppointmentRepository;
import org.example.hospital.repository.MysqlRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("sqlserver")
public class MysqlAppointmentRepository extends MysqlRepository<Appointment> implements AppointmentRepository {
    public MysqlAppointmentRepository(JpaAppointmentRepository jpaRepository) { super(jpaRepository); }
}
