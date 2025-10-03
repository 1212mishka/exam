package com.mytickets.ticketshop.controller;

import com.mytickets.ticketshop.model.Ticket;
import com.mytickets.ticketshop.repository.TicketRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
@RequestMapping("/admin")
public class AdminTicketController {

    private final TicketRepository ticketRepository;

    public AdminTicketController(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @GetMapping("/tickets")
    public String adminHome(Model model) {
        model.addAttribute("tickets", ticketRepository.findAll());
        return "admin";
    }

    @GetMapping("/tickets/add")
    public String addTicketForm(Model model) {
        model.addAttribute("ticket", new Ticket());
        return "admin-add-ticket";
    }
    @PostMapping("/tickets/add")
    public String addTicketSubmit(@ModelAttribute Ticket ticket,
                                  @RequestParam("file") MultipartFile file) throws IOException {

        if (!file.isEmpty()) {
            String filename = file.getOriginalFilename();
            String uploadDir = "src/main/resources/static/images/";
            Path path = Paths.get(uploadDir + filename);
            Files.createDirectories(path.getParent());
            Files.write(path, file.getBytes());
            ticket.setPhotoUrl("/images/" + filename);
        }

        if (ticket.getQuantity() == null || ticket.getQuantity() < 1) {
            ticket.setQuantity(1); // по умолчанию хотя бы 1
        }

        ticketRepository.save(ticket);
        return "redirect:/admin/tickets";
    }


    @GetMapping("/tickets/edit/{id}")
    public String editTicketForm(@PathVariable Long id, Model model) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid ticket Id:" + id));
        model.addAttribute("ticket", ticket);
        return "admin-edit-ticket";
    }

    @PostMapping("/tickets/edit/{id}")
    public String editTicketSubmit(@PathVariable Long id,
                                   @ModelAttribute Ticket ticket,
                                   @RequestParam("file") MultipartFile file) throws IOException {
        Ticket existingTicket = ticketRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid ticket Id:" + id));

        existingTicket.setCategory(ticket.getCategory());
        existingTicket.setPrice(ticket.getPrice());
        existingTicket.setDescription(ticket.getDescription());

        if (!file.isEmpty()) {
            String filename = file.getOriginalFilename();
            String uploadDir = "src/main/resources/static/images/";
            Path path = Paths.get(uploadDir + filename);
            Files.createDirectories(path.getParent());
            Files.write(path, file.getBytes());
            existingTicket.setPhotoUrl("/images/" + filename);
        }

        if (ticket.getQuantity() == null || ticket.getQuantity() < 1) {
            existingTicket.setQuantity(0); // по умолчанию хотя бы 1
        } else {
            existingTicket.setQuantity(ticket.getQuantity());
        }

        ticketRepository.save(existingTicket);

        return "redirect:/admin/tickets";
    }

    @GetMapping("/tickets/delete/{id}")
    public String deleteTicket(@PathVariable Long id) {
        ticketRepository.deleteById(id);
        return "redirect:/admin/tickets";
    }
}
