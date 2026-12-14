package org.example.hospital.service;

import org.example.hospital.model.*;
import org.example.hospital.repository.DepartmentRepository;
import org.example.hospital.repository.HospitalRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final HospitalRepository hospitalRepository;
    private final RoomService roomService;
    private final DoctorService doctorService;
    private final NurseService nurseService;
    private final AppointmentService appointmentService;

    public DepartmentService(DepartmentRepository departmentRepository,
                             HospitalRepository hospitalRepository,
                             RoomService roomService,
                             DoctorService doctorService,
                             NurseService nurseService,
                             AppointmentService appointmentService) {
        this.departmentRepository = departmentRepository;
        this.hospitalRepository = hospitalRepository;
        this.roomService = roomService;
        this.doctorService = doctorService;
        this.nurseService = nurseService;
        this.appointmentService = appointmentService;
    }

    public List<Department> findAll() {
        return departmentRepository.findAll();
    }

    public Department findById(String id) {
        if (id == null) return null;
        return departmentRepository.findById(id);
    }

    public List<Department> findByHospitalId(String hospitalId) {
        return departmentRepository.findAll().stream()
                .filter(d -> hospitalId != null && hospitalId.equals(d.getHospitalId()))
                .toList();
    }

    public List<Department> findFilteredAndSorted(String name, String hospitalId, String sortBy, String sortDir) {
        Comparator<Department> comparator = switch (sortBy == null ? "id" : sortBy) {
            case "name" -> Comparator.comparing(Department::getName, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
            case "hospitalId" -> Comparator.comparing(Department::getHospitalId, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
            default -> Comparator.comparing(Department::getId, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
        };
        if ("desc".equalsIgnoreCase(sortDir)) {
            comparator = comparator.reversed();
        }

        return departmentRepository.findAll().stream()
                .filter(d -> isBlank(name) || containsIgnoreCase(d.getName(), name))
                .filter(d -> isBlank(hospitalId) || hospitalId.equals(d.getHospitalId()))
                .sorted(comparator)
                .toList();
    }

    public Department save(Department department) {
        normalize(department);
        if (departmentRepository.findById(department.getId()) != null) {
            throw new IllegalArgumentException("Exista deja un departament cu ID-ul: " + department.getId());
        }
        validateBusinessRules(department, null);
        departmentRepository.save(department);
        return department;
    }

    public Department update(Department department) {
        normalize(department);
        Department existing = departmentRepository.findById(department.getId());
        if (existing == null) {
            throw new IllegalArgumentException("Departamentul cu ID-ul " + department.getId() + " nu exista.");
        }
        validateBusinessRules(department, department.getId());
        departmentRepository.update(existing, department);
        return department;
    }

    public void deleteById(String id) {
        Department existing = findById(id);
        if (existing == null) return;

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
        departmentRepository.delete(existing);
    }

    private void validateBusinessRules(Department department, String excludeId) {
        if (hospitalRepository.findById(department.getHospitalId()) == null) {
            throw new IllegalArgumentException("Spitalul selectat (" + department.getHospitalId() + ") nu exista.");
        }
        boolean duplicateNameInHospital = departmentRepository.findAll().stream()
                .anyMatch(d -> !d.getId().equals(excludeId)
                        && d.getHospitalId().equals(department.getHospitalId())
                        && d.getName() != null && d.getName().equalsIgnoreCase(department.getName()));
        if (duplicateNameInHospital) {
            throw new IllegalArgumentException("Departamentul '" + department.getName() + "' exista deja in spitalul " + department.getHospitalId() + ".");
        }
    }

    private void normalize(Department d) {
        if (d.getId() != null) d.setId(d.getId().trim());
        if (d.getName() != null) d.setName(d.getName().trim());
        if (d.getHospitalId() != null) d.setHospitalId(d.getHospitalId().trim());
    }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
    private boolean containsIgnoreCase(String value, String query) {
        return value != null && value.toLowerCase().contains(query.trim().toLowerCase());
    }
}