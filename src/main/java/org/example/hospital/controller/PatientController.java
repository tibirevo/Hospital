package org.example.hospital.controller;
import jakarta.validation.Valid;
import org.example.hospital.model.Patient;
import org.example.hospital.service.AppointmentService;
import org.example.hospital.service.PatientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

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
    public String listPatients(Model model) {
        model.addAttribute("patients", patientService.findAll());
        return "patient/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("patient", new Patient());
        return "patient/form";
    }

    @PostMapping
    public String createPatient(@Valid @ModelAttribute("patient") Patient patient, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) return "patient/form";
        try {
            patientService.save(patient);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("businessError", e.getMessage());
            return "patient/form";
        }
        return "redirect:/patient";
    }

    @GetMapping("/{id}")
    public String showDetails(@PathVariable("id") String id, Model model) {
        Patient patient = patientService.findById(id);
        if (patient == null) return "redirect:/patient";
        model.addAttribute("patient", patient);
        model.addAttribute("appointments", appointmentService.findByPatientId(id));
        return "patient/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") String id, Model model) {
        Patient patient = patientService.findById(id);
        if (patient == null) return "redirect:/patient";
        model.addAttribute("patient", patient);
        return "patient/edit";
    }

    @PostMapping("/{id}/edit")
    public String updatePatient(@PathVariable("id") String id,
                                @Valid @ModelAttribute("patient") Patient newPatient,
                                BindingResult bindingResult) {
        newPatient.setId(id);
        if (bindingResult.hasErrors()) return "patient/edit";
        try {
            Patient oldPatient = patientService.findById(id);
            if (oldPatient == null) {
                bindingResult.reject("businessError", "Pacientul nu a fost gasit.");
                return "patient/edit";
            }
            patientService.update(oldPatient, newPatient);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("businessError", e.getMessage());
            return "patient/edit";
        }
        return "redirect:/patient";
    }

    @PostMapping("/{id}/delete")
    public String deletePatient(@PathVariable("id") String id) {
        patientService.deleteById(id);
        return "redirect:/patient";
    }
}
