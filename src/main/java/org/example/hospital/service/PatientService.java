package org.example.hospital.service;
import org.example.hospital.model.Appointment;
import org.example.hospital.model.Patient;
import org.example.hospital.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientService {
    private final PatientRepository repository;
    private final AppointmentService appointmentService;

    public PatientService(PatientRepository repository, AppointmentService appointmentService){
        this.appointmentService = appointmentService;
        this.repository = repository;
    }

    public List<Patient> findAll(){
        return repository.findAll();
    }

    public Patient findById(String id){
        return repository.findById(id);
    }

    public void save(Patient patient) {
        repository.save(patient);
    }

    public void update(Patient oldPatient, Patient newPatient) {
        repository.update(oldPatient, newPatient);
    }

    public void delete(Patient patient) {
        if(patient != null) {
            deleteById(patient.getId());
        }
    }

    public void deleteById(String id) {
        Patient patient = repository.findById(id);
        if (patient == null) return;
        for (Appointment a : appointmentService.findByPatientId(id)) {
            appointmentService.deleteById(a.getId());
        }
        repository.delete(patient);
    }
}
