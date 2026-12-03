package org.example.hospital.model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "hospitals")
public class Hospital{
    @Id
    @NotBlank(message = "ID-ul este obligatoriu")
    @Size(max = 20, message = "ID-ul poate avea maxim 20 de caractere")
    private String id;

    @NotBlank(message = "Numele spitalului este obligatoriu")
    @Size(min = 2, max = 100, message = "Numele trebuie sa aiba intre 2 si 100 de caractere")
    private String name;

    @NotBlank(message = "Orasul este obligatoriu")
    @Size(min = 2, max = 50, message = "Orasul trebuie sa aiba intre 2 si 50 de caractere")
    private String city;

    @NotBlank(message = "Adresa este obligatorie")
    @Size(min = 5, max = 150, message = "Adresa trebuie sa aiba intre 5 si 150 de caractere")
    private String address;

    @NotBlank(message = "Telefonul este obligatoriu")
    @Pattern(regexp = "^[0-9+\\-\\s]{7,20}$", message = "Numarul de telefon trebuie sa contina intre 7 si 20 de cifre")
    private String phoneNumber;

    @OneToMany(mappedBy = "hospital")
    @JsonIgnore
    private List<Department> departments = new ArrayList<>();

    public Hospital(){}

    public Hospital(String id, String name, String city, String address, String phoneNumber) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.address = address;
        this.phoneNumber = phoneNumber;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public List<Department> getDepartments() { return departments; }
    public void setDepartments(List<Department> departments) { this.departments = departments; }
}