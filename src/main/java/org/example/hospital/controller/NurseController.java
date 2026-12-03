package org.example.hospital.controller;
import jakarta.validation.Valid;
import org.example.hospital.model.Nurse;
import org.example.hospital.service.AppointmentService;
import org.example.hospital.service.DepartmentService;
import org.example.hospital.service.NurseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/nurse")
public class NurseController {
    private final NurseService nurseService;
    private final DepartmentService departmentService;
    private final AppointmentService appointmentService;

    public NurseController(NurseService nurseService,
                           DepartmentService departmentService,
                           AppointmentService appointmentService) {
        this.nurseService = nurseService;
        this.departmentService = departmentService;
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public String listNurses(Model model) {
        model.addAttribute("nurses", nurseService.findAll());
        return "nurse/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("nurse", new Nurse());
        model.addAttribute("departments", departmentService.findAll());
        return "nurse/form";
    }

    @PostMapping
    public String createNurse(@Valid @ModelAttribute("nurse") Nurse nurse,
                              BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentService.findAll());
            return "nurse/form";
        }
        try {
            nurseService.save(nurse);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("businessError", e.getMessage());
            model.addAttribute("departments", departmentService.findAll());
            return "nurse/form";
        }
        return "redirect:/nurse";
    }

    @GetMapping("/{id}")
    public String showDetails(@PathVariable("id") String id, Model model) {
        Nurse nurse = nurseService.findById(id);
        if (nurse == null) return "redirect:/nurse";
        model.addAttribute("nurse", nurse);
        model.addAttribute("department", departmentService.findById(nurse.getDepartmentId()));
        model.addAttribute("appointments", appointmentService.findByMedicalStaffId(id));
        return "nurse/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") String id, Model model) {
        Nurse nurse = nurseService.findById(id);
        if (nurse == null) return "redirect:/nurse";
        model.addAttribute("nurse", nurse);
        model.addAttribute("departments", departmentService.findAll());
        return "nurse/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateNurse(@PathVariable("id") String id,
                              @Valid @ModelAttribute("nurse") Nurse newNurse,
                              BindingResult bindingResult, Model model) {
        newNurse.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentService.findAll());
            return "nurse/edit";
        }
        try {
            Nurse oldNurse = nurseService.findById(id);
            if (oldNurse == null) {
                bindingResult.reject("businessError", "Asistenta nu a fost gasita.");
                model.addAttribute("departments", departmentService.findAll());
                return "nurse/edit";
            }
            nurseService.update(oldNurse, newNurse);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("businessError", e.getMessage());
            model.addAttribute("departments", departmentService.findAll());
            return "nurse/edit";
        }
        return "redirect:/nurse";
    }

    @PostMapping("/{id}/delete")
    public String deleteNurse(@PathVariable("id") String id) {
        nurseService.deleteById(id);
        return "redirect:/nurse";
    }
}
