package org.example.hospital.service;

import org.example.hospital.model.Department;
import org.example.hospital.model.Hospital;
import org.example.hospital.repository.HospitalRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class HospitalService {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^[+0-9\\s()\\-]{7,20}$");

    private final HospitalRepository hospitalRepository;
    private final DepartmentService departmentService;

    public HospitalService(HospitalRepository hospitalRepository, DepartmentService departmentService) {
        this.hospitalRepository = hospitalRepository;
        this.departmentService = departmentService;
    }

    public List<Hospital> findAll() {
        return hospitalRepository.findAll();
    }

    public Hospital findById(String id) {
        if (id == null) return null;
        return hospitalRepository.findById(id);
    }

    public List<Hospital> findFilteredAndSorted(String name, String city, String sortBy, String sortDir) {
        Comparator<Hospital> comparator = switch (sortBy == null ? "id" : sortBy) {
            case "name" -> Comparator.comparing(Hospital::getName, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
            case "city" -> Comparator.comparing(Hospital::getCity, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
            case "address" -> Comparator.comparing(Hospital::getAddress, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
            default -> Comparator.comparing(Hospital::getId, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
        };
        if ("desc".equalsIgnoreCase(sortDir)) {
            comparator = comparator.reversed();
        }

        return hospitalRepository.findAll().stream()
                .filter(h -> isBlank(name) || containsIgnoreCase(h.getName(), name))
                .filter(h -> isBlank(city) || containsIgnoreCase(h.getCity(), city))
                .sorted(comparator)
                .toList();
    }

    public Hospital save(Hospital hospital) {
        normalize(hospital);
        if (hospitalRepository.findById(hospital.getId()) != null) {
            throw new IllegalArgumentException("Exista deja un spital cu ID-ul: " + hospital.getId());
        }
        validateBusinessRules(hospital, null);
        hospitalRepository.save(hospital);
        return hospital;
    }

    public Hospital update(Hospital hospital) {
        normalize(hospital);
        Hospital existing = hospitalRepository.findById(hospital.getId());
        if (existing == null) {
            throw new IllegalArgumentException("Spitalul cu ID-ul " + hospital.getId() + " nu exista.");
        }
        validateBusinessRules(hospital, hospital.getId());
        hospitalRepository.update(existing, hospital);
        return hospital;
    }

    public void deleteById(String id) {
        Hospital existing = findById(id);
        if (existing == null) return;

        List<Department> departments = departmentService.findByHospitalId(id);
        for (Department dept : departments) {
            departmentService.deleteById(dept.getId());
        }
        hospitalRepository.delete(existing);
    }

    private void validateBusinessRules(Hospital hospital, String excludeId) {
        if (isBlank(hospital.getPhoneNumber()) || !PHONE_PATTERN.matcher(hospital.getPhoneNumber()).matches()) {
            throw new IllegalArgumentException("Numarul de telefon trebuie sa contina minim 7 caractere valide (cifre, +, -, spatii).");
        }
        boolean duplicateNameInCity = hospitalRepository.findAll().stream()
                .anyMatch(h -> !h.getId().equals(excludeId)
                        && h.getName() != null && h.getName().equalsIgnoreCase(hospital.getName())
                        && h.getCity() != null && h.getCity().equalsIgnoreCase(hospital.getCity()));
        if (duplicateNameInCity) {
            throw new IllegalArgumentException("Exista deja un spital cu numele '" + hospital.getName() + "' in orasul '" + hospital.getCity() + "'.");
        }
    }

    private void normalize(Hospital h) {
        if (h.getId() != null) h.setId(h.getId().trim());
        if (h.getName() != null) h.setName(h.getName().trim());
        if (h.getCity() != null) h.setCity(h.getCity().trim());
        if (h.getAddress() != null) h.setAddress(h.getAddress().trim());
        if (h.getPhoneNumber() != null) h.setPhoneNumber(h.getPhoneNumber().trim());
    }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
    private boolean containsIgnoreCase(String value, String query) {
        return value != null && value.toLowerCase().contains(query.trim().toLowerCase());
    }
}