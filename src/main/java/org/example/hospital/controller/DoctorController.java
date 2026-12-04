package org.example.hospital.controller;
import jakarta.validation.Valid;
import org.example.hospital.model.Doctor;
import org.example.hospital.service.AppointmentService;
import org.example.hospital.service.DepartmentService;
import org.example.hospital.service.DoctorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/doctor")
public class DoctorController {
    private final DoctorService doctorService;
    private final DepartmentService departmentService;
    private final AppointmentService appointmentService;

    public DoctorController(DoctorService doctorService,
                            DepartmentService departmentService,
                            AppointmentService appointmentService) {
        this.doctorService = doctorService;
        this.departmentService = departmentService;
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public String listDoctors(Model model) {
        model.addAttribute("doctors", doctorService.findAll());
        return "doctor/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("doctor", new Doctor());
        model.addAttribute("departments", departmentService.findAll());
        return "doctor/form";
    }

    @PostMapping
    public String createDoctor(@Valid @ModelAttribute("doctor") Doctor doctor,
                               BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentService.findAll());
            return "doctor/form";
        }
        try {
            doctorService.save(doctor);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("businessError", e.getMessage());
            model.addAttribute("departments", departmentService.findAll());
            return "doctor/form";
        }
        return "redirect:/doctor";
    }

    @GetMapping("/{id}")
    public String showDoctorDetails(@PathVariable("id") String id, Model model) {
        Doctor doctor = doctorService.findById(id);
        if (doctor == null) return "redirect:/doctor";
        model.addAttribute("doctor", doctor);
        model.addAttribute("department", departmentService.findById(doctor.getDepartmentId()));
        model.addAttribute("appointments", appointmentService.findByMedicalStaffId(id));
        return "doctor/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") String id, Model model) {
        Doctor doctor = doctorService.findById(id);
        if (doctor == null) return "redirect:/doctor";
        model.addAttribute("doctor", doctor);
        model.addAttribute("departments", departmentService.findAll());
        return "doctor/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateDoctor(@PathVariable("id") String id,
                               @Valid @ModelAttribute("doctor") Doctor newDoctor,
                               BindingResult bindingResult, Model model) {
        newDoctor.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentService.findAll());
            return "doctor/edit";
        }
        try {
            Doctor oldDoctor = doctorService.findById(id);
            if (oldDoctor == null) {
                bindingResult.reject("businessError", "Doctorul nu a fost gasit.");
                model.addAttribute("departments", departmentService.findAll());
                return "doctor/edit";
            }
            doctorService.update(oldDoctor, newDoctor);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("businessError", e.getMessage());
            model.addAttribute("departments", departmentService.findAll());
            return "doctor/edit";
        }
        return "redirect:/doctor";
    }

    @PostMapping("/{id}/delete")
    public String deleteDoctor(@PathVariable("id") String id) {
        doctorService.deleteById(id);
        return "redirect:/doctor";
    }
}
