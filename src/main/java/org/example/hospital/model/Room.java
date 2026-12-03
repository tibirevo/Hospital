package org.example.hospital.model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rooms")
public class Room {

    public enum RoomStatus {
        AVAILABLE,
        OCCUPIED
    }

    @Id
    @NotBlank(message = "ID-ul este obligatoriu")
    @Size(max = 20, message = "ID-ul poate avea maxim 20 de caractere")
    private String id;

    @NotBlank(message = "Numarul camerei este obligatoriu")
    @Size(max = 20, message = "Numarul camerei poate avea maxim 20 de caractere")
    private String number;

    @Positive(message = "Capacitatea trebuie sa fie mai mare decat 0")
    @Max(value = 50, message = "Capacitatea maxima este 50")
    private int capacity;

    @NotBlank(message = "Departamentul este obligatoriu")
    @Column(name = "department_id", nullable = false)
    private String departmentId;

    @NotNull(message = "Statusul camerei este obligatoriu")
    @Enumerated(EnumType.STRING)
    private RoomStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", insertable = false, updatable = false)
    @JsonIgnore
    private Department department;

    @OneToMany(mappedBy = "room")
    @JsonIgnore
    private List<Appointment> appointments = new ArrayList<>();

    public Room() {
    }

    public Room(String id, String number, int capacity, String departmentId, RoomStatus status) {
        this.id = id;
        this.number = number;
        this.capacity = capacity;
        this.departmentId = departmentId;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public String getDepartmentId() { return departmentId; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }
    public RoomStatus getStatus() { return status; }
    public void setStatus(RoomStatus status) { this.status = status; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
    public List<Appointment> getAppointments() { return appointments; }
    public void setAppointments(List<Appointment> appointments) { this.appointments = appointments; }
}