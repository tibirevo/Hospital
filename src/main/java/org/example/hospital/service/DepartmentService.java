package org.example.hospital.service;
import org.example.hospital.model.Appointment;
import org.example.hospital.model.Department;
import org.example.hospital.model.Doctor;
import org.example.hospital.model.Nurse;
import org.example.hospital.model.Room;
import org.example.hospital.repository.DepartmentRepository;
import org.example.hospital.repository.HospitalRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DepartmentService {
    private final DepartmentRepository departmentRepository;
    private final HospitalRepository hospitalRepository;
    private final RoomService roomService;
    private final DoctorService doctorService;
    private final NurseService nurseService;
    private final AppointmentService appointmentService;

    public DepartmentService(DepartmentRepository departmentRepository,
                             HospitalRepository hospitalRepository,
                             RoomService roomService,
                             DoctorService doctorService,
                             NurseService nurseService,
                             AppointmentService appointmentService){
        this.departmentRepository = departmentRepository;
        this.hospitalRepository = hospitalRepository;
        this.roomService = roomService;
        this.doctorService = doctorService;
        this.nurseService = nurseService;
        this.appointmentService = appointmentService;
    }

    public List<Department> findAll(){
        return departmentRepository.findAll();
    }

    public Department findById(String id){
        return departmentRepository.findById(id);
    }

    private void validateLinks(Department department) {
        if (hospitalRepository.findById(department.getHospitalId()) == null) {
            throw new IllegalArgumentException("Spital inexistent: " + department.getHospitalId());
        }
    }

    public void save(Department department) {
        validateLinks(department);
        departmentRepository.save(department);
    }

    public void update(Department oldDepartment, Department newDepartment){
        validateLinks(newDepartment);
        departmentRepository.update(oldDepartment, newDepartment);
    }

    public void delete(Department department) {
        if (department != null) {
            deleteById(department.getId());
        }
    }

    public void deleteById(String id){
        Department department = departmentRepository.findById(id);
        if (department == null) {
            return;
        }
        for (Appointment appointment : appointmentService.findAll()) {
            if (id.equals(appointment.getDepartmentId())) {
                appointmentService.deleteById(appointment.getId());
            }
        }
        for (Room room : roomService.findAll()) {
            if (id.equals(room.getDepartmentId())) {
                roomService.deleteById(room.getId());
            }
        }
        for (Doctor doctor : doctorService.findAll()) {
            if (id.equals(doctor.getDepartmentId())) {
                doctorService.deleteById(doctor.getId());
            }
        }
        for (Nurse nurse : nurseService.findAll()) {
            if (id.equals(nurse.getDepartmentId())) {
                nurseService.deleteById(nurse.getId());
            }
        }
        departmentRepository.delete(department);
    }
}
