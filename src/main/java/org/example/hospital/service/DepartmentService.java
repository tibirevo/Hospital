package org.example.hospital.service;
import org.example.hospital.model.*;
import org.example.hospital.repository.DepartmentRepository;
import org.example.hospital.repository.HospitalRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DepartmentService {
    private final DepartmentRepository repository;
    private final HospitalRepository hospitalRepository;
    private final RoomService roomService;
    private final DoctorService doctorService;
    private final NurseService nurseService;
    private final AppointmentService appointmentService;

    public DepartmentService(DepartmentRepository repository,
                             HospitalRepository hospitalRepository,
                             RoomService roomService,
                             DoctorService doctorService,
                             NurseService nurseService,
                             AppointmentService appointmentService){
        this.repository = repository;
        this.hospitalRepository = hospitalRepository;
        this.roomService = roomService;
        this.doctorService = doctorService;
        this.nurseService = nurseService;
        this.appointmentService = appointmentService;
    }

    public List<Department> findAll(){
        return repository.findAll();
    }

    public Department findById(String id){
        return repository.findById(id);
    }

    public List<Department> findByHospitalId(String hospitalId) {
        List<Department> result = new ArrayList<>();
        for (Department d : repository.findAll()) {
            if (hospitalId.equals(d.getHospitalId())) result.add(d);
        }
        return result;
    }

    private void validateBusinessRules(Department department) {
        if (hospitalRepository.findById(department.getHospitalId()) == null) {
            throw new IllegalArgumentException("Spitalul cu ID-ul '" + department.getHospitalId() + "' nu exista.");
        }
    }

    public void save(Department department) {
        validateBusinessRules(department);
        repository.save(department);
    }

    public void update(Department oldDepartment, Department newDepartment) {
        validateBusinessRules(newDepartment);
        repository.update(oldDepartment, newDepartment);
    }

    public void delete(Department department) {
        if (department != null) deleteById(department.getId());
    }

    public void deleteById(String id) {
        Department department = repository.findById(id);
        if (department == null) return;
        for (Appointment a : appointmentService.findByDepartmentId(id)) {
            appointmentService.deleteById(a.getId());
        }
        for (Room r : roomService.findByDepartmentId(id)) {
            roomService.deleteById(r.getId());
        }
        for (Doctor d : doctorService.findByDepartmentId(id)) {
            doctorService.deleteById(d.getId());
        }
        for (Nurse n : nurseService.findByDepartmentId(id)) {
            nurseService.deleteById(n.getId());
        }
        repository.delete(department);
    }
}
