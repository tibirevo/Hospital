package org.example.hospital.service;
import org.example.hospital.model.Doctor;
import org.example.hospital.model.MedicalStaffAppointment;
import org.example.hospital.repository.DepartmentRepository;
import org.example.hospital.repository.DoctorRepository;
import org.example.hospital.repository.NurseRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DoctorService {
    private final DoctorRepository repository;
    private final DepartmentRepository departmentRepository;
    private final MedicalStaffAppointmentService msaService;
    private final NurseRepository nurseRepository;

    public DoctorService(DoctorRepository repository,
                         DepartmentRepository departmentRepository,
                         MedicalStaffAppointmentService msaService,
                         NurseRepository nurseRepository){
        this.repository = repository;
        this.departmentRepository = departmentRepository;
        this.msaService = msaService;
        this.nurseRepository = nurseRepository;
    }

    public List<Doctor> findAll(){
        return repository.findAll();
    }

    public Doctor findById(String id){
       return repository.findById(id);
    }

    public List<Doctor> findByDepartmentId(String departmentId) {
        List<Doctor> result = new ArrayList<>();
        for (Doctor d : repository.findAll()) {
            if (departmentId.equals(d.getDepartmentId())) result.add(d);
        }
        return result;
    }

    private void validateBusinessRules(Doctor doctor, String ignoreId) {
        if (departmentRepository.findById(doctor.getDepartmentId()) == null) {
            throw new IllegalArgumentException("Departamentul cu ID-ul '" + doctor.getDepartmentId() + "' nu exista.");
        }
        if (ignoreId == null && nurseRepository.findById(doctor.getId()) != null) {
            throw new IllegalArgumentException("ID-ul '" + doctor.getId() + "' este deja folosit de o asistenta.");
        }
        for (Doctor existing : repository.findAll()) {
            if (ignoreId != null && ignoreId.equals(existing.getId())) continue;
            if (existing.getLicenseNumber().equalsIgnoreCase(doctor.getLicenseNumber())) {
                throw new IllegalArgumentException("Numarul de licenta '" + doctor.getLicenseNumber() + "' este deja atribuit altui doctor.");
            }
        }
    }

    public void save(Doctor doctor) {
        validateBusinessRules(doctor, null);
        repository.save(doctor);
    }

    public void update(Doctor oldDoctor, Doctor newDoctor) {
        validateBusinessRules(newDoctor, oldDoctor.getId());
        repository.update(oldDoctor, newDoctor);
    }

    public void delete(Doctor doctor) {
        if (doctor != null) deleteById(doctor.getId());
    }

    public void deleteById(String id) {
        Doctor doctor = repository.findById(id);
        if (doctor == null) return;
        for (MedicalStaffAppointment msa : msaService.findByMedicalStaffId(id)) {
            msaService.deleteById(msa.getId());
        }
        repository.delete(doctor);
    }
}
