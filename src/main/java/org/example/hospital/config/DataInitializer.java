package org.example.hospital.config;

import org.example.hospital.model.*;
import org.example.hospital.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final HospitalRepository hospitalRepo;
    private final DepartmentRepository departmentRepo;
    private final RoomRepository roomRepo;
    private final DoctorRepository doctorRepo;
    private final NurseRepository nurseRepo;
    private final PatientRepository patientRepo;
    private final AppointmentRepository appointmentRepo;
    private final MedicalStaffAppointmentRepository msaRepo;

    public DataInitializer(HospitalRepository hospitalRepo,
                           DepartmentRepository departmentRepo,
                           RoomRepository roomRepo,
                           DoctorRepository doctorRepo,
                           NurseRepository nurseRepo,
                           PatientRepository patientRepo,
                           AppointmentRepository appointmentRepo,
                           MedicalStaffAppointmentRepository msaRepo) {
        this.hospitalRepo = hospitalRepo;
        this.departmentRepo = departmentRepo;
        this.roomRepo = roomRepo;
        this.doctorRepo = doctorRepo;
        this.nurseRepo = nurseRepo;
        this.patientRepo = patientRepo;
        this.appointmentRepo = appointmentRepo;
        this.msaRepo = msaRepo;
    }

    @Override
    public void run(String... args) {
        // Daca exista deja date (in file sau mysql), nu suprascriem modificarile/stergerile
        if (!hospitalRepo.findAll().isEmpty() || !patientRepo.findAll().isEmpty()) {
            return;
        }

        // 1. Hospitals (10)
        hospitalRepo.save(new Hospital("H1", "Spitalul Clinic Judetean Cluj", "Cluj-Napoca", "Str. Clinicilor 3-5", "0264597852"));
        hospitalRepo.save(new Hospital("H2", "Spitalul Universitar Bucuresti", "Bucuresti", "Splaiul Independentei 169", "0213180522"));
        hospitalRepo.save(new Hospital("H3", "Spitalul Judetean Timisoara", "Timisoara", "Bd. Liviu Rebreanu 156", "0356433111"));
        hospitalRepo.save(new Hospital("H4", "Spitalul Clinic Sf. Spiridon", "Iasi", "Bd. Independentei 1", "0232240822"));
        hospitalRepo.save(new Hospital("H5", "Spitalul Clinic Judetean Brasov", "Brasov", "Calea Bucuresti 25", "0268320022"));
        hospitalRepo.save(new Hospital("H6", "Spitalul Clinic Judetean Sibiu", "Sibiu", "Bd. Corneliu Coposu 2", "0269215050"));
        hospitalRepo.save(new Hospital("H7", "Spitalul Judetean Oradea", "Oradea", "Str. Gheorghe Doja 65", "0259417169"));
        hospitalRepo.save(new Hospital("H8", "Spitalul Judetean Constanta", "Constanta", "Bd. Tomis 145", "0241616789"));
        hospitalRepo.save(new Hospital("H9", "Spitalul Clinic Judetean Craiova", "Craiova", "Str. Tabaci 1", "0251502200"));
        hospitalRepo.save(new Hospital("H10", "Spitalul Judetean Targu Mures", "Targu Mures", "Str. Gheorghe Marinescu 50", "0265212111"));

        // 2. Departments (10)
        departmentRepo.save(new Department("DEP1", "Cardiology", "H1"));
        departmentRepo.save(new Department("DEP2", "Neurology", "H1"));
        departmentRepo.save(new Department("DEP3", "Pediatrics", "H1"));
        departmentRepo.save(new Department("DEP4", "Orthopedics", "H2"));
        departmentRepo.save(new Department("DEP5", "General Surgery", "H2"));
        departmentRepo.save(new Department("DEP6", "Oncology", "H3"));
        departmentRepo.save(new Department("DEP7", "Emergency", "H3"));
        departmentRepo.save(new Department("DEP8", "Radiology", "H4"));
        departmentRepo.save(new Department("DEP9", "Dermatology", "H5"));
        departmentRepo.save(new Department("DEP10", "ICU", "H5"));

        // 3. Rooms (10)
        roomRepo.save(new Room("R1", "101", 2, "DEP1", Room.RoomStatus.AVAILABLE));
        roomRepo.save(new Room("R2", "102", 4, "DEP1", Room.RoomStatus.OCCUPIED));
        roomRepo.save(new Room("R3", "201", 2, "DEP2", Room.RoomStatus.AVAILABLE));
        roomRepo.save(new Room("R4", "202", 3, "DEP2", Room.RoomStatus.AVAILABLE));
        roomRepo.save(new Room("R5", "301", 4, "DEP3", Room.RoomStatus.OCCUPIED));
        roomRepo.save(new Room("R6", "302", 2, "DEP3", Room.RoomStatus.AVAILABLE));
        roomRepo.save(new Room("R7", "401", 3, "DEP4", Room.RoomStatus.OCCUPIED));
        roomRepo.save(new Room("R8", "402", 2, "DEP4", Room.RoomStatus.AVAILABLE));
        roomRepo.save(new Room("R9", "501", 2, "DEP5", Room.RoomStatus.AVAILABLE));
        roomRepo.save(new Room("R10", "502", 6, "DEP5", Room.RoomStatus.OCCUPIED));

        // 4. Doctors (10)
        doctorRepo.save(new Doctor("D1", "Dr. Andrei Popescu", "DEP1", "LIC-1001", "Cardiology", 15));
        doctorRepo.save(new Doctor("D2", "Dr. Elena Ionescu", "DEP2", "LIC-1002", "Neurology", 12));
        doctorRepo.save(new Doctor("D3", "Dr. Mihai Radu", "DEP1", "LIC-1003", "Cardiology", 8));
        doctorRepo.save(new Doctor("D4", "Dr. Ioana Dumitrescu", "DEP3", "LIC-1004", "Pediatrics", 10));
        doctorRepo.save(new Doctor("D5", "Dr. Cristian Stan", "DEP4", "LIC-1005", "Orthopedics", 20));
        doctorRepo.save(new Doctor("D6", "Dr. Maria Matei", "DEP2", "LIC-1006", "Neurology", 6));
        doctorRepo.save(new Doctor("D7", "Dr. Alexandru Munteanu", "DEP5", "LIC-1007", "General Surgery", 18));
        doctorRepo.save(new Doctor("D8", "Dr. Diana Lazar", "DEP3", "LIC-1008", "Pediatrics", 9));
        doctorRepo.save(new Doctor("D9", "Dr. Vlad Moldovan", "DEP4", "LIC-1009", "Orthopedics", 14));
        doctorRepo.save(new Doctor("D10", "Dr. Ana Cojocaru", "DEP5", "LIC-1010", "General Surgery", 11));

        // 5. Nurses (10)
        nurseRepo.save(new Nurse("N1", "Maria Enache", "DEP1", Nurse.QualificationLevel.SENIOR));
        nurseRepo.save(new Nurse("N2", "Carmen Voicu", "DEP1", Nurse.QualificationLevel.JUNIOR));
        nurseRepo.save(new Nurse("N3", "Daniela Lungu", "DEP2", Nurse.QualificationLevel.HEAD));
        nurseRepo.save(new Nurse("N4", "Simona Badea", "DEP2", Nurse.QualificationLevel.SENIOR));
        nurseRepo.save(new Nurse("N5", "Raluca Florea", "DEP3", Nurse.QualificationLevel.JUNIOR));
        nurseRepo.save(new Nurse("N6", "Gabriela Oprea", "DEP3", Nurse.QualificationLevel.HEAD));
        nurseRepo.save(new Nurse("N7", "Alina Dobre", "DEP4", Nurse.QualificationLevel.SENIOR));
        nurseRepo.save(new Nurse("N8", "Bianca Nistor", "DEP4", Nurse.QualificationLevel.JUNIOR));
        nurseRepo.save(new Nurse("N9", "Cristina Toma", "DEP5", Nurse.QualificationLevel.SENIOR));
        nurseRepo.save(new Nurse("N10", "Laura Tudor", "DEP5", Nurse.QualificationLevel.HEAD));

        // 6. Patients (10)
        patientRepo.save(new Patient("P1", "Ionut Marin", LocalDate.of(1985, 3, 15), "Hypertension"));
        patientRepo.save(new Patient("P2", "George Vasile", LocalDate.of(1992, 7, 22), "Migraine"));
        patientRepo.save(new Patient("P3", "Adriana Barbu", LocalDate.of(1978, 11, 5), "Arrhythmia"));
        patientRepo.save(new Patient("P4", "Stefan Neagu", LocalDate.of(2015, 1, 30), "Bronchitis"));
        patientRepo.save(new Patient("P5", "Monica Serban", LocalDate.of(1965, 6, 12), "Knee Fracture"));
        patientRepo.save(new Patient("P6", "Radu Cristea", LocalDate.of(1999, 9, 18), "Appendicitis"));
        patientRepo.save(new Patient("P7", "Teodora Mocanu", LocalDate.of(2003, 4, 25), "Sprained Ankle"));
        patientRepo.save(new Patient("P8", "Florin Stanciu", LocalDate.of(1970, 12, 1), "Angina"));
        patientRepo.save(new Patient("P9", "Oana Dragomir", LocalDate.of(2018, 8, 14), "Asthma"));
        patientRepo.save(new Patient("P10", "Lucian Preda", LocalDate.of(1988, 2, 9), "Hernia"));

        // 7. Appointments (10 - date valide in viitor)
        appointmentRepo.save(new Appointment("A1", "P1", "DEP1", "R1", LocalDateTime.of(2027, 1, 10, 9, 0), Appointment.AppointmentStatus.SCHEDULED));
        appointmentRepo.save(new Appointment("A2", "P2", "DEP2", "R3", LocalDateTime.of(2027, 1, 10, 10, 30), Appointment.AppointmentStatus.COMPLETED));
        appointmentRepo.save(new Appointment("A3", "P3", "DEP1", "R2", LocalDateTime.of(2027, 1, 11, 11, 0), Appointment.AppointmentStatus.SCHEDULED));
        appointmentRepo.save(new Appointment("A4", "P4", "DEP3", "R5", LocalDateTime.of(2027, 1, 11, 12, 15), Appointment.AppointmentStatus.CANCELLED));
        appointmentRepo.save(new Appointment("A5", "P5", "DEP4", "R7", LocalDateTime.of(2027, 1, 12, 8, 30), Appointment.AppointmentStatus.SCHEDULED));
        appointmentRepo.save(new Appointment("A6", "P6", "DEP5", "R9", LocalDateTime.of(2027, 1, 12, 14, 0), Appointment.AppointmentStatus.COMPLETED));
        appointmentRepo.save(new Appointment("A7", "P7", "DEP4", "R8", LocalDateTime.of(2027, 1, 13, 9, 45), Appointment.AppointmentStatus.SCHEDULED));
        appointmentRepo.save(new Appointment("A8", "P8", "DEP1", "R1", LocalDateTime.of(2027, 1, 13, 16, 0), Appointment.AppointmentStatus.SCHEDULED));
        appointmentRepo.save(new Appointment("A9", "P9", "DEP3", "R6", LocalDateTime.of(2027, 1, 14, 10, 0), Appointment.AppointmentStatus.COMPLETED));
        appointmentRepo.save(new Appointment("A10", "P10", "DEP5", "R10", LocalDateTime.of(2027, 1, 14, 13, 30), Appointment.AppointmentStatus.CANCELLED));

        // 8. MedicalStaffAppointments (10)
        msaRepo.save(new MedicalStaffAppointment("MSA1", "A1", "D1"));
        msaRepo.save(new MedicalStaffAppointment("MSA2", "A1", "N1"));
        msaRepo.save(new MedicalStaffAppointment("MSA3", "A2", "D2"));
        msaRepo.save(new MedicalStaffAppointment("MSA4", "A3", "D3"));
        msaRepo.save(new MedicalStaffAppointment("MSA5", "A4", "D4"));
        msaRepo.save(new MedicalStaffAppointment("MSA6", "A5", "D5"));
        msaRepo.save(new MedicalStaffAppointment("MSA7", "A6", "D7"));
        msaRepo.save(new MedicalStaffAppointment("MSA8", "A7", "N7"));
        msaRepo.save(new MedicalStaffAppointment("MSA9", "A8", "D1"));
        msaRepo.save(new MedicalStaffAppointment("MSA10", "A9", "N5"));
    }
}