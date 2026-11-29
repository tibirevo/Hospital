package org.example.hospital.service;

import org.example.hospital.model.Appointment;
import org.example.hospital.model.MedicalStaffAppointment;
import org.example.hospital.repository.AppointmentRepository;
import org.example.hospital.repository.DoctorRepository;
import org.example.hospital.repository.MedicalStaffAppointmentRepository;
import org.example.hospital.repository.NurseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MedicalStaffAppointmentService {
    private final MedicalStaffAppointmentRepository medicalStaffAppointmentRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final NurseRepository nurseRepository;

    public MedicalStaffAppointmentService(MedicalStaffAppointmentRepository medicalStaffAppointmentRepository,
                                          AppointmentRepository appointmentRepository,
                                          DoctorRepository doctorRepository,
                                          NurseRepository nurseRepository) {

        this.medicalStaffAppointmentRepository = medicalStaffAppointmentRepository;
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.nurseRepository = nurseRepository;

    }

    public List<MedicalStaffAppointment> findAll() {
        return medicalStaffAppointmentRepository.findAll();
    }

    public MedicalStaffAppointment findById(String id) {
        return medicalStaffAppointmentRepository.findById(id);
    }

    private void validateLinks(MedicalStaffAppointment msa) {
        if(appointmentRepository.findById(msa.getAppointmentId()) == null) {
            throw new IllegalArgumentException("Appointment inexistent: " + msa.getAppointmentId());
        }
        boolean idDoctor = doctorRepository.findById(msa.getMedicalStaffId()) != null;
        boolean isNurse = nurseRepository.findById(msa.getMedicalStaffId()) != null;

        if(!isNurse && !idDoctor) {
            throw new IllegalArgumentException("MedicalStaff (Doctor sau Nurse) inexistent: " + msa.getMedicalStaffId());
        }
    }

    public void save(MedicalStaffAppointment msa) {
        validateLinks(msa);
        medicalStaffAppointmentRepository.save(msa);
    }

    public void update(MedicalStaffAppointment oldMsa, MedicalStaffAppointment newMsa) {
        validateLinks(newMsa);
        medicalStaffAppointmentRepository.update(oldMsa, newMsa);
    }

    public void delete(MedicalStaffAppointment msa) {
        if  (msa != null) {
            deleteById(msa.getId());
        }
    }

    public void deleteById(String id) {
        MedicalStaffAppointment msa = medicalStaffAppointmentRepository.findById(id);
        if (msa != null) {
            medicalStaffAppointmentRepository.delete(msa);
        }
    }
}
