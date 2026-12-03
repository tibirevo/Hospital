package org.example.hospital.model;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "nurses")
public class Nurse extends MedicalStaff {
    public enum QualificationLevel {
        JUNIOR,
        SENIOR,
        HEAD
    }

    @NotNull(message = "Nivelul de calificare este obligatoriu")
    @Enumerated(EnumType.STRING)
    private QualificationLevel qualificationLevel;

    public Nurse() {
        super();
    }

    public Nurse (String id, String name, String departmentId, QualificationLevel qualificationLevel) {
        super(id, name, departmentId);
        this.qualificationLevel = qualificationLevel;
    }

    public QualificationLevel getQualificationLevel() {
        return qualificationLevel;
    }

    public void setQualificationLevel(QualificationLevel qualificationLevel) {
        this.qualificationLevel = qualificationLevel;
    }
}
