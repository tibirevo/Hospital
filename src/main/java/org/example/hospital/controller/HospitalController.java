package org.example.hospital.controller;

import jakarta.validation.Valid;
import org.example.hospital.model.Hospital;
import org.example.hospital.service.DepartmentService;
import org.example.hospital.service.HospitalService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/hospital")
public class HospitalController {

    private final HospitalService hospitalService;
    private final DepartmentService departmentService;

    public HospitalController(HospitalService hospitalService, DepartmentService departmentService) {
        this.hospitalService = hospitalService;
        this.departmentService = departmentService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String name,
                       @RequestParam(required = false) String city,
                       @RequestParam(defaultValue = "id") String sortBy,
                       @RequestParam(defaultValue = "asc") String sortDir,
                       Model model) {
        model.addAttribute("hospitals", hospitalService.findFilteredAndSorted(name, city, sortBy, sortDir));
        model.addAttribute("name", name);
        model.addAttribute("city", city);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "hospital/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("hospital", new Hospital());
        return "hospital/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("hospital") Hospital hospital,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) return "hospital/form";
        try {
            hospitalService.save(hospital);
            redirectAttributes.addFlashAttribute("successMessage", "Spitalul " + hospital.getId() + " a fost adaugat cu succes.");
            return "redirect:/hospital";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("businessError", ex.getMessage());
            return "hospital/form";
        }
    }

    @GetMapping("/{id}")
    public String details(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Hospital hospital = hospitalService.findById(id);
        if (hospital == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Spitalul " + id + " nu a fost gasit.");
            return "redirect:/hospital";
        }
        model.addAttribute("hospital", hospital);
        model.addAttribute("departments", departmentService.findByHospitalId(id));
        return "hospital/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Hospital hospital = hospitalService.findById(id);
        if (hospital == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Spitalul " + id + " nu a fost gasit.");
            return "redirect:/hospital";
        }
        model.addAttribute("hospital", hospital);
        return "hospital/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable String id,
                         @Valid @ModelAttribute("hospital") Hospital hospital,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {
        hospital.setId(id);
        if (bindingResult.hasErrors()) return "hospital/edit";
        try {
            hospitalService.update(hospital);
            redirectAttributes.addFlashAttribute("successMessage", "Spitalul " + id + " a fost actualizat.");
            return "redirect:/hospital";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("businessError", ex.getMessage());
            return "hospital/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirectAttributes) {
        hospitalService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Spitalul " + id + " si entitatile dependente au fost sterse.");
        return "redirect:/hospital";
    }
}