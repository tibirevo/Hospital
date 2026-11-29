package org.example.hospital.service;

import org.example.hospital.model.Appointment;
import org.example.hospital.model.MedicalStaffAppointment;
import org.example.hospital.model.Room;
import org.example.hospital.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DepartmentRepository departmentRepository;
    private final RoomRepository roomRepository;
    private final MedicalStaffAppointmentService msaService;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              PatientRepository patientRepository,
                              DepartmentRepository departmentRepository,
                              RoomRepository roomRepository,
                              MedicalStaffAppointmentService msaService) {

        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.departmentRepository = departmentRepository;
        this.roomRepository = roomRepository;
        this.msaService = msaService;
    }

    public List<Appointment> findAll() {
        return appointmentRepository.findAll();
    }

    public Appointment findById(String id) {
        return appointmentRepository.findById(id);
    }

    private void validateLinks(Appointment appointment) {
        if (patientRepository.findById(appointment.getPatientId()) == null) {
            throw new IllegalArgumentException("Patient inexistent: " + appointment.getPatientId());
        }
        if (departmentRepository.findById(appointment.getDepartmentId()) == null) {
            throw new IllegalArgumentException("Department inexistent: " + appointment.getDepartmentId());
        }
        Room room = roomRepository.findById(appointment.getRoomId());
        if (room == null) {
            throw new IllegalArgumentException("Room inexistent: " + appointment.getRoomId());
        }
        if (!appointment.getDepartmentId().equals(room.getDepartmentId())) {
            throw new IllegalArgumentException("Camera " + room.getId() + " nu apartine departamentului " + appointment.getDepartmentId());
        }
    }

    public void save(Appointment appointment) {
        validateLinks(appointment);
        appointmentRepository.save(appointment);
    }

    public void update(Appointment oldAppointment, Appointment newAppointment){
        validateLinks(newAppointment);
        appointmentRepository.update(oldAppointment, newAppointment);
    }

    public void delete(Appointment appointment) {
        if (appointment != null) {
            deleteById(appointment.getId());
        }
    }


    public void deleteById(String id) {
        Appointment appointment = appointmentRepository.findById(id);
        if (appointment == null) {
            return;
        }
        for (MedicalStaffAppointment msa : msaService.findAll()) {
            if (id.equals(msa.getAppointmentId())) {
                msaService.deleteById(msa.getId());
            }
        }
        appointmentRepository.delete(appointment);
    }
}
