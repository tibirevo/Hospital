package org.example.hospital.model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "appointments")
public class Appointment {

    public enum AppointmentStatus {
        SCHEDULED,
        COMPLETED,
        CANCELLED
    }

    @Id
    @NotBlank(message = "ID-ul este obligatoriu")
    @Size(max = 20, message = "ID-ul poate avea maxim 20 de caractere")
    private String id;

    @NotBlank(message = "Pacientul este obligatoriu")
    @Column(name = "patient_id", nullable = false)
    private String patientId;

    @NotBlank(message = "Departamentul este obligatoriu")
    @Column(name = "department_id", nullable = false)
    private String departmentId;

    @NotBlank(message = "Camera este obligatorie")
    @Column(name = "room_id", nullable = false)
    private String roomId;

    @NotNull(message = "Data programarii este obligatorie")
    @FutureOrPresent(message = "Data programarii trebuie sa fie in prezent sau viitor")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime admissionDate;

    @NotNull(message = "Statusul este obligatoriu")
    @Enumerated(EnumType.STRING)
    private AppointmentStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", insertable = false, updatable = false)
    @JsonIgnore
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", insertable = false, updatable = false)
    @JsonIgnore
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", insertable = false, updatable = false)
    @JsonIgnore
    private Room room;

    @OneToMany(mappedBy = "appointment")
    @JsonIgnore
    private List<MedicalStaffAppointment> staffAppointments = new ArrayList<>();

    public Appointment() {
    }

    public Appointment(String id, String patientId, String departmentId, String roomId, LocalDateTime admissionDate, AppointmentStatus status) {
        this.id = id;
        this.patientId = patientId;
        this.departmentId = departmentId;
        this.roomId = roomId;
        this.admissionDate = admissionDate;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }
    public String getDepartmentId() { return departmentId; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public LocalDateTime getAdmissionDate() { return admissionDate; }
    public void setAdmissionDate(LocalDateTime admissionDate) { this.admissionDate = admissionDate; }
    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    public List<MedicalStaffAppointment> getStaffAppointments() { return staffAppointments; }
    public void setStaffAppointments(List<MedicalStaffAppointment> staffAppointments) { this.staffAppointments = staffAppointments; }
}