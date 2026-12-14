package org.example.hospital.service;

import org.example.hospital.model.Appointment;
import org.example.hospital.model.Room;
import org.example.hospital.repository.DepartmentRepository;
import org.example.hospital.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final DepartmentRepository departmentRepository;
    private final AppointmentService appointmentService;

    public RoomService(RoomRepository roomRepository,
                       DepartmentRepository departmentRepository,
                       AppointmentService appointmentService) {
        this.roomRepository = roomRepository;
        this.departmentRepository = departmentRepository;
        this.appointmentService = appointmentService;
    }

    public List<Room> findAll() {
        return roomRepository.findAll();
    }

    public Room findById(String id) {
        if (id == null) return null;
        return roomRepository.findById(id);
    }

    public List<Room> findByDepartmentId(String departmentId) {
        return roomRepository.findAll().stream()
                .filter(r -> departmentId != null && departmentId.equals(r.getDepartmentId()))
                .toList();
    }

    public List<Room> findFilteredAndSorted(String number, String departmentId, Room.RoomStatus status,
                                            Integer minCapacity, String sortBy, String sortDir) {
        Comparator<Room> comparator = switch (sortBy == null ? "id" : sortBy) {
            case "number" -> Comparator.comparing(Room::getNumber, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
            case "capacity" -> Comparator.comparing(Room::getCapacity, Comparator.nullsLast(Comparator.naturalOrder()));
            case "departmentId" -> Comparator.comparing(Room::getDepartmentId, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
            case "status" -> Comparator.comparing(r -> r.getStatus() == null ? "" : r.getStatus().name());
            default -> Comparator.comparing(Room::getId, Comparator.nullsLast(NormalOrderComparator.INSTANCE));
        };
        if ("desc".equalsIgnoreCase(sortDir)) {
            comparator = comparator.reversed();
        }

        return roomRepository.findAll().stream()
                .filter(r -> isBlank(number) || containsIgnoreCase(r.getNumber(), number))
                .filter(r -> isBlank(departmentId) || departmentId.equals(r.getDepartmentId()))
                .filter(r -> status == null || status == r.getStatus())
                .filter(r -> minCapacity == null || r.getCapacity() >= minCapacity)
                .sorted(comparator)
                .toList();
    }

    public Room save(Room room) {
        normalize(room);
        if (roomRepository.findById(room.getId()) != null) {
            throw new IllegalArgumentException("Exista deja o camera cu ID-ul: " + room.getId());
        }
        validateBusinessRules(room, null);
        roomRepository.save(room);
        return room;
    }

    public Room update(Room room) {
        normalize(room);
        Room existing = roomRepository.findById(room.getId());
        if (existing == null) {
            throw new IllegalArgumentException("Camera cu ID-ul " + room.getId() + " nu exista.");
        }
        validateBusinessRules(room, room.getId());

        List<Appointment> activeAppointments = appointmentService.findByRoomId(room.getId()).stream()
                .filter(a -> a.getStatus() == Appointment.AppointmentStatus.SCHEDULED)
                .toList();

        if (!existing.getDepartmentId().equals(room.getDepartmentId()) && !activeAppointments.isEmpty()) {
            throw new IllegalArgumentException("Nu poti muta camera " + room.getNumber()
                    + " in alt departament deoarece are " + activeAppointments.size() + " programari active (SCHEDULED).");
        }
        if (room.getCapacity() < activeAppointments.size()) {
            throw new IllegalArgumentException("Capacitatea nu poate fi redusa la " + room.getCapacity()
                    + " deoarece exista deja " + activeAppointments.size() + " programari active in aceasta camera.");
        }

        if (activeAppointments.size() >= room.getCapacity()) {
            room.setStatus(Room.RoomStatus.OCCUPIED);
        } else if (room.getStatus() == Room.RoomStatus.OCCUPIED) {
            room.setStatus(Room.RoomStatus.AVAILABLE);
        }

        roomRepository.update(existing, room);
        return room;
    }

    public void deleteById(String id) {
        Room existing = findById(id);
        if (existing == null) return;

        for (Appointment a : appointmentService.findByRoomId(id)) {
            appointmentService.deleteById(a.getId());
        }
        roomRepository.delete(existing);
    }

    private void validateBusinessRules(Room room, String excludeId) {
        if (room.getCapacity() <= 0) {
            throw new IllegalArgumentException("Capacitatea camerei trebuie sa fie cel putin 1.");
        }
        if (departmentRepository.findById(room.getDepartmentId()) == null) {
            throw new IllegalArgumentException("Departamentul selectat (" + room.getDepartmentId() + ") nu exista.");
        }
        boolean duplicateNumber = roomRepository.findAll().stream()
                .anyMatch(r -> !r.getId().equals(excludeId)
                        && r.getDepartmentId().equals(room.getDepartmentId())
                        && r.getNumber() != null && r.getNumber().equalsIgnoreCase(room.getNumber()));
        if (duplicateNumber) {
            throw new IllegalArgumentException("Camera cu numarul '" + room.getNumber()
                    + "' exista deja in departamentul " + room.getDepartmentId() + ".");
        }
    }

    private void normalize(Room r) {
        if (r.getId() != null) r.setId(r.getId().trim());
        if (r.getNumber() != null) r.setNumber(r.getNumber().trim());
        if (r.getDepartmentId() != null) r.setDepartmentId(r.getDepartmentId().trim());
    }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
    private boolean containsIgnoreCase(String value, String query) {
        return value != null && value.toLowerCase().contains(query.trim().toLowerCase());
    }
}