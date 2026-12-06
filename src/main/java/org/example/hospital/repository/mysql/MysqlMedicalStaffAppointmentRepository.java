package org.example.hospital.repository.mysql;

import org.example.hospital.model.MedicalStaffAppointment;
import org.example.hospital.repository.MedicalStaffAppointmentRepository;
import org.example.hospital.repository.MysqlRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("sqlserver")
public class MysqlMedicalStaffAppointmentRepository extends MysqlRepository<MedicalStaffAppointment> implements MedicalStaffAppointmentRepository {
    public MysqlMedicalStaffAppointmentRepository(JpaMedicalStaffAppointmentRepository jpaRepository) { super(jpaRepository); }
}
