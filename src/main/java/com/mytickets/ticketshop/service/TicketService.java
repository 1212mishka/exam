package com.mytickets.ticketshop.service;

import com.mytickets.ticketshop.model.Ticket;
import com.mytickets.ticketshop.model.User;
import com.mytickets.ticketshop.repository.TicketRepository;
import com.mytickets.ticketshop.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;


@Service
public class TicketService {

    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    public TicketService(UserRepository userRepository, TicketRepository ticketRepository) {
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
    }

    public List<Ticket> getAvailableTickets(User user) {
        // Просто все билеты из базы
        List<Ticket> allTickets = ticketRepository.findAll();

        List<Ticket> availableTickets = new ArrayList<>();
        for (Ticket t : allTickets) {

            if(t.getOwner()==null) {
                availableTickets.add(t);
            }
        }

        return availableTickets;
    }
    public List<Ticket> searchAvailableTickets(User user, String query) {
        List<Ticket> allAvailable = getAvailableTickets(user);
        List<Ticket> result = new ArrayList<>();
        String lowerQuery = query.toLowerCase();

        for (Ticket ticket : allAvailable) {
            if (ticket.getDescription().toLowerCase().contains(lowerQuery)) {
                result.add(ticket);
            }
        }

        return result;
    }


    @Transactional
    public void buyTicket(User user, Long ticketId) {
        Ticket ticketToBuy = ticketRepository.findByIdWithLock(ticketId).orElseThrow(() -> new RuntimeException("Тикет не найден"));

        if (ticketToBuy.getQuantity() > 0) {
            ticketToBuy.setQuantity(ticketToBuy.getQuantity() - 1);
            ticketRepository.save(ticketToBuy);

            Ticket newUserTicket = new Ticket();
            newUserTicket.setOwner(user);

            newUserTicket.setCategory(ticketToBuy.getCategory());
            newUserTicket.setDescription(ticketToBuy.getDescription());
            newUserTicket.setPrice(ticketToBuy.getPrice());
            newUserTicket.setPhotoUrl(ticketToBuy.getPhotoUrl());

            newUserTicket.setQuantity(1);

            user.addTicket(newUserTicket); // привяжет владельца
        }

        userRepository.save(user);

    }


    @Transactional
    public void deleteTicket(User user, Long userTicketId) {
        Ticket ticketToDelete = null;
        for (Ticket t : user.getTickets()) {
            if (t.getId().equals(userTicketId)) {
                ticketToDelete = t;
                break;
            }
        }

        if (ticketToDelete == null) {
            throw new RuntimeException("Билет пользователя не найден");
        }
        int num=0;
        Ticket ticket1 = ticketRepository.findByIdWithLock(ticketToDelete.getId()).orElseThrow(() -> new RuntimeException("Тикет не найден"));
        ticket1.setQuantity(ticket1.getQuantity()+1);
        ticketRepository.save(ticket1);
        user.removeTicket(ticketToDelete);

        userRepository.save(user);
    }
}