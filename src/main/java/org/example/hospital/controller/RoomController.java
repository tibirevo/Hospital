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

@Controller
@RequestMapping("/room")
public class RoomController {
    private final RoomService roomService;
    private final DepartmentService departmentService;
    private final AppointmentService appointmentService;

    public RoomController(RoomService roomService,
                          DepartmentService departmentService,
                          AppointmentService appointmentService) {
        this.roomService = roomService;
        this.departmentService = departmentService;
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public String listRooms(Model model) {
        model.addAttribute("rooms", roomService.findAll());
        return "room/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("room", new Room());
        model.addAttribute("departments", departmentService.findAll());
        return "room/form";
    }

    @PostMapping
    public String createRoom(@Valid @ModelAttribute("room") Room room,
                             BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentService.findAll());
            return "room/form";
        }
        try {
            roomService.save(room);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("businessError", e.getMessage());
            model.addAttribute("departments", departmentService.findAll());
            return "room/form";
        }
        return "redirect:/room";
    }

    @GetMapping("/{id}")
    public String showDetails(@PathVariable("id") String id, Model model) {
        Room room = roomService.findById(id);
        if (room == null) return "redirect:/room";
        model.addAttribute("room", room);
        model.addAttribute("department", departmentService.findById(room.getDepartmentId()));
        model.addAttribute("appointments", appointmentService.findByRoomId(id));
        return "room/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") String id, Model model) {
        Room room = roomService.findById(id);
        if (room == null) return "redirect:/room";
        model.addAttribute("room", room);
        model.addAttribute("departments", departmentService.findAll());
        return "room/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateRoom(@PathVariable("id") String id,
                             @Valid @ModelAttribute("room") Room newRoom,
                             BindingResult bindingResult, Model model) {
        newRoom.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentService.findAll());
            return "room/edit";
        }
        try {
            Room oldRoom = roomService.findById(id);
            if (oldRoom == null) {
                bindingResult.reject("businessError", "Camera nu a fost gasita.");
                model.addAttribute("departments", departmentService.findAll());
                return "room/edit";
            }
            roomService.update(oldRoom, newRoom);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("businessError", e.getMessage());
            model.addAttribute("departments", departmentService.findAll());
            return "room/edit";
        }
        return "redirect:/room";
    }

    @PostMapping("/{id}/delete")
    public String deleteRoom(@PathVariable("id") String id) {
        roomService.deleteById(id);
        return "redirect:/room";
    }
}
