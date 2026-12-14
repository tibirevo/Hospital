package org.example.hospital.service;

import org.example.hospital.model.Appointment;
import org.example.hospital.model.Room;
import org.example.hospital.repository.AppointmentRepository;
import org.example.hospital.repository.DepartmentRepository;
import org.example.hospital.repository.PatientRepository;
import org.example.hospital.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DepartmentRepository departmentRepository;
    private final RoomRepository roomRepository;
    private final MedicalStaffAppointmentService medicalStaffAppointmentService;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              PatientRepository patientRepository,
                              DepartmentRepository departmentRepository,
                              RoomRepository roomRepository,
                              MedicalStaffAppointmentService medicalStaffAppointmentService) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.departmentRepository = departmentRepository;
        this.roomRepository = roomRepository;
        this.medicalStaffAppointmentService = medicalStaffAppointmentService;
    }

    public List<Appointment> findAll() {
        return appointmentRepository.findAll();
    }

    public Appointment findById(String id) {
        if (id == null) return null;
        return appointmentRepository.findById(id);
    }

    public List<Appointment> findByPatientId(String patientId) {
        return appointmentRepository.findAll().stream()
                .filter(a -> patientId != null && patientId.equals(a.getPatientId()))
                .toList();
    }

    public List<Appointment> findByDepartmentId(String departmentId) {
        return appointmentRepository.findAll().stream()
                .filter(a -> departmentId != null && departmentId.equals(a.getDepartmentId()))
                .toList();
    }

    public List<Appointment> findByRoomId(String roomId) {
        return appointmentRepository.findAll().stream()
                .filter(a -> roomId != null && roomId.equals(a.getRoomId()))
                .toList();
    }

    public List<Appointment> findFilteredAndSorted(String patientId, String departmentId,
                                                   Appointment.AppointmentStatus status,
                                                   LocalDate dateFrom, LocalDate dateTo,
                                                   String sortBy, String sortDir) {
        Comparator<Appointment> comparator = switch (sortBy == null ? "id" : sortBy) {
            case "patientId" -> Comparator.comparing(Appointment::getPatientId, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
            case "departmentId" -> Comparator.comparing(Appointment::getDepartmentId, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
            case "roomId" -> Comparator.comparing(Appointment::getRoomId, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
            case "admissionDate" -> Comparator.comparing(Appointment::getAdmissionDate, Comparator.nullsLast(Comparator.naturalOrder()));
            case "status" -> Comparator.comparing(a -> a.getStatus() == null ? "" : a.getStatus().name());
            default -> Comparator.comparing(Appointment::getId, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
        };
        if ("desc".equalsIgnoreCase(sortDir)) {
            comparator = comparator.reversed();
        }

        return appointmentRepository.findAll().stream()
                .filter(a -> isBlank(patientId) || patientId.equals(a.getPatientId()))
                .filter(a -> isBlank(departmentId) || departmentId.equals(a.getDepartmentId()))
                .filter(a -> status == null || status == a.getStatus())
                .filter(a -> dateFrom == null || (a.getAdmissionDate() != null && !a.getAdmissionDate().toLocalDate().isBefore(dateFrom)))
                .filter(a -> dateTo == null || (a.getAdmissionDate() != null && !a.getAdmissionDate().toLocalDate().isAfter(dateTo)))
                .sorted(comparator)
                .toList();
    }

    public Appointment save(Appointment appointment) {
        normalize(appointment);
        if (appointmentRepository.findById(appointment.getId()) != null) {
            throw new IllegalArgumentException("Exista deja o programare cu ID-ul: " + appointment.getId());
        }
        validateBusinessRules(appointment, null);
        appointmentRepository.save(appointment);
        syncRoomStatus(appointment.getRoomId());
        return appointment;
    }

    public Appointment update(Appointment appointment) {
        normalize(appointment);
        Appointment existing = appointmentRepository.findById(appointment.getId());
        if (existing == null) {
            throw new IllegalArgumentException("Programarea cu ID-ul " + appointment.getId() + " nu exista.");
        }
        if (existing.getStatus() == Appointment.AppointmentStatus.COMPLETED
                && appointment.getStatus() == Appointment.AppointmentStatus.CANCELLED) {
            throw new IllegalArgumentException("O programare deja finalizata (COMPLETED) nu poate fi anulata (CANCELLED).");
        }
        String previousRoomId = existing.getRoomId();
        validateBusinessRules(appointment, appointment.getId());
        appointmentRepository.update(existing, appointment);
        syncRoomStatus(appointment.getRoomId());
        if (!previousRoomId.equals(appointment.getRoomId())) {
            syncRoomStatus(previousRoomId);
        }
        return appointment;
    }

    public void deleteById(String id) {
        Appointment existing = findById(id);
        if (existing == null) return;

        medicalStaffAppointmentService.deleteByAppointmentId(id);
        appointmentRepository.delete(existing);
        syncRoomStatus(existing.getRoomId());
    }

    private void validateBusinessRules(Appointment appointment, String excludeId) {
        if (patientRepository.findById(appointment.getPatientId()) == null) {
            throw new IllegalArgumentException("Pacientul selectat (" + appointment.getPatientId() + ") nu exista.");
        }
        if (departmentRepository.findById(appointment.getDepartmentId()) == null) {
            throw new IllegalArgumentException("Departamentul selectat (" + appointment.getDepartmentId() + ") nu exista.");
        }
        Room room = roomRepository.findById(appointment.getRoomId());
        if (room == null) {
            throw new IllegalArgumentException("Camera selectata (" + appointment.getRoomId() + ") nu exista.");
        }

        if (!room.getDepartmentId().equals(appointment.getDepartmentId())) {
            throw new IllegalArgumentException("Camera " + room.getId() + " apartine departamentului "
                    + room.getDepartmentId() + ", nu departamentului " + appointment.getDepartmentId() + ".");
        }

        if (appointment.getStatus() == Appointment.AppointmentStatus.SCHEDULED) {
            long activeInRoom = appointmentRepository.findAll().stream()
                    .filter(a -> !a.getId().equals(excludeId))
                    .filter(a -> a.getRoomId().equals(room.getId()))
                    .filter(a -> a.getStatus() == Appointment.AppointmentStatus.SCHEDULED)
                    .count();
            if (activeInRoom >= room.getCapacity()) {
                throw new IllegalArgumentException("Camera " + room.getNumber() + " a atins capacitatea maxima de "
                        + room.getCapacity() + " programari active (SCHEDULED).");
            }

            boolean patientDoubleBooked = appointmentRepository.findAll().stream()
                    .filter(a -> !a.getId().equals(excludeId))
                    .filter(a -> a.getPatientId().equals(appointment.getPatientId()))
                    .filter(a -> a.getStatus() == Appointment.AppointmentStatus.SCHEDULED)
                    .anyMatch(a -> appointment.getAdmissionDate() != null
                            && appointment.getAdmissionDate().equals(a.getAdmissionDate()));
            if (patientDoubleBooked) {
                throw new IllegalArgumentException("Pacientul " + appointment.getPatientId()
                        + " are deja o programare activa (SCHEDULED) la exact aceeasi data si ora.");
            }
        }
    }

    private void syncRoomStatus(String roomId) {
        Room room = roomRepository.findById(roomId);
        if (room == null) return;

        long activeCount = appointmentRepository.findAll().stream()
                .filter(a -> roomId.equals(a.getRoomId()))
                .filter(a -> a.getStatus() == Appointment.AppointmentStatus.SCHEDULED)
                .count();

        Room.RoomStatus expectedStatus = activeCount >= room.getCapacity()
                ? Room.RoomStatus.OCCUPIED
                : Room.RoomStatus.AVAILABLE;

        if (room.getStatus() != expectedStatus) {
            Room updatedRoom = new Room(
                    room.getId(),
                    room.getNumber(),
                    room.getCapacity(),
                    room.getDepartmentId(),
                    expectedStatus
            );
            roomRepository.update(room, updatedRoom);
        }
    }

    private void normalize(Appointment a) {
        if (a.getId() != null) a.setId(a.getId().trim());
        if (a.getPatientId() != null) a.setPatientId(a.getPatientId().trim());
        if (a.getDepartmentId() != null) a.setDepartmentId(a.getDepartmentId().trim());
        if (a.getRoomId() != null) a.setRoomId(a.getRoomId().trim());
    }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}