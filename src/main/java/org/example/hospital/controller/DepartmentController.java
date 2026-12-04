package org.example.hospital.controller;
import jakarta.validation.Valid;
import org.example.hospital.model.Department;
import org.example.hospital.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/department")
public class DepartmentController {
    private final DepartmentService departmentService;
    private final HospitalService hospitalService;
    private final RoomService roomService;
    private final DoctorService doctorService;
    private final NurseService nurseService;
    private final AppointmentService appointmentService;

    public DepartmentController(DepartmentService departmentService,
                                HospitalService hospitalService,
                                RoomService roomService,
                                DoctorService doctorService,
                                NurseService nurseService,
                                AppointmentService appointmentService) {
        this.departmentService = departmentService;
        this.hospitalService = hospitalService;
        this.roomService = roomService;
        this.doctorService = doctorService;
        this.nurseService = nurseService;
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public String listDepartments(Model model) {
        model.addAttribute("departments", departmentService.findAll());
        return "department/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("department", new Department());
        model.addAttribute("hospitals", hospitalService.findAll());
        return "department/form";
    }

    @PostMapping
    public String createDepartment(@Valid @ModelAttribute("department") Department department,
                                   BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("hospitals", hospitalService.findAll());
            return "department/form";
        }
        try {
            departmentService.save(department);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("businessError", e.getMessage());
            model.addAttribute("hospitals", hospitalService.findAll());
            return "department/form";
        }
        return "redirect:/department";
    }

    @GetMapping("/{id}")
    public String showDetails(@PathVariable("id") String id, Model model) {
        Department department = departmentService.findById(id);
        if (department == null) return "redirect:/department";
        model.addAttribute("department", department);
        model.addAttribute("hospital", hospitalService.findById(department.getHospitalId()));
        model.addAttribute("rooms", roomService.findByDepartmentId(id));
        model.addAttribute("doctors", doctorService.findByDepartmentId(id));
        model.addAttribute("nurses", nurseService.findByDepartmentId(id));
        model.addAttribute("appointments", appointmentService.findByDepartmentId(id));
        return "department/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") String id, Model model) {
        Department department = departmentService.findById(id);
        if (department == null) return "redirect:/department";
        model.addAttribute("department", department);
        model.addAttribute("hospitals", hospitalService.findAll());
        return "department/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateDepartment(@PathVariable("id") String id,
                                   @Valid @ModelAttribute("department") Department newDepartment,
                                   BindingResult bindingResult, Model model) {
        newDepartment.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("hospitals", hospitalService.findAll());
            return "department/edit";
        }
        try {
            Department oldDepartment = departmentService.findById(id);
            if (oldDepartment == null) {
                bindingResult.reject("businessError", "Departamentul nu a fost gasit.");
                model.addAttribute("hospitals", hospitalService.findAll());
                return "department/edit";
            }
            departmentService.update(oldDepartment, newDepartment);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("businessError", e.getMessage());
            model.addAttribute("hospitals", hospitalService.findAll());
            return "department/edit";
        }
        return "redirect:/department";
    }

    @PostMapping("/{id}/delete")
    public String deleteDepartment(@PathVariable("id") String id) {
        departmentService.deleteById(id);
        return "redirect:/department";
    }
}
