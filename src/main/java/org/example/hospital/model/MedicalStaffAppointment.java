package org.example.hospital.model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "medical_staff_appointments")
public class MedicalStaffAppointment {
    @Id
    @NotBlank(message = "ID-ul este obligatoriu")
    @Size(max = 20, message = "ID-ul poate avea maxim 20 de caractere")
    private String id;

    @NotBlank(message = "Programarea este obligatorie")
    @Column(name = "appointment_id", nullable = false)
    private String appointmentId;

    @NotBlank(message = "Personalul medical este obligatoriu")
    @Column(name = "medical_staff_id", nullable = false)
    private String medicalStaffId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id", insertable = false, updatable = false)
    @JsonIgnore
    private Appointment appointment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medical_staff_id", insertable = false, updatable = false)
    @JsonIgnore
    private MedicalStaff medicalStaff;


    public MedicalStaffAppointment() {
    }

    public MedicalStaffAppointment(String id, String appointmentId, String medicalStaffId) {
        this.id = id;
        this.appointmentId = appointmentId;
        this.medicalStaffId = medicalStaffId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAppointmentId() { return appointmentId; }
    public void setAppointmentId(String appointmentId) { this.appointmentId = appointmentId; }
    public String getMedicalStaffId() { return medicalStaffId; }
    public void setMedicalStaffId(String medicalStaffId) { this.medicalStaffId = medicalStaffId; }
    public Appointment getAppointment() { return appointment; }
    public void setAppointment(Appointment appointment) { this.appointment = appointment; }
    public MedicalStaff getMedicalStaff() { return medicalStaff; }
    public void setMedicalStaff(MedicalStaff medicalStaff) { this.medicalStaff = medicalStaff; }
}