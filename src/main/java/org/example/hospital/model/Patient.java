package org.example.hospital.model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "patients")
public class Patient {
    @Id
    @NotBlank(message = "ID-ul este obligatoriu")
    @Size(max = 20, message = "ID-ul poate avea maxim 20 de caractere")
    private String id;

    @NotBlank(message = "Numele pacientului este obligatoriu")
    @Size(min = 2, max = 100, message = "Numele trebuie sa aiba intre 2 si 100 de caractere")
    private String name;

    @NotNull(message = "Data nasterii este obligatorie")
    @Past(message = "Data nasterii trebuie sa fie in trecut")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;

    @NotBlank(message = "Diagnosticul este obligatoriu")
    @Size(min = 2, max = 200, message = "Diagnosticul trebuie sa aiba intre 2 si 200 de caractere")
    private String diagnosis;

    @OneToMany(mappedBy = "patient")
    @JsonIgnore
    private List<Appointment> appointments = new ArrayList<>();

    public Patient() {
    }

    public Patient(String id, String name, LocalDate birthDate, String diagnosis) {
        this.id = id;
        this.name = name;
        this.birthDate = birthDate;
        this.diagnosis = diagnosis;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }
    public List<Appointment> getAppointments() { return appointments; }
    public void setAppointments(List<Appointment> appointments) { this.appointments = appointments; }
}