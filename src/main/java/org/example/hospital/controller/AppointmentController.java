package org.example.hospital.controller;
import jakarta.validation.Valid;
import org.example.hospital.model.Appointment;
import org.example.hospital.model.Doctor;
import org.example.hospital.model.MedicalStaffAppointment;
import org.example.hospital.model.Nurse;
import org.example.hospital.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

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

    private void loadFormLists(Model model) {
        model.addAttribute("patients", patientService.findAll());
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("rooms", roomService.findAll());
    }

    @GetMapping
    public String listAppointments(Model model) {
        model.addAttribute("appointments", appointmentService.findAll());
        return "appointment/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("appointment", new Appointment());
        loadFormLists(model);
        return "appointment/form";
    }

    @PostMapping
    public String createAppointment(@Valid @ModelAttribute("appointment") Appointment appointment,
                                    BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            loadFormLists(model);
            return "appointment/form";
        }
        try {
            appointmentService.save(appointment);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("businessError", e.getMessage());
            loadFormLists(model);
            return "appointment/form";
        }
        return "redirect:/appointment";
    }

    @GetMapping("/{id}")
    public String showDetails(@PathVariable("id") String id, Model model) {
        Appointment appointment = appointmentService.findById(id);
        if (appointment == null) return "redirect:/appointment";

        List<Doctor> assignedDoctors = new ArrayList<>();
        List<Nurse> assignedNurses = new ArrayList<>();
        for (MedicalStaffAppointment msa : msaService.findByAppointmentId(id)) {
            Doctor d = doctorService.findById(msa.getMedicalStaffId());
            if (d != null) assignedDoctors.add(d);
            Nurse n = nurseService.findById(msa.getMedicalStaffId());
            if (n != null) assignedNurses.add(n);
        }

        model.addAttribute("appointment", appointment);
        model.addAttribute("patient", patientService.findById(appointment.getPatientId()));
        model.addAttribute("department", departmentService.findById(appointment.getDepartmentId()));
        model.addAttribute("room", roomService.findById(appointment.getRoomId()));
        model.addAttribute("assignedDoctors", assignedDoctors);
        model.addAttribute("assignedNurses", assignedNurses);
        return "appointment/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") String id, Model model) {
        Appointment appointment = appointmentService.findById(id);
        if (appointment == null) return "redirect:/appointment";
        model.addAttribute("appointment", appointment);
        loadFormLists(model);
        return "appointment/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateAppointment(@PathVariable("id") String id,
                                    @Valid @ModelAttribute("appointment") Appointment newAppointment,
                                    BindingResult bindingResult, Model model) {
        newAppointment.setId(id);
        if (bindingResult.hasErrors()) {
            loadFormLists(model);
            return "appointment/edit";
        }
        try {
            Appointment oldAppointment = appointmentService.findById(id);
            if (oldAppointment == null) {
                bindingResult.reject("businessError", "Programarea nu a fost gasita.");
                loadFormLists(model);
                return "appointment/edit";
            }
            appointmentService.update(oldAppointment, newAppointment);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("businessError", e.getMessage());
            loadFormLists(model);
            return "appointment/edit";
        }
        return "redirect:/appointment";
    }

    @PostMapping("/{id}/delete")
    public String deleteAppointment(@PathVariable("id") String id) {
        appointmentService.deleteById(id);
        return "redirect:/appointment";
    }
}
