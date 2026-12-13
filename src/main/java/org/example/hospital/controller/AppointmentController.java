package org.example.hospital.controller;

import jakarta.validation.Valid;
import org.example.hospital.model.*;
import org.example.hospital.service.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Controller
@RequestMapping("/appointment")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PatientService patientService;
    private final DepartmentService departmentService;
    private final RoomService roomService;
    private final MedicalStaffAppointmentService msaService;
    private final DoctorService doctorService;
    private final NurseService nurseService;

    public AppointmentController(AppointmentService appointmentService,
                                 PatientService patientService,
                                 DepartmentService departmentService,
                                 RoomService roomService,
                                 MedicalStaffAppointmentService msaService,
                                 DoctorService doctorService,
                                 NurseService nurseService) {
        this.appointmentService = appointmentService;
        this.patientService = patientService;
        this.departmentService = departmentService;
        this.roomService = roomService;
        this.msaService = msaService;
        this.doctorService = doctorService;
        this.nurseService = nurseService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String patientId,
                       @RequestParam(required = false) String departmentId,
                       @RequestParam(required = false) Appointment.AppointmentStatus status,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
                       @RequestParam(defaultValue = "id") String sortBy,
                       @RequestParam(defaultValue = "asc") String sortDir,
                       Model model) {
        model.addAttribute("appointments", appointmentService.findFilteredAndSorted(patientId, departmentId, status, dateFrom, dateTo, sortBy, sortDir));
        model.addAttribute("patients", patientService.findAll());
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("statuses", Appointment.AppointmentStatus.values());
        model.addAttribute("patientId", patientId);
        model.addAttribute("departmentId", departmentId);
        model.addAttribute("status", status);
        model.addAttribute("dateFrom", dateFrom);
        model.addAttribute("dateTo", dateTo);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "appointment/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("appointment", new Appointment());
        populateFormLists(model);
        return "appointment/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("appointment") Appointment appointment,
                         BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateFormLists(model);
            return "appointment/form";
        }
        try {
            appointmentService.save(appointment);
            redirectAttributes.addFlashAttribute("successMessage", "Programarea " + appointment.getId() + " a fost adaugata (statusul camerei a fost actualizat automat).");
            return "redirect:/appointment";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("businessError", ex.getMessage());
            populateFormLists(model);
            return "appointment/form";
        }
    }

    @GetMapping("/{id}")
    public String details(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Appointment appointment = appointmentService.findById(id);
        if (appointment == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Programarea " + id + " nu a fost gasita.");
            return "redirect:/appointment";
        }
        List<MedicalStaffAppointment> links = msaService.findByAppointmentId(id);
        List<Doctor> assignedDoctors = links.stream()
                .map(l -> doctorService.findById(l.getMedicalStaffId()))
                .filter(Objects::nonNull)
                .toList();
        List<Nurse> assignedNurses = links.stream()
                .map(l -> nurseService.findById(l.getMedicalStaffId()))
                .filter(Objects::nonNull)
                .toList();

        model.addAttribute("appointment", appointment);
        model.addAttribute("patient", patientService.findById(appointment.getPatientId()));
        model.addAttribute("department", departmentService.findById(appointment.getDepartmentId()));
        model.addAttribute("room", roomService.findById(appointment.getRoomId()));
        model.addAttribute("assignedDoctors", assignedDoctors);
        model.addAttribute("assignedNurses", assignedNurses);
        return "appointment/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Appointment appointment = appointmentService.findById(id);
        if (appointment == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Programarea " + id + " nu a fost gasita.");
            return "redirect:/appointment";
        }
        model.addAttribute("appointment", appointment);
        populateFormLists(model);
        return "appointment/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable String id,
                         @Valid @ModelAttribute("appointment") Appointment appointment,
                         BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        appointment.setId(id);
        if (bindingResult.hasErrors()) {
            populateFormLists(model);
            return "appointment/edit";
        }
        try {
            appointmentService.update(appointment);
            redirectAttributes.addFlashAttribute("successMessage", "Programarea " + id + " a fost actualizata.");
            return "redirect:/appointment";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("businessError", ex.getMessage());
            populateFormLists(model);
            return "appointment/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirectAttributes) {
        appointmentService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Programarea " + id + " si asignarile asociate au fost sterse.");
        return "redirect:/appointment";
    }

    private void populateFormLists(Model model) {
        model.addAttribute("patients", patientService.findAll());
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("rooms", roomService.findAll());
    }
}