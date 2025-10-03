package com.mytickets.ticketshop.controller;

import com.mytickets.ticketshop.model.Ticket;
import com.mytickets.ticketshop.model.User;
import com.mytickets.ticketshop.repository.UserRepository;
import com.mytickets.ticketshop.service.TicketService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class MainController {

    private final UserRepository userRepository;
    private final TicketService ticketService;

    public MainController(UserRepository userRepository, TicketService ticketService) {
        this.userRepository = userRepository;
        this.ticketService = ticketService;
    }

    @GetMapping("/success")
    public String success(@RequestParam(value = "search", required = false) String search,
                          Model model,
                          @AuthenticationPrincipal UserDetails userDetails) {

        User currentUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        List<Ticket> availableTickets;

        if (search != null && !search.isEmpty()) {
            // поиск по описанию
            availableTickets = ticketService.searchAvailableTickets(currentUser, search);
        } else {
            // Возвращаем все доступные билеты
            availableTickets = ticketService.getAvailableTickets(currentUser);
        }

        List<Ticket> userTickets = currentUser.getTickets();

        model.addAttribute("availableTickets", availableTickets);
        model.addAttribute("userTickets", userTickets);
        model.addAttribute("search", search); // чтобы текст поиска оставался в поле input
        return "success";
    }


    @PostMapping("/buy/{id}")
    public String buyTicket(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        ticketService.buyTicket(currentUser, id);
        return "redirect:/success";
    }

    @PostMapping("/delete/{userTicketId}")
    public String deleteTicket(@PathVariable Long userTicketId, @AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        ticketService.deleteTicket(currentUser, userTicketId);
        return "redirect:/success";
    }
}
