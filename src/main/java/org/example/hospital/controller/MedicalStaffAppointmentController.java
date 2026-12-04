package org.example.hospital.controller;
import jakarta.validation.Valid;
import org.example.hospital.model.Doctor;
import org.example.hospital.model.MedicalStaff;
import org.example.hospital.model.MedicalStaffAppointment;
import org.example.hospital.model.Nurse;
import org.example.hospital.service.AppointmentService;
import org.example.hospital.service.DoctorService;
import org.example.hospital.service.MedicalStaffAppointmentService;
import org.example.hospital.service.NurseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/medicalstaffappointment")
public class MedicalStaffAppointmentController {
    private final MedicalStaffAppointmentService service;
    private final AppointmentService appointmentService;
    private final DoctorService doctorService;
    private final NurseService nurseService;

    public MedicalStaffAppointmentController(MedicalStaffAppointmentService service,
                                             AppointmentService appointmentService,
                                             DoctorService doctorService,
                                             NurseService nurseService) {
        this.service = service;
        this.appointmentService = appointmentService;
        this.doctorService = doctorService;
        this.nurseService = nurseService;
    }

    private void loadFormLists(Model model) {
        model.addAttribute("appointments", appointmentService.findAll());
        List<MedicalStaff> staffList = new ArrayList<>();
        staffList.addAll(doctorService.findAll());
        staffList.addAll(nurseService.findAll());
        model.addAttribute("staffList", staffList);
    }

    @GetMapping
    public String listAll(Model model) {
        model.addAttribute("medicalStaffAppointments", service.findAll());
        return "medicalstaffappointment/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("medicalStaffAppointment", new MedicalStaffAppointment());
        loadFormLists(model);
        return "medicalstaffappointment/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("medicalStaffAppointment") MedicalStaffAppointment msa,
                         BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            loadFormLists(model);
            return "medicalstaffappointment/form";
        }
        try {
            service.save(msa);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("businessError", e.getMessage());
            loadFormLists(model);
            return "medicalstaffappointment/form";
        }
        return "redirect:/medicalstaffappointment";
    }

    @GetMapping("/{id}")
    public String showDetails(@PathVariable("id") String id, Model model) {
        MedicalStaffAppointment msa = service.findById(id);
        if (msa == null) return "redirect:/medicalstaffappointment";
        model.addAttribute("medicalStaffAppointment", msa);
        model.addAttribute("appointment", appointmentService.findById(msa.getAppointmentId()));

        Doctor d = doctorService.findById(msa.getMedicalStaffId());
        Nurse n = nurseService.findById(msa.getMedicalStaffId());
        model.addAttribute("staffMember", d != null ? d : n);
        model.addAttribute("staffType", d != null ? "Doctor" : (n != null ? "Nurse" : "Unknown"));
        return "medicalstaffappointment/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") String id, Model model) {
        MedicalStaffAppointment msa = service.findById(id);
        if (msa == null) return "redirect:/medicalstaffappointment";
        model.addAttribute("medicalStaffAppointment", msa);
        loadFormLists(model);
        return "medicalstaffappointment/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") String id,
                         @Valid @ModelAttribute("medicalStaffAppointment") MedicalStaffAppointment newMsa,
                         BindingResult bindingResult, Model model) {
        newMsa.setId(id);
        if (bindingResult.hasErrors()) {
            loadFormLists(model);
            return "medicalstaffappointment/edit";
        }
        try {
            MedicalStaffAppointment oldMsa = service.findById(id);
            if (oldMsa == null) {
                bindingResult.reject("businessError", "Asignarea nu a fost gasita.");
                loadFormLists(model);
                return "medicalstaffappointment/edit";
            }
            service.update(oldMsa, newMsa);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("businessError", e.getMessage());
            loadFormLists(model);
            return "medicalstaffappointment/edit";
        }
        return "redirect:/medicalstaffappointment";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") String id) {
        service.deleteById(id);
        return "redirect:/medicalstaffappointment";
    }
}
