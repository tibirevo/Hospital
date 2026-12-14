package org.example.hospital.service;

import org.example.hospital.model.Nurse;
import org.example.hospital.repository.DepartmentRepository;
import org.example.hospital.repository.DoctorRepository;
import org.example.hospital.repository.NurseRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class NurseService {

    private final NurseRepository nurseRepository;
    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;
    private final MedicalStaffAppointmentService medicalStaffAppointmentService;

    public NurseService(NurseRepository nurseRepository,
                        DepartmentRepository departmentRepository,
                        DoctorRepository doctorRepository,
                        MedicalStaffAppointmentService medicalStaffAppointmentService) {
        this.nurseRepository = nurseRepository;
        this.departmentRepository = departmentRepository;
        this.doctorRepository = doctorRepository;
        this.medicalStaffAppointmentService = medicalStaffAppointmentService;
    }

    public List<Nurse> findAll() {
        return nurseRepository.findAll();
    }

    public Nurse findById(String id) {
        if (id == null) return null;
        return nurseRepository.findById(id);
    }

    public List<Nurse> findByDepartmentId(String departmentId) {
        return nurseRepository.findAll().stream()
                .filter(n -> departmentId != null && departmentId.equals(n.getDepartmentId()))
                .toList();
    }

    public List<Nurse> findFilteredAndSorted(String name, String departmentId, Nurse.QualificationLevel qualificationLevel,
                                             String sortBy, String sortDir) {
        Comparator<Nurse> comparator = switch (sortBy == null ? "id" : sortBy) {
            case "name" -> Comparator.comparing(Nurse::getName, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
            case "departmentId" -> Comparator.comparing(Nurse::getDepartmentId, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
            case "qualificationLevel" -> Comparator.comparing(n -> n.getQualificationLevel() == null ? "" : n.getQualificationLevel().name());
            default -> Comparator.comparing(Nurse::getId, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
        };
        if ("desc".equalsIgnoreCase(sortDir)) {
            comparator = comparator.reversed();
        }

        return nurseRepository.findAll().stream()
                .filter(n -> isBlank(name) || containsIgnoreCase(n.getName(), name))
                .filter(n -> isBlank(departmentId) || departmentId.equals(n.getDepartmentId()))
                .filter(n -> qualificationLevel == null || qualificationLevel == n.getQualificationLevel())
                .sorted(comparator)
                .toList();
    }

    public Nurse save(Nurse nurse) {
        normalize(nurse);
        if (nurseRepository.findById(nurse.getId()) != null) {
            throw new IllegalArgumentException("Exista deja o asistenta cu ID-ul: " + nurse.getId());
        }
        validateBusinessRules(nurse);
        nurseRepository.save(nurse);
        return nurse;
    }

    public Nurse update(Nurse nurse) {
        normalize(nurse);
        Nurse existing = nurseRepository.findById(nurse.getId());
        if (existing == null) {
            throw new IllegalArgumentException("Asistenta cu ID-ul " + nurse.getId() + " nu exista.");
        }
        validateBusinessRules(nurse);
        nurseRepository.update(existing, nurse);
        return nurse;
    }

    public void deleteById(String id) {
        Nurse existing = findById(id);
        if (existing == null) return;

        medicalStaffAppointmentService.deleteByMedicalStaffId(id);
        nurseRepository.delete(existing);
    }

    private void validateBusinessRules(Nurse nurse) {
        if (doctorRepository.findById(nurse.getId()) != null) {
            throw new IllegalArgumentException("ID-ul '" + nurse.getId() + "' este deja folosit de un doctor (tabela comuna MedicalStaff).");
        }
        if (departmentRepository.findById(nurse.getDepartmentId()) == null) {
            throw new IllegalArgumentException("Departamentul selectat (" + nurse.getDepartmentId() + ") nu exista.");
        }
    }

    private void normalize(Nurse n) {
        if (n.getId() != null) n.setId(n.getId().trim());
        if (n.getName() != null) n.setName(n.getName().trim());
        if (n.getDepartmentId() != null) n.setDepartmentId(n.getDepartmentId().trim());
    }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
    private boolean containsIgnoreCase(String value, String query) {
        return value != null && value.toLowerCase().contains(query.trim().toLowerCase());
    }
}