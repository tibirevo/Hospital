package org.example.hospital.service;
import org.example.hospital.model.Department;
import org.example.hospital.model.Hospital;
import org.example.hospital.repository.HospitalRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HospitalService {

    private final HospitalRepository repository;
    private final DepartmentService departmentService;

    public HospitalService(HospitalRepository repository, DepartmentService departmentService) {
        this.departmentService = departmentService;
        this.repository = repository;
    }

    public List<Hospital> findAll() {
        return repository.findAll();
    }

    public Hospital findByID(String id) {
        return repository.findById(id);
    }

    public void save(Hospital hospital) {
        repository.save(hospital);
    }

    public void update(Hospital oldHospital, Hospital newHospital) {
        repository.update(oldHospital, newHospital);
    }

    public void delete(Hospital hospital) {
        if (hospital != null) {
            deleteById(hospital.getId());
        }
    }

    public void deleteById(String id) {
        Hospital hospital = repository.findById(id);
        if (hospital == null) return;
        for (Department d : departmentService.findByHospitalId(id)) {
            departmentService.deleteById(d.getId());
        }
        repository.delete(hospital);
    }
}
