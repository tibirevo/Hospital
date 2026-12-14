package org.example.hospital.service;

import org.example.hospital.model.Doctor;
import org.example.hospital.repository.DepartmentRepository;
import org.example.hospital.repository.DoctorRepository;
import org.example.hospital.repository.NurseRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final NurseRepository nurseRepository;
    private final MedicalStaffAppointmentService medicalStaffAppointmentService;

    public DoctorService(DoctorRepository doctorRepository,
                         DepartmentRepository departmentRepository,
                         NurseRepository nurseRepository,
                         MedicalStaffAppointmentService medicalStaffAppointmentService) {
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
        this.nurseRepository = nurseRepository;
        this.medicalStaffAppointmentService = medicalStaffAppointmentService;
    }

    public List<Doctor> findAll() {
        return doctorRepository.findAll();
    }

    public Doctor findById(String id) {
        if (id == null) return null;
        return doctorRepository.findById(id);
    }

    public List<Doctor> findByDepartmentId(String departmentId) {
        return doctorRepository.findAll().stream()
                .filter(d -> departmentId != null && departmentId.equals(d.getDepartmentId()))
                .toList();
    }

    public List<Doctor> findFilteredAndSorted(String name, String specialization, String departmentId,
                                              Integer minExperience, String sortBy, String sortDir) {
        Comparator<Doctor> comparator = switch (sortBy == null ? "id" : sortBy) {
            case "name" -> Comparator.comparing(Doctor::getName, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
            case "specialization" -> Comparator.comparing(Doctor::getSpecialization, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
            case "departmentId" -> Comparator.comparing(Doctor::getDepartmentId, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
            case "yearsOfExperience" -> Comparator.comparing(Doctor::getYearsOfExperience, Comparator.nullsLast(Comparator.naturalOrder()));
            default -> Comparator.comparing(Doctor::getId, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
        };
        if ("desc".equalsIgnoreCase(sortDir)) {
            comparator = comparator.reversed();
        }

        return doctorRepository.findAll().stream()
                .filter(d -> isBlank(name) || containsIgnoreCase(d.getName(), name))
                .filter(d -> isBlank(specialization) || containsIgnoreCase(d.getSpecialization(), specialization))
                .filter(d -> isBlank(departmentId) || departmentId.equals(d.getDepartmentId()))
                .filter(d -> minExperience == null || d.getYearsOfExperience() >= minExperience)
                .sorted(comparator)
                .toList();
    }

    public Doctor save(Doctor doctor) {
        normalize(doctor);
        if (doctorRepository.findById(doctor.getId()) != null) {
            throw new IllegalArgumentException("Exista deja un doctor cu ID-ul: " + doctor.getId());
        }
        validateBusinessRules(doctor, null);
        doctorRepository.save(doctor);
        return doctor;
    }

    public Doctor update(Doctor doctor) {
        normalize(doctor);
        Doctor existing = doctorRepository.findById(doctor.getId());
        if (existing == null) {
            throw new IllegalArgumentException("Doctorul cu ID-ul " + doctor.getId() + " nu exista.");
        }
        validateBusinessRules(doctor, doctor.getId());
        doctorRepository.update(existing, doctor);
        return doctor;
    }

    public void deleteById(String id) {
        Doctor existing = findById(id);
        if (existing == null) return;

        medicalStaffAppointmentService.deleteByMedicalStaffId(id);
        doctorRepository.delete(existing);
    }

    private void validateBusinessRules(Doctor doctor, String excludeId) {
        if (nurseRepository.findById(doctor.getId()) != null) {
            throw new IllegalArgumentException("ID-ul '" + doctor.getId() + "' este deja folosit de o asistenta (tabela comuna MedicalStaff).");
        }
        if (departmentRepository.findById(doctor.getDepartmentId()) == null) {
            throw new IllegalArgumentException("Departamentul selectat (" + doctor.getDepartmentId() + ") nu exista.");
        }
        if (doctor.getYearsOfExperience() < 0 || doctor.getYearsOfExperience() > 60) {
            throw new IllegalArgumentException("Anii de experienta trebuie sa fie intre 0 si 60.");
        }
        boolean duplicateLicense = doctorRepository.findAll().stream()
                .anyMatch(d -> !d.getId().equals(excludeId)
                        && d.getLicenseNumber() != null
                        && d.getLicenseNumber().equalsIgnoreCase(doctor.getLicenseNumber()));
        if (duplicateLicense) {
            throw new IllegalArgumentException("Numarul de licenta '" + doctor.getLicenseNumber() + "' este deja atribuit altui doctor.");
        }
    }

    private void normalize(Doctor d) {
        if (d.getId() != null) d.setId(d.getId().trim());
        if (d.getName() != null) d.setName(d.getName().trim());
        if (d.getDepartmentId() != null) d.setDepartmentId(d.getDepartmentId().trim());
        if (d.getLicenseNumber() != null) d.setLicenseNumber(d.getLicenseNumber().trim().toUpperCase());
        if (d.getSpecialization() != null) d.setSpecialization(d.getSpecialization().trim());
    }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
    private boolean containsIgnoreCase(String value, String query) {
        return value != null && value.toLowerCase().contains(query.trim().toLowerCase());
    }
}