package org.example.hospital.controller;

import jakarta.validation.Valid;
import org.example.hospital.model.Appointment;
import org.example.hospital.model.MedicalStaffAppointment;
import org.example.hospital.model.Nurse;
import org.example.hospital.service.AppointmentService;
import org.example.hospital.service.DepartmentService;
import org.example.hospital.service.MedicalStaffAppointmentService;
import org.example.hospital.service.NurseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Objects;

@Controller
@RequestMapping("/nurse")
public class NurseController {

    private final NurseService nurseService;
    private final DepartmentService departmentService;
    private final MedicalStaffAppointmentService msaService;
    private final AppointmentService appointmentService;

    public NurseController(NurseService nurseService, DepartmentService departmentService,
                           MedicalStaffAppointmentService msaService, AppointmentService appointmentService) {
        this.nurseService = nurseService;
        this.departmentService = departmentService;
        this.msaService = msaService;
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String name,
                       @RequestParam(required = false) String departmentId,
                       @RequestParam(required = false) Nurse.QualificationLevel qualificationLevel,
                       @RequestParam(defaultValue = "id") String sortBy,
                       @RequestParam(defaultValue = "asc") String sortDir,
                       Model model) {
        model.addAttribute("nurses", nurseService.findFilteredAndSorted(name, departmentId, qualificationLevel, sortBy, sortDir));
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("levels", Nurse.QualificationLevel.values());
        model.addAttribute("name", name);
        model.addAttribute("departmentId", departmentId);
        model.addAttribute("qualificationLevel", qualificationLevel);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "nurse/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("nurse", new Nurse());
        model.addAttribute("departments", departmentService.findAll());
        return "nurse/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("nurse") Nurse nurse,
                         BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentService.findAll());
            return "nurse/form";
        }
        try {
            nurseService.save(nurse);
            redirectAttributes.addFlashAttribute("successMessage", "Asistenta " + nurse.getId() + " a fost adaugata.");
            return "redirect:/nurse";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("businessError", ex.getMessage());
            model.addAttribute("departments", departmentService.findAll());
            return "nurse/form";
        }
    }

    @GetMapping("/{id}")
    public String details(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Nurse nurse = nurseService.findById(id);
        if (nurse == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Asistenta " + id + " nu a fost gasita.");
            return "redirect:/nurse";
        }
        List<Appointment> appointments = msaService.findByMedicalStaffId(id).stream()
                .map(MedicalStaffAppointment::getAppointmentId)
                .map(appointmentService::findById)
                .filter(Objects::nonNull)
                .toList();
        model.addAttribute("nurse", nurse);
        model.addAttribute("department", departmentService.findById(nurse.getDepartmentId()));
        model.addAttribute("appointments", appointments);
        return "nurse/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Nurse nurse = nurseService.findById(id);
        if (nurse == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Asistenta " + id + " nu a fost gasita.");
            return "redirect:/nurse";
        }
        model.addAttribute("nurse", nurse);
        model.addAttribute("departments", departmentService.findAll());
        return "nurse/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable String id,
                         @Valid @ModelAttribute("nurse") Nurse nurse,
                         BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        nurse.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentService.findAll());
            return "nurse/edit";
        }
        try {
            nurseService.update(nurse);
            redirectAttributes.addFlashAttribute("successMessage", "Asistenta " + id + " a fost actualizata.");
            return "redirect:/nurse";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("businessError", ex.getMessage());
            model.addAttribute("departments", departmentService.findAll());
            return "nurse/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirectAttributes) {
        nurseService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Asistenta " + id + " si asignarile sale au fost sterse.");
        return "redirect:/nurse";
    }
}