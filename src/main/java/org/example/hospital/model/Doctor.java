package org.example.hospital.model;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "doctors")
public class Doctor extends MedicalStaff {
    @NotBlank(message = "Numarul de licenta este obligatoriu")
    @Size(min = 3, max = 30, message = "Licenta trebuie sa aiba intre 3 si 30 de caractere")
    @Column(name = "license_number", nullable = false, unique = true)
    private String licenseNumber;

    @NotBlank(message = "Specializarea este obligatorie")
    @Size(min = 2, max = 80, message = "Specializarea trebuie sa aiba intre 2 si 80 de caractere")
    private String specialization;

    @Min(value = 0, message = "Anii de experienta nu pot fi negativi")
    @Max(value = 70, message = "Anii de experienta nu pot depasi 70")
    private int yearsOfExperience;

    public Doctor() {
        super();
    }

    public Doctor(String id, String name, String departmentId, String licenseNumber, String specialization, int yearsOfExperience) {
        super(id, name, departmentId);
        this.licenseNumber = licenseNumber;
        this.specialization = specialization;
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public int getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(int yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
}

