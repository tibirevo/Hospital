package org.example.hospital.service;
import org.example.hospital.model.MedicalStaffAppointment;
import org.example.hospital.model.Nurse;
import org.example.hospital.repository.DepartmentRepository;
import org.example.hospital.repository.DoctorRepository;
import org.example.hospital.repository.NurseRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class NurseService {

    private final NurseRepository repository;
    private final DepartmentRepository departmentRepository;
    private final MedicalStaffAppointmentService msaService;
    private final DoctorRepository doctorRepository;

    public NurseService(NurseRepository repository,
                        DepartmentRepository departmentRepository,
                        MedicalStaffAppointmentService msaService,
                        DoctorRepository doctorRepository) {
        this.repository = repository;
        this.departmentRepository = departmentRepository;
        this.msaService = msaService;
        this.doctorRepository = doctorRepository;
    }

    public List<Nurse> findAll() {
        return repository.findAll();
    }

    public Nurse findById(String id) {
        return repository.findById(id);
    }

    public List<Nurse> findByDepartmentId(String departmentId) {
        List<Nurse> result = new ArrayList<>();
        for (Nurse n : repository.findAll()) {
            if (departmentId.equals(n.getDepartmentId())) result.add(n);
        }
        return result;
    }

    private void validateBusinessRules(Nurse nurse, boolean isCreate) {
        if (departmentRepository.findById(nurse.getDepartmentId()) == null) {
            throw new IllegalArgumentException("Departamentul cu ID-ul '" + nurse.getDepartmentId() + "' nu exista.");
        }
        if (isCreate && doctorRepository.findById(nurse.getId()) != null) {
            throw new IllegalArgumentException("ID-ul '" + nurse.getId() + "' este deja folosit de un doctor.");
        }
    }

    public void save(Nurse nurse) {
        validateBusinessRules(nurse, true);
        repository.save(nurse);
    }

    public void update(Nurse oldNurse, Nurse newNurse) {
        validateBusinessRules(newNurse, false);
        repository.update(oldNurse, newNurse);
    }

    public void delete(Nurse nurse) {
        if (nurse != null) deleteById(nurse.getId());
    }

    public void deleteById(String id) {
        Nurse nurse = repository.findById(id);
        if (nurse == null) return;
        for (MedicalStaffAppointment msa : msaService.findByMedicalStaffId(id)) {
            msaService.deleteById(msa.getId());
        }
        repository.delete(nurse);
    }
}
}
