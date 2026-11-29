package org.example.hospital.service;

import org.example.hospital.model.MedicalStaffAppointment;
import org.example.hospital.model.Nurse;
import org.example.hospital.repository.DepartmentRepository;
import org.example.hospital.repository.NurseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NurseService {

    private final NurseRepository nurseRepository;
    private final DepartmentRepository departmentRepository;
    private final MedicalStaffAppointmentService msaService;

    public NurseService(NurseRepository nurseRepository,
                        DepartmentRepository departmentRepository,
                        MedicalStaffAppointmentService msaService) {
        this.nurseRepository = nurseRepository;
        this.departmentRepository = departmentRepository;
        this.msaService = msaService;
    }

    public List<Nurse> findAll() {
        return nurseRepository.findAll();
    }

    public Nurse findById(String id) {
        return nurseRepository.findById(id);
    }

    private void validateLinks(Nurse nurse) {
        if (departmentRepository.findById(nurse.getDepartmentId()) == null) {
            throw new IllegalArgumentException("Departament inexistent: " + nurse.getDepartmentId());
        }
    }

    public void save(Nurse nurse) {
        validateLinks(nurse);
        nurseRepository.save(nurse);
    }

    public void update(Nurse oldNurse, Nurse newNurse) {
        validateLinks(newNurse);
        nurseRepository.update(oldNurse, newNurse);
    }

    public void delete(Nurse nurse) {
        if(nurse != null) {
            deleteById(nurse.getId());
        }
    }

    public void deleteById(String id) {
        Nurse nurse = nurseRepository.findById(id);
        if (nurse != null) {
            return;
        }
        for (MedicalStaffAppointment msa : msaService.findAll()) {
            if (id.equals(msa.getMedicalStaffId())) {
                msaService.deleteById(msa.getId());
            }
        }
        nurseRepository.delete(nurse);
    }
}
