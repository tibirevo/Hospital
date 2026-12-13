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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/medicalstaffappointment")
public class MedicalStaffAppointmentController {

    private final MedicalStaffAppointmentService msaService;
    private final AppointmentService appointmentService;
    private final DoctorService doctorService;
    private final NurseService nurseService;

    public MedicalStaffAppointmentController(MedicalStaffAppointmentService msaService,
                                             AppointmentService appointmentService,
                                             DoctorService doctorService,
                                             NurseService nurseService) {
        this.msaService = msaService;
        this.appointmentService = appointmentService;
        this.doctorService = doctorService;
        this.nurseService = nurseService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String appointmentId,
                       @RequestParam(required = false) String medicalStaffId,
                       @RequestParam(required = false) String staffType,
                       @RequestParam(defaultValue = "id") String sortBy,
                       @RequestParam(defaultValue = "asc") String sortDir,
                       Model model) {
        model.addAttribute("medicalStaffAppointments",
                msaService.findFilteredAndSorted(appointmentId, medicalStaffId, staffType, sortBy, sortDir));
        model.addAttribute("appointments", appointmentService.findAll());
        model.addAttribute("staffList", getAllStaff());
        model.addAttribute("appointmentId", appointmentId);
        model.addAttribute("medicalStaffId", medicalStaffId);
        model.addAttribute("staffType", staffType);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "medicalstaffappointment/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("medicalStaffAppointment", new MedicalStaffAppointment());
        populateFormLists(model);
        return "medicalstaffappointment/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("medicalStaffAppointment") MedicalStaffAppointment msa,
                         BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateFormLists(model);
            return "medicalstaffappointment/form";
        }
        try {
            msaService.save(msa);
            redirectAttributes.addFlashAttribute("successMessage", "Asignarea " + msa.getId() + " a fost adaugata.");
            return "redirect:/medicalstaffappointment";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("businessError", ex.getMessage());
            populateFormLists(model);
            return "medicalstaffappointment/form";
        }
    }

    @GetMapping("/{id}")
    public String details(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        MedicalStaffAppointment msa = msaService.findById(id);
        if (msa == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Asignarea " + id + " nu a fost gasita.");
            return "redirect:/medicalstaffappointment";
        }
        Doctor doctor = doctorService.findById(msa.getMedicalStaffId());
        Nurse nurse = nurseService.findById(msa.getMedicalStaffId());
        model.addAttribute("medicalStaffAppointment", msa);
        model.addAttribute("appointment", appointmentService.findById(msa.getAppointmentId()));
        if (doctor != null) {
            model.addAttribute("staffType", "Doctor");
            model.addAttribute("staffMember", doctor);
        } else if (nurse != null) {
            model.addAttribute("staffType", "Nurse");
            model.addAttribute("staffMember", nurse);
        } else {
            model.addAttribute("staffType", "Unknown");
            model.addAttribute("staffMember", null);
        }
        return "medicalstaffappointment/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        MedicalStaffAppointment msa = msaService.findById(id);
        if (msa == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Asignarea " + id + " nu a fost gasita.");
            return "redirect:/medicalstaffappointment";
        }
        model.addAttribute("medicalStaffAppointment", msa);
        populateFormLists(model);
        return "medicalstaffappointment/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable String id,
                         @Valid @ModelAttribute("medicalStaffAppointment") MedicalStaffAppointment msa,
                         BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        msa.setId(id);
        if (bindingResult.hasErrors()) {
            populateFormLists(model);
            return "medicalstaffappointment/edit";
        }
        try {
            msaService.update(msa);
            redirectAttributes.addFlashAttribute("successMessage", "Asignarea " + id + " a fost actualizata.");
            return "redirect:/medicalstaffappointment";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("businessError", ex.getMessage());
            populateFormLists(model);
            return "medicalstaffappointment/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirectAttributes) {
        msaService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Asignarea " + id + " a fost stearsa.");
        return "redirect:/medicalstaffappointment";
    }

    private void populateFormLists(Model model) {
        model.addAttribute("appointments", appointmentService.findAll());
        model.addAttribute("staffList", getAllStaff());
    }

    private List<MedicalStaff> getAllStaff() {
        List<MedicalStaff> list = new ArrayList<>();
        list.addAll(doctorService.findAll());
        list.addAll(nurseService.findAll());
        return list;
    }
}