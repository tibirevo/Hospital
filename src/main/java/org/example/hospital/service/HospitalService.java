package org.example.hospital.service;

import org.example.hospital.model.Department;
import org.example.hospital.model.Hospital;
import org.example.hospital.repository.HospitalRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HospitalService {

    private final HospitalRepository hospitalRepository;
    private final DepartmentService departmentService;

    public HospitalService(HospitalRepository hospitalRepository, DepartmentService departmentService) {
        this.departmentService = departmentService;
        this.hospitalRepository = hospitalRepository;
    }

    public List<Hospital> findAll() {
        return hospitalRepository.findAll();
    }

    public Hospital findByID(String id) {
        return hospitalRepository.findById(id);
    }

    public void save(Hospital hospital) {
        hospitalRepository.save(hospital);
    }

    public void update(Hospital oldHospital, Hospital newHospital) {
        hospitalRepository.update(oldHospital, newHospital);
    }

    public void delete(Hospital hospital) {
        if (hospital != null) {
            deleteById(hospital.getId());
        }
    }

    public void deleteById(String id) {
        Hospital hospital = hospitalRepository.findById(id);
        if (hospital != null) {
            return;
        }
        for(Department department : departmentService.findAll()) {
            if (id.equals(department.getHospitalId())) {
                departmentService.deleteById(department.getId());
            }
        }
        hospitalRepository.delete(hospital);
    }
}
