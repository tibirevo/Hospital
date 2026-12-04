package org.example.hospital.service;

import org.example.hospital.model.MedicalStaffAppointment;
import org.example.hospital.repository.AppointmentRepository;
import org.example.hospital.repository.DoctorRepository;
import org.example.hospital.repository.MedicalStaffAppointmentRepository;
import org.example.hospital.repository.NurseRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.ArrayList;

@Service
public class MedicalStaffAppointmentService {
    private final MedicalStaffAppointmentRepository repository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final NurseRepository nurseRepository;

    public MedicalStaffAppointmentService(MedicalStaffAppointmentRepository repository,
                                          AppointmentRepository appointmentRepository,
                                          DoctorRepository doctorRepository,
                                          NurseRepository nurseRepository) {

        this.repository = repository;
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.nurseRepository = nurseRepository;

    }

    public List<MedicalStaffAppointment> findAll() {
        return repository.findAll();
    }

    public MedicalStaffAppointment findById(String id) {
        return repository.findById(id);
    }

    public List<MedicalStaffAppointment> findByAppointmentId(String appointmentId) {
        List<MedicalStaffAppointment> result = new ArrayList<>();
        for (MedicalStaffAppointment msa : repository.findAll()) {
            if (appointmentId.equals(msa.getAppointmentId())) result.add(msa);
        }
        return result;
    }

    public List<MedicalStaffAppointment> findByMedicalStaffId(String staffId) {
        List<MedicalStaffAppointment> result = new ArrayList<>();
        for (MedicalStaffAppointment msa : repository.findAll()) {
            if (staffId.equals(msa.getMedicalStaffId())) result.add(msa);
        }
        return result;
    }

    private void validateBusinessRules(MedicalStaffAppointment msa, String ignoreId) {
        if (appointmentRepository.findById(msa.getAppointmentId()) == null) {
            throw new IllegalArgumentException("Programarea cu ID-ul '" + msa.getAppointmentId() + "' nu exista.");
        }
        boolean isDoctor = doctorRepository.findById(msa.getMedicalStaffId()) != null;
        boolean isNurse = nurseRepository.findById(msa.getMedicalStaffId()) != null;
        if (!isDoctor && !isNurse) {
            throw new IllegalArgumentException("Nu exista niciun Doctor sau Nurse cu ID-ul '" + msa.getMedicalStaffId() + "'.");
        }
        for (MedicalStaffAppointment existing : repository.findAll()) {
            if (ignoreId != null && ignoreId.equals(existing.getId())) continue;
            if (existing.getAppointmentId().equals(msa.getAppointmentId())
                    && existing.getMedicalStaffId().equals(msa.getMedicalStaffId())) {
                throw new IllegalArgumentException("Acest membru al personalului medical este deja asignat la programarea " + msa.getAppointmentId() + ".");
            }
        }
    }

    public void save(MedicalStaffAppointment msa) {
        validateBusinessRules(msa, null);
        repository.save(msa);
    }

    public void update(MedicalStaffAppointment oldMsa, MedicalStaffAppointment newMsa) {
        validateBusinessRules(newMsa, oldMsa.getId());
        repository.update(oldMsa, newMsa);
    }

    public void delete(MedicalStaffAppointment msa) {
        if (msa != null) deleteById(msa.getId());
    }

    public void deleteById(String id) {
        MedicalStaffAppointment msa = repository.findById(id);
        if (msa != null) repository.delete(msa);
    }
}
