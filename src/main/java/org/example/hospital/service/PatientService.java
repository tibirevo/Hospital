package org.example.hospital.service;

import org.example.hospital.model.Appointment;
import org.example.hospital.model.Patient;
import org.example.hospital.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientService {
    private final PatientRepository patientRepository;
    private final AppointmentService appointmentService;

    public PatientService(PatientRepository patientRepository, AppointmentService appointmentService){
        this.appointmentService = appointmentService;
        this.patientRepository = patientRepository;
    }

    public List<Patient> findAll(){
        return patientRepository.findAll();
    }

    public Patient findById(String id){
        return patientRepository.findById(id);
    }

    public void save(Patient patient) {
        patientRepository.save(patient);
    }

    public void update(Patient oldPatient, Patient newPatient) {
        patientRepository.update(oldPatient, newPatient);
    }

    public void delete(Patient patient) {
        if(patient != null) {
            deleteById(patient.getId());
        }
    }

    public void deleteById(String id){
        Patient patient = patientRepository.findById(id);
        if(patient != null){
            return;
        }
        for(Appointment appointment : appointmentService.findAll()) {
            if(id.equals(appointment.getPatientId())) {
                appointmentService.deleteById(appointment.getId());
            }
        }
        patientRepository.delete(patient);
    }
}
