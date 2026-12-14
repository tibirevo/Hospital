package org.example.hospital.service;

import org.example.hospital.model.Appointment;
import org.example.hospital.model.MedicalStaffAppointment;
import org.example.hospital.repository.AppointmentRepository;
import org.example.hospital.repository.DoctorRepository;
import org.example.hospital.repository.MedicalStaffAppointmentRepository;
import org.example.hospital.repository.NurseRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MedicalStaffAppointmentService {

    private static final int MAX_STAFF_PER_APPOINTMENT = 5;

    private final MedicalStaffAppointmentRepository msaRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final NurseRepository nurseRepository;

    public MedicalStaffAppointmentService(MedicalStaffAppointmentRepository msaRepository,
                                          AppointmentRepository appointmentRepository,
                                          DoctorRepository doctorRepository,
                                          NurseRepository nurseRepository) {
        this.msaRepository = msaRepository;
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.nurseRepository = nurseRepository;
    }

    public List<MedicalStaffAppointment> findAll() {
        return msaRepository.findAll();
    }

    public MedicalStaffAppointment findById(String id) {
        if (id == null) return null;
        return msaRepository.findById(id);
    }

    public List<MedicalStaffAppointment> findByAppointmentId(String appointmentId) {
        return msaRepository.findAll().stream()
                .filter(m -> appointmentId != null && appointmentId.equals(m.getAppointmentId()))
                .toList();
    }

    public List<MedicalStaffAppointment> findByMedicalStaffId(String medicalStaffId) {
        return msaRepository.findAll().stream()
                .filter(m -> medicalStaffId != null && medicalStaffId.equals(m.getMedicalStaffId()))
                .toList();
    }

    public List<MedicalStaffAppointment> findFilteredAndSorted(String appointmentId, String medicalStaffId,
                                                               String staffType, String sortBy, String sortDir) {
        Comparator<MedicalStaffAppointment> comparator = switch (sortBy == null ? "id" : sortBy) {
            case "appointmentId" -> Comparator.comparing(MedicalStaffAppointment::getAppointmentId, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
            case "medicalStaffId" -> Comparator.comparing(MedicalStaffAppointment::getMedicalStaffId, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
            default -> Comparator.comparing(MedicalStaffAppointment::getId, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
        };
        if ("desc".equalsIgnoreCase(sortDir)) {
            comparator = comparator.reversed();
        }

        Set<String> doctorIds = doctorRepository.findAll().stream().map(d -> d.getId()).collect(Collectors.toSet());
        Set<String> nurseIds = nurseRepository.findAll().stream().map(n -> n.getId()).collect(Collectors.toSet());

        return msaRepository.findAll().stream()
                .filter(m -> isBlank(appointmentId) || appointmentId.equals(m.getAppointmentId()))
                .filter(m -> isBlank(medicalStaffId) || medicalStaffId.equals(m.getMedicalStaffId()))
                .filter(m -> {
                    if ("DOCTOR".equalsIgnoreCase(staffType)) return doctorIds.contains(m.getMedicalStaffId());
                    if ("NURSE".equalsIgnoreCase(staffType)) return nurseIds.contains(m.getMedicalStaffId());
                    return true;
                })
                .sorted(comparator)
                .toList();
    }

    public MedicalStaffAppointment save(MedicalStaffAppointment msa) {
        normalize(msa);
        if (msaRepository.findById(msa.getId()) != null) {
            throw new IllegalArgumentException("Exista deja o asignare cu ID-ul: " + msa.getId());
        }
        validateBusinessRules(msa, null);
        msaRepository.save(msa);
        return msa;
    }

    public MedicalStaffAppointment update(MedicalStaffAppointment msa) {
        normalize(msa);
        MedicalStaffAppointment existing = msaRepository.findById(msa.getId());
        if (existing == null) {
            throw new IllegalArgumentException("Asignarea cu ID-ul " + msa.getId() + " nu exista.");
        }
        validateBusinessRules(msa, msa.getId());
        msaRepository.update(existing, msa);
        return msa;
    }

    public void deleteById(String id) {
        MedicalStaffAppointment existing = findById(id);
        if (existing == null) return;
        msaRepository.delete(existing);
    }

    public void deleteByAppointmentId(String appointmentId) {
        for (MedicalStaffAppointment m : findByAppointmentId(appointmentId)) {
            msaRepository.delete(m);
        }
    }

    public void deleteByMedicalStaffId(String medicalStaffId) {
        for (MedicalStaffAppointment m : findByMedicalStaffId(medicalStaffId)) {
            msaRepository.delete(m);
        }
    }

    private void validateBusinessRules(MedicalStaffAppointment msa, String excludeId) {
        Appointment targetAppointment = appointmentRepository.findById(msa.getAppointmentId());
        if (targetAppointment == null) {
            throw new IllegalArgumentException("Programarea selectata (" + msa.getAppointmentId() + ") nu exista.");
        }

        boolean isDoctor = doctorRepository.findById(msa.getMedicalStaffId()) != null;
        boolean isNurse = nurseRepository.findById(msa.getMedicalStaffId()) != null;
        if (!isDoctor && !isNurse) {
            throw new IllegalArgumentException("Membrul personalului medical (" + msa.getMedicalStaffId() + ") nu exista.");
        }

        if (targetAppointment.getStatus() == Appointment.AppointmentStatus.CANCELLED) {
            throw new IllegalArgumentException("Nu se poate asigna personal medical la o programare anulata (CANCELLED).");
        }

        boolean duplicateAssignment = msaRepository.findAll().stream()
                .anyMatch(m -> !m.getId().equals(excludeId)
                        && m.getAppointmentId().equals(msa.getAppointmentId())
                        && m.getMedicalStaffId().equals(msa.getMedicalStaffId()));
        if (duplicateAssignment) {
            throw new IllegalArgumentException("Membrul " + msa.getMedicalStaffId()
                    + " este deja asignat la programarea " + msa.getAppointmentId() + ".");
        }

        long staffCountOnAppointment = msaRepository.findAll().stream()
                .filter(m -> !m.getId().equals(excludeId))
                .filter(m -> m.getAppointmentId().equals(msa.getAppointmentId()))
                .count();
        if (staffCountOnAppointment >= MAX_STAFF_PER_APPOINTMENT) {
            throw new IllegalArgumentException("Programarea " + msa.getAppointmentId()
                    + " a atins limita maxima de " + MAX_STAFF_PER_APPOINTMENT + " cadre medicale asignate.");
        }

        if (targetAppointment.getStatus() == Appointment.AppointmentStatus.SCHEDULED
                && targetAppointment.getAdmissionDate() != null) {
            Set<String> staffAppointmentIds = msaRepository.findAll().stream()
                    .filter(m -> !m.getId().equals(excludeId))
                    .filter(m -> m.getMedicalStaffId().equals(msa.getMedicalStaffId()))
                    .map(MedicalStaffAppointment::getAppointmentId)
                    .collect(Collectors.toSet());

            boolean timeConflict = appointmentRepository.findAll().stream()
                    .filter(a -> staffAppointmentIds.contains(a.getId()))
                    .filter(a -> a.getStatus() == Appointment.AppointmentStatus.SCHEDULED)
                    .anyMatch(a -> targetAppointment.getAdmissionDate().equals(a.getAdmissionDate()));
            if (timeConflict) {
                throw new IllegalArgumentException("Conflict de orar: membrul " + msa.getMedicalStaffId()
                        + " este deja asignat la alta programare activa la data " + targetAppointment.getAdmissionDate() + ".");
            }
        }
    }

    private void normalize(MedicalStaffAppointment m) {
        if (m.getId() != null) m.setId(m.getId().trim());
        if (m.getAppointmentId() != null) m.setAppointmentId(m.getAppointmentId().trim());
        if (m.getMedicalStaffId() != null) m.setMedicalStaffId(m.getMedicalStaffId().trim());
    }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}