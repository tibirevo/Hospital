package org.example.hospital.model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "medical_staff")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class MedicalStaff {
    @Id
    @NotBlank(message = "ID-ul este obligatoriu")
    @Size(max = 20, message = "ID-ul poate avea maxim 20 de caractere")
    private String id;

    @NotBlank(message = "Numele este obligatoriu")
    @Size(min = 2, max = 100, message = "Numele trebuie sa aiba intre 2 si 100 de caractere")
    private String name;

    @NotBlank(message = "Departamentul este obligatoriu")
    @Column(name = "department_id", nullable = false)
    private String departmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", insertable = false, updatable = false)
    @JsonIgnore
    private Department department;

    @OneToMany(mappedBy = "medicalStaff")
    @JsonIgnore
    private List<MedicalStaffAppointment> staffAppointments = new ArrayList<>();

    public MedicalStaff() {
    }

    public MedicalStaff(String id, String name, String departmentId) {
        this.id = id;
        this.name = name;
        this.departmentId = departmentId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDepartmentId() { return departmentId; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
    public List<MedicalStaffAppointment> getStaffAppointments() { return staffAppointments; }
    public void setStaffAppointments(List<MedicalStaffAppointment> staffAppointments) { this.staffAppointments = staffAppointments; }
}