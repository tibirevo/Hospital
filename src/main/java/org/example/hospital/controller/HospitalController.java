package org.example.hospital.controller;
import jakarta.validation.Valid;
import org.example.hospital.model.Hospital;
import org.example.hospital.service.DepartmentService;
import org.example.hospital.service.HospitalService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;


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
    public String listHospitals(Model model) {
        model.addAttribute("hospitals", hospitalService.findAll());
        return "hospital/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("hospital", new Hospital());
        return "hospital/form";
    }

    @PostMapping
    public String createHospital(@Valid @ModelAttribute("hospital") Hospital hospital, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) return "hospital/form";
        try {
            hospitalService.save(hospital);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("businessError", e.getMessage());
            return "hospital/form";
        }
        return "redirect:/hospital";
    }

    @GetMapping("/{id}")
    public String showDetails(@PathVariable("id") String id, Model model) {
        Hospital hospital = hospitalService.findById(id);
        if (hospital == null) return "redirect:/hospital";
        model.addAttribute("hospital", hospital);
        model.addAttribute("departments", departmentService.findByHospitalId(id));
        return "hospital/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") String id, Model model) {
        Hospital hospital = hospitalService.findById(id);
        if (hospital == null) return "redirect:/hospital";
        model.addAttribute("hospital", hospital);
        return "hospital/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateHospital(@PathVariable("id") String id,
                                 @Valid @ModelAttribute("hospital") Hospital newHospital,
                                 BindingResult bindingResult) {
        newHospital.setId(id);
        if (bindingResult.hasErrors()) return "hospital/edit";
        try {
            Hospital oldHospital = hospitalService.findById(id);
            if (oldHospital == null) {
                bindingResult.reject("businessError", "Spitalul cu ID-ul '" + id + "' nu a fost gasit.");
                return "hospital/edit";
            }
            hospitalService.update(oldHospital, newHospital);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("businessError", e.getMessage());
            return "hospital/edit";
        }
        return "redirect:/hospital";
    }

    @PostMapping("/{id}/delete")
    public String deleteHospital(@PathVariable("id") String id) {
        hospitalService.deleteById(id);
        return "redirect:/hospital";
    }
}