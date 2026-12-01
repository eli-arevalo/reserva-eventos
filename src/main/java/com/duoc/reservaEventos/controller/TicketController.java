
package com.duoc.reservaEventos.controller;

import com.duoc.reservaEventos.dto.TicketRegistroDTO;
import com.duoc.reservaEventos.dto.TicketRespuestaDTO;
import com.duoc.reservaEventos.service.TicketService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<TicketRespuestaDTO> generarTicket(
            @Valid @RequestBody TicketRegistroDTO ticketRegistroDTO) {

        TicketRespuestaDTO nuevoTicket =
                ticketService.generarTicket(ticketRegistroDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoTicket);
    }

    @GetMapping
    public ResponseEntity<List<TicketRespuestaDTO>> listarTickets() {

        return ResponseEntity.ok(ticketService.listarTickets());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketRespuestaDTO> obtenerTicketPorId(
            @PathVariable Long id) {

        Optional<TicketRespuestaDTO> ticket =
                ticketService.obtenerTicketPorId(id);

        if (ticket.isPresent()) {
            return ResponseEntity.ok(ticket.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarTicket(@PathVariable Long id) {

        ticketService.eliminarTicket(id);

        return ResponseEntity.noContent().build();
    }
}
