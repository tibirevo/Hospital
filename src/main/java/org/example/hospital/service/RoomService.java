package org.example.hospital.service;

import org.example.hospital.model.Appointment;
import org.example.hospital.model.Room;
import org.example.hospital.repository.DepartmentRepository;
import org.example.hospital.repository.RoomRepository;
import org.springframework.stereotype.Service;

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
        return roomRepository.findById(id);
    }

    private void validateLinks(Room room) {
        if(departmentRepository.findById(room.getDepartmentId()) == null) {
            throw new IllegalArgumentException("Departament inexistent: " + room.getDepartmentId());
        }
        if(room.getCapacity() <= 0) {
            throw new IllegalArgumentException("Capacitatea camerei trebuie sa fie mai mare decat 0.");
        }
    }

    public void save (Room room) {
        validateLinks(room);
        roomRepository.save(room);
    }

    public void update (Room oldRoom, Room newRoom) {
        validateLinks(newRoom);
        roomRepository.update(oldRoom, newRoom);
    }

    public void delete (Room room) {
        if (room != null) {
            deleteById(room.getId());
        }
    }

    public void deleteById(String id) {
        Room room = roomRepository.findById(id);
        if (room != null) {
            return;
        }
        for (Appointment appointment : appointmentService.findAll()) {
            if (id.equals(appointment.getRoomId())) {
                appointmentService.deleteById(appointment.getId());
            }
        }
        roomRepository.delete(room);
    }
}
