package org.example.hospital.controller;

import jakarta.validation.Valid;
import org.example.hospital.model.Appointment;
import org.example.hospital.model.Doctor;
import org.example.hospital.model.MedicalStaffAppointment;
import org.example.hospital.service.AppointmentService;
import org.example.hospital.service.DepartmentService;
import org.example.hospital.service.DoctorService;
import org.example.hospital.service.MedicalStaffAppointmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Objects;

@Controller
@RequestMapping("/doctor")
public class DoctorController {

    private final DoctorService doctorService;
    private final DepartmentService departmentService;
    private final MedicalStaffAppointmentService msaService;
    private final AppointmentService appointmentService;

    public DoctorController(DoctorService doctorService, DepartmentService departmentService,
                            MedicalStaffAppointmentService msaService, AppointmentService appointmentService) {
        this.doctorService = doctorService;
        this.departmentService = departmentService;
        this.msaService = msaService;
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String name,
                       @RequestParam(required = false) String specialization,
                       @RequestParam(required = false) String departmentId,
                       @RequestParam(required = false) Integer minExperience,
                       @RequestParam(defaultValue = "id") String sortBy,
                       @RequestParam(defaultValue = "asc") String sortDir,
                       Model model) {
        model.addAttribute("doctors", doctorService.findFilteredAndSorted(name, specialization, departmentId, minExperience, sortBy, sortDir));
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("name", name);
        model.addAttribute("specialization", specialization);
        model.addAttribute("departmentId", departmentId);
        model.addAttribute("minExperience", minExperience);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "doctor/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("doctor", new Doctor());
        model.addAttribute("departments", departmentService.findAll());
        return "doctor/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("doctor") Doctor doctor,
                         BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentService.findAll());
            return "doctor/form";
        }
        try {
            doctorService.save(doctor);
            redirectAttributes.addFlashAttribute("successMessage", "Doctorul " + doctor.getId() + " a fost adaugat.");
            return "redirect:/doctor";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("businessError", ex.getMessage());
            model.addAttribute("departments", departmentService.findAll());
            return "doctor/form";
        }
    }

    @GetMapping("/{id}")
    public String details(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Doctor doctor = doctorService.findById(id);
        if (doctor == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Doctorul " + id + " nu a fost gasit.");
            return "redirect:/doctor";
        }
        List<Appointment> appointments = msaService.findByMedicalStaffId(id).stream()
                .map(MedicalStaffAppointment::getAppointmentId)
                .map(appointmentService::findById)
                .filter(Objects::nonNull)
                .toList();
        model.addAttribute("doctor", doctor);
        model.addAttribute("department", departmentService.findById(doctor.getDepartmentId()));
        model.addAttribute("appointments", appointments);
        return "doctor/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Doctor doctor = doctorService.findById(id);
        if (doctor == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Doctorul " + id + " nu a fost gasit.");
            return "redirect:/doctor";
        }
        model.addAttribute("doctor", doctor);
        model.addAttribute("departments", departmentService.findAll());
        return "doctor/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable String id,
                         @Valid @ModelAttribute("doctor") Doctor doctor,
                         BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        doctor.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentService.findAll());
            return "doctor/edit";
        }
        try {
            doctorService.update(doctor);
            redirectAttributes.addFlashAttribute("successMessage", "Doctorul " + id + " a fost actualizat.");
            return "redirect:/doctor";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("businessError", ex.getMessage());
            model.addAttribute("departments", departmentService.findAll());
            return "doctor/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirectAttributes) {
        doctorService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Doctorul " + id + " si asignarile sale au fost sterse.");
        return "redirect:/doctor";
    }
}