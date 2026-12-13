package org.example.hospital.controller;

import jakarta.validation.Valid;
import org.example.hospital.model.Room;
import org.example.hospital.service.AppointmentService;
import org.example.hospital.service.DepartmentService;
import org.example.hospital.service.RoomService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/room")
public class RoomController {

    private final RoomService roomService;
    private final DepartmentService departmentService;
    private final AppointmentService appointmentService;

    public RoomController(RoomService roomService, DepartmentService departmentService, AppointmentService appointmentService) {
        this.roomService = roomService;
        this.departmentService = departmentService;
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String number,
                       @RequestParam(required = false) String departmentId,
                       @RequestParam(required = false) Room.RoomStatus status,
                       @RequestParam(required = false) Integer minCapacity,
                       @RequestParam(defaultValue = "id") String sortBy,
                       @RequestParam(defaultValue = "asc") String sortDir,
                       Model model) {
        model.addAttribute("rooms", roomService.findFilteredAndSorted(number, departmentId, status, minCapacity, sortBy, sortDir));
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("statuses", Room.RoomStatus.values());
        model.addAttribute("number", number);
        model.addAttribute("departmentId", departmentId);
        model.addAttribute("status", status);
        model.addAttribute("minCapacity", minCapacity);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "room/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("room", new Room());
        model.addAttribute("departments", departmentService.findAll());
        return "room/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("room") Room room,
                         BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentService.findAll());
            return "room/form";
        }
        try {
            roomService.save(room);
            redirectAttributes.addFlashAttribute("successMessage", "Camera " + room.getId() + " a fost adaugata.");
            return "redirect:/room";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("businessError", ex.getMessage());
            model.addAttribute("departments", departmentService.findAll());
            return "room/form";
        }
    }

    @GetMapping("/{id}")
    public String details(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Room room = roomService.findById(id);
        if (room == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Camera " + id + " nu a fost gasita.");
            return "redirect:/room";
        }
        model.addAttribute("room", room);
        model.addAttribute("department", departmentService.findById(room.getDepartmentId()));
        model.addAttribute("appointments", appointmentService.findByRoomId(id));
        return "room/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Room room = roomService.findById(id);
        if (room == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Camera " + id + " nu a fost gasita.");
            return "redirect:/room";
        }
        model.addAttribute("room", room);
        model.addAttribute("departments", departmentService.findAll());
        return "room/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable String id,
                         @Valid @ModelAttribute("room") Room room,
                         BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        room.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentService.findAll());
            return "room/edit";
        }
        try {
            roomService.update(room);
            redirectAttributes.addFlashAttribute("successMessage", "Camera " + id + " a fost actualizata.");
            return "redirect:/room";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("businessError", ex.getMessage());
            model.addAttribute("departments", departmentService.findAll());
            return "room/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirectAttributes) {
        roomService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Camera " + id + " si programarile asociate au fost sterse.");
        return "redirect:/room";
    }
}