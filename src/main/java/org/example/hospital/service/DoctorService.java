package org.example.hospital.service;

import org.example.hospital.model.Doctor;
import org.example.hospital.model.MedicalStaffAppointment;
import org.example.hospital.repository.DepartmentRepository;
import org.example.hospital.repository.DoctorRepository;
import org.springframework.stereotype.Service;

import javax.print.Doc;
import java.util.List;

@Service
public class DoctorService {
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final MedicalStaffAppointmentService msaService;

    public DoctorService(DoctorRepository doctorRepository,
                         DepartmentRepository departmentRepository,
                         MedicalStaffAppointmentService msaService){
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
        this.msaService = msaService;
    }

    public List<Doctor> findAll(){
        return doctorRepository.findAll();
    }

    public Doctor findById(String id){
       return doctorRepository.findById(id);
    }

    private void validateLinks(Doctor doctor) {
        if (departmentRepository.findById(doctor.getDepartmentId()) == null) {
            throw new IllegalArgumentException("Departament inexistent: " + doctor.getDepartmentId());
        }
    }

    public void save(Doctor doctor) {
        validateLinks(doctor);
        doctorRepository.save(doctor);
    }

    public void update(Doctor oldDoctor, Doctor newDoctor){
        validateLinks(newDoctor);
        doctorRepository.update(oldDoctor, newDoctor);
    }

    public void delete(Doctor doctor) {
        if (doctor != null) {
            deleteById(doctor.getId());
        }
    }

    public void deleteById(String id){
        Doctor doctor = doctorRepository.findById(id);
        if(doctor != null){
            return;
        }
        for (MedicalStaffAppointment msa : msaService.findAll()) {
            if (id.equals(msa.getMedicalStaffId())) {
                msaService.deleteById(msa.getId());
            }
        }
        doctorRepository.delete(doctor);
    }
}
