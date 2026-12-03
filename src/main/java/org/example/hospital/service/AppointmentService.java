package org.example.hospital.service;
import org.example.hospital.model.Appointment;
import org.example.hospital.model.MedicalStaffAppointment;
import org.example.hospital.model.Room;
import org.example.hospital.repository.AppointmentRepository;
import org.example.hospital.repository.DepartmentRepository;
import org.example.hospital.repository.PatientRepository;
import org.example.hospital.repository.RoomRepository;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class AppointmentService {
    private final AppointmentRepository repository;
    private final PatientRepository patientRepository;
    private final DepartmentRepository departmentRepository;
    private final RoomRepository roomRepository;
    private final MedicalStaffAppointmentService msaService;

    public AppointmentService(AppointmentRepository repository,
                              PatientRepository patientRepository,
                              DepartmentRepository departmentRepository,
                              RoomRepository roomRepository,
                              MedicalStaffAppointmentService msaService) {

        this.repository = repository;
        this.patientRepository = patientRepository;
        this.departmentRepository = departmentRepository;
        this.roomRepository = roomRepository;
        this.msaService = msaService;
    }

    public List<Appointment> findAll() {
        return repository.findAll();
    }

    public Appointment findById(String id) {
        return repository.findById(id);
    }

    public List<Appointment> findByPatientId(String patientId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : repository.findAll()) {
            if (patientId.equals(a.getPatientId())) result.add(a);
        }
        return result;
    }

    public List<Appointment> findByDepartmentId(String departmentId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : repository.findAll()) {
            if (departmentId.equals(a.getDepartmentId())) result.add(a);
        }
        return result;
    }

    public List<Appointment> findByRoomId(String roomId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : repository.findAll()) {
            if (roomId.equals(a.getRoomId())) result.add(a);
        }
        return result;
    }

    public List<Appointment> findByMedicalStaffId(String staffId) {
        List<Appointment> result = new ArrayList<>();
        for (MedicalStaffAppointment msa : msaService.findByMedicalStaffId(staffId)) {
            Appointment a = repository.findById(msa.getAppointmentId());
            if (a != null) result.add(a);
        }
        return result;
    }

    private void validateBusinessRules(Appointment appointment, String ignoreId) {
        if (patientRepository.findById(appointment.getPatientId()) == null) {
            throw new IllegalArgumentException("Pacientul cu ID-ul '" + appointment.getPatientId() + "' nu exista.");
        }
        if (departmentRepository.findById(appointment.getDepartmentId()) == null) {
            throw new IllegalArgumentException("Departamentul cu ID-ul '" + appointment.getDepartmentId() + "' nu exista.");
        }
        Room room = roomRepository.findById(appointment.getRoomId());
        if (room == null) {
            throw new IllegalArgumentException("Camera cu ID-ul '" + appointment.getRoomId() + "' nu exista.");
        }
        if (!appointment.getDepartmentId().equals(room.getDepartmentId())) {
            throw new IllegalArgumentException("Camera '" + room.getId() + "' apartine departamentului '" + room.getDepartmentId() + "', nu lui '" + appointment.getDepartmentId() + "'.");
        }
        if (appointment.getStatus() == Appointment.AppointmentStatus.SCHEDULED) {
            int scheduledCount = 0;
            for (Appointment existing : repository.findAll()) {
                if (ignoreId != null && ignoreId.equals(existing.getId())) continue;
                if (room.getId().equals(existing.getRoomId())
                        && existing.getStatus() == Appointment.AppointmentStatus.SCHEDULED) {
                    scheduledCount++;
                }
            }
            if (scheduledCount >= room.getCapacity()) {
                throw new IllegalArgumentException("Camera '" + room.getNumber() + "' a atins capacitatea maxima de " + room.getCapacity() + " programari active.");
            }
        }
    }

    public void save(Appointment appointment) {
        validateBusinessRules(appointment, null);
        repository.save(appointment);
    }

    public void update(Appointment oldAppointment, Appointment newAppointment) {
        validateBusinessRules(newAppointment, oldAppointment.getId());
        repository.update(oldAppointment, newAppointment);
    }

    public void delete(Appointment appointment) {
        if (appointment != null) deleteById(appointment.getId());
    }

    public void deleteById(String id) {
        Appointment appointment = repository.findById(id);
        if (appointment == null) return;
        for (MedicalStaffAppointment msa : msaService.findByAppointmentId(id)) {
            msaService.deleteById(msa.getId());
        }
        repository.delete(appointment);
    }
}
