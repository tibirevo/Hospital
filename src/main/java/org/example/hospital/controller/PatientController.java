package org.example.hospital.controller;

import jakarta.validation.Valid;
import org.example.hospital.model.Patient;
import org.example.hospital.service.AppointmentService;
import org.example.hospital.service.PatientService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/patient")
public class PatientController {

    private final PatientService patientService;
    private final AppointmentService appointmentService;

    public PatientController(PatientService patientService, AppointmentService appointmentService) {
        this.patientService = patientService;
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String name,
                       @RequestParam(required = false) String diagnosis,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birthDateFrom,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birthDateTo,
                       @RequestParam(defaultValue = "id") String sortBy,
                       @RequestParam(defaultValue = "asc") String sortDir,
                       Model model) {
        model.addAttribute("patients", patientService.findFilteredAndSorted(name, diagnosis, birthDateFrom, birthDateTo, sortBy, sortDir));
        model.addAttribute("name", name);
        model.addAttribute("diagnosis", diagnosis);
        model.addAttribute("birthDateFrom", birthDateFrom);
        model.addAttribute("birthDateTo", birthDateTo);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "patient/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("patient", new Patient());
        return "patient/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("patient") Patient patient,
                         BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) return "patient/form";
        try {
            patientService.save(patient);
            redirectAttributes.addFlashAttribute("successMessage", "Pacientul " + patient.getId() + " a fost adaugat.");
            return "redirect:/patient";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("businessError", ex.getMessage());
            return "patient/form";
        }
    }

    @GetMapping("/{id}")
    public String details(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Patient patient = patientService.findById(id);
        if (patient == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Pacientul " + id + " nu a fost gasit.");
            return "redirect:/patient";
        }
        model.addAttribute("patient", patient);
        model.addAttribute("appointments", appointmentService.findByPatientId(id));
        return "patient/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Patient patient = patientService.findById(id);
        if (patient == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Pacientul " + id + " nu a fost gasit.");
            return "redirect:/patient";
        }
        model.addAttribute("patient", patient);
        return "patient/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable String id,
                         @Valid @ModelAttribute("patient") Patient patient,
                         BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        patient.setId(id);
        if (bindingResult.hasErrors()) return "patient/edit";
        try {
            patientService.update(patient);
            redirectAttributes.addFlashAttribute("successMessage", "Pacientul " + id + " a fost actualizat.");
            return "redirect:/patient";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("businessError", ex.getMessage());
            return "patient/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirectAttributes) {
        patientService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Pacientul " + id + " si programarile sale au fost sterse.");
        return "redirect:/patient";
    }
}