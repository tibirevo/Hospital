package org.example.hospital.service;

import org.example.hospital.model.Appointment;
import org.example.hospital.model.Patient;
import org.example.hospital.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final AppointmentService appointmentService;

    public PatientService(PatientRepository patientRepository, AppointmentService appointmentService) {
        this.patientRepository = patientRepository;
        this.appointmentService = appointmentService;
    }

    public List<Patient> findAll() {
        return patientRepository.findAll();
    }

    public Patient findById(String id) {
        if (id == null) return null;
        return patientRepository.findById(id);
    }

    public List<Patient> findFilteredAndSorted(String name, String diagnosis, LocalDate birthDateFrom,
                                               LocalDate birthDateTo, String sortBy, String sortDir) {
        Comparator<Patient> comparator = switch (sortBy == null ? "id" : sortBy) {
            case "name" -> Comparator.comparing(Patient::getName, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
            case "birthDate" -> Comparator.comparing(Patient::getBirthDate, Comparator.nullsLast(Comparator.naturalOrder()));
            case "diagnosis" -> Comparator.comparing(Patient::getDiagnosis, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
            default -> Comparator.comparing(Patient::getId, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
        };
        if ("desc".equalsIgnoreCase(sortDir)) {
            comparator = comparator.reversed();
        }

        return patientRepository.findAll().stream()
                .filter(p -> isBlank(name) || containsIgnoreCase(p.getName(), name))
                .filter(p -> isBlank(diagnosis) || containsIgnoreCase(p.getDiagnosis(), diagnosis))
                .filter(p -> birthDateFrom == null || (p.getBirthDate() != null && !p.getBirthDate().isBefore(birthDateFrom)))
                .filter(p -> birthDateTo == null || (p.getBirthDate() != null && !p.getBirthDate().isAfter(birthDateTo)))
                .sorted(comparator)
                .toList();
    }

    public Patient save(Patient patient) {
        normalize(patient);
        if (patientRepository.findById(patient.getId()) != null) {
            throw new IllegalArgumentException("Exista deja un pacient cu ID-ul: " + patient.getId());
        }
        validateBusinessRules(patient, null);
        patientRepository.save(patient);
        return patient;
    }

    public Patient update(Patient patient) {
        normalize(patient);
        Patient existing = patientRepository.findById(patient.getId());
        if (existing == null) {
            throw new IllegalArgumentException("Pacientul cu ID-ul " + patient.getId() + " nu exista.");
        }
        validateBusinessRules(patient, patient.getId());
        patientRepository.update(existing, patient);
        return patient;
    }

    public void deleteById(String id) {
        Patient existing = findById(id);
        if (existing == null) return;

        for (Appointment a : appointmentService.findByPatientId(id)) {
            appointmentService.deleteById(a.getId());
        }
        patientRepository.delete(existing);
    }

    private void validateBusinessRules(Patient patient, String excludeId) {
        if (patient.getBirthDate() == null) {
            throw new IllegalArgumentException("Data nasterii este obligatorie.");
        }
        if (!patient.getBirthDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Data nasterii trebuie sa fie in trecut.");
        }
        if (patient.getBirthDate().isBefore(LocalDate.of(1900, 1, 1))) {
            throw new IllegalArgumentException("Data nasterii nu poate fi anterioara anului 1900.");
        }
        boolean duplicatePatient = patientRepository.findAll().stream()
                .anyMatch(p -> !p.getId().equals(excludeId)
                        && p.getName() != null && p.getName().equalsIgnoreCase(patient.getName())
                        && patient.getBirthDate().equals(p.getBirthDate()));
        if (duplicatePatient) {
            throw new IllegalArgumentException("Pacientul '" + patient.getName()
                    + "' nascut la " + patient.getBirthDate() + " este deja inregistrat.");
        }
    }

    private void normalize(Patient p) {
        if (p.getId() != null) p.setId(p.getId().trim());
        if (p.getName() != null) p.setName(p.getName().trim());
        if (p.getDiagnosis() != null) p.setDiagnosis(p.getDiagnosis().trim());
    }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
    private boolean containsIgnoreCase(String value, String query) {
        return value != null && value.toLowerCase().contains(query.trim().toLowerCase());
    }
}