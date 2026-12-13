package org.example.hospital.controller;

import jakarta.validation.Valid;
import org.example.hospital.model.Department;
import org.example.hospital.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
    public String list(@RequestParam(required = false) String name,
                       @RequestParam(required = false) String hospitalId,
                       @RequestParam(defaultValue = "id") String sortBy,
                       @RequestParam(defaultValue = "asc") String sortDir,
                       Model model) {
        model.addAttribute("departments", departmentService.findFilteredAndSorted(name, hospitalId, sortBy, sortDir));
        model.addAttribute("hospitals", hospitalService.findAll());
        model.addAttribute("name", name);
        model.addAttribute("hospitalId", hospitalId);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "department/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("department", new Department());
        model.addAttribute("hospitals", hospitalService.findAll());
        return "department/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("department") Department department,
                         BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("hospitals", hospitalService.findAll());
            return "department/form";
        }
        try {
            departmentService.save(department);
            redirectAttributes.addFlashAttribute("successMessage", "Departamentul " + department.getId() + " a fost adaugat.");
            return "redirect:/department";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("businessError", ex.getMessage());
            model.addAttribute("hospitals", hospitalService.findAll());
            return "department/form";
        }
    }

    @GetMapping("/{id}")
    public String details(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Department department = departmentService.findById(id);
        if (department == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Departamentul " + id + " nu a fost gasit.");
            return "redirect:/department";
        }
        model.addAttribute("department", department);
        model.addAttribute("hospital", hospitalService.findById(department.getHospitalId()));
        model.addAttribute("rooms", roomService.findByDepartmentId(id));
        model.addAttribute("doctors", doctorService.findByDepartmentId(id));
        model.addAttribute("nurses", nurseService.findByDepartmentId(id));
        model.addAttribute("appointments", appointmentService.findByDepartmentId(id));
        return "department/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Department department = departmentService.findById(id);
        if (department == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Departamentul " + id + " nu a fost gasit.");
            return "redirect:/department";
        }
        model.addAttribute("department", department);
        model.addAttribute("hospitals", hospitalService.findAll());
        return "department/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable String id,
                         @Valid @ModelAttribute("department") Department department,
                         BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        department.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("hospitals", hospitalService.findAll());
            return "department/edit";
        }
        try {
            departmentService.update(department);
            redirectAttributes.addFlashAttribute("successMessage", "Departamentul " + id + " a fost actualizat.");
            return "redirect:/department";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("businessError", ex.getMessage());
            model.addAttribute("hospitals", hospitalService.findAll());
            return "department/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirectAttributes) {
        departmentService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Departamentul " + id + " si entitatile dependente au fost sterse.");
        return "redirect:/department";
    }
}