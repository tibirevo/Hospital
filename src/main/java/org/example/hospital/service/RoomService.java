package org.example.hospital.service;
import org.example.hospital.model.Appointment;
import org.example.hospital.model.Room;
import org.example.hospital.repository.DepartmentRepository;
import org.example.hospital.repository.RoomRepository;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class RoomService {
    private final RoomRepository repository;
    private final DepartmentRepository departmentRepository;
    private final AppointmentService appointmentService;

    public RoomService(RoomRepository repository,
                       DepartmentRepository departmentRepository,
                       AppointmentService appointmentService) {
        this.repository = repository;
        this.departmentRepository = departmentRepository;
        this.appointmentService = appointmentService;
    }

    public List<Room> findAll() {
        return repository.findAll();
    }

    public Room findById(String id) {
        return repository.findById(id);
    }

    public List<Room> findByDepartmentId(String departmentId) {
        List<Room> result = new ArrayList<>();
        for (Room r : repository.findAll()) {
            if (departmentId.equals(r.getDepartmentId())) result.add(r);
        }
        return result;
    }

    private void validateBusinessRules(Room room, String ignoreId) {
        if (departmentRepository.findById(room.getDepartmentId()) == null) {
            throw new IllegalArgumentException("Departamentul cu ID-ul '" + room.getDepartmentId() + "' nu exista.");
        }
        for (Room existing : repository.findAll()) {
            if (ignoreId != null && ignoreId.equals(existing.getId())) continue;
            if (existing.getDepartmentId().equals(room.getDepartmentId())
                    && existing.getNumber().equalsIgnoreCase(room.getNumber())) {
                throw new IllegalArgumentException("Exista deja camera cu numarul '" + room.getNumber() + "' in departamentul '" + room.getDepartmentId() + "'.");
            }
        }
    }

    public void save(Room room) {
        validateBusinessRules(room, null);
        repository.save(room);
    }

    public void update(Room oldRoom, Room newRoom) {
        validateBusinessRules(newRoom, oldRoom.getId());
        repository.update(oldRoom, newRoom);
    }

    public void delete(Room room) {
        if (room != null) deleteById(room.getId());
    }

    public void deleteById(String id) {
        Room room = repository.findById(id);
        if (room == null) return;
        for (Appointment a : appointmentService.findByRoomId(id)) {
            appointmentService.deleteById(a.getId());
        }
        repository.delete(room);
    }
}
