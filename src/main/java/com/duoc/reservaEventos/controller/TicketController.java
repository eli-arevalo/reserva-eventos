
package com.duoc.reservaEventos.controller;

import com.duoc.reservaEventos.dto.TicketRegistroDTO;
import com.duoc.reservaEventos.dto.TicketRespuestaDTO;
import com.duoc.reservaEventos.dto.ActualizarDetalleTicketDTO;
import com.duoc.reservaEventos.service.TicketService;

import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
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

    @GetMapping("/usuario/{idUsuario}/descargar")
    public ResponseEntity<byte[]> descargarTicketsPorUsuario(
            @PathVariable Long idUsuario) throws IOException {

        byte[] zip = ticketService.descargarTicketsPorUsuario(idUsuario);

        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType("application/zip"))
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"tickets-usuario-" + idUsuario + ".zip\""
            )
            .body(zip);
    }

    @GetMapping("/evento/{idEvento}/descargar")
    public ResponseEntity<byte[]> descargarTicketsPorEvento(
            @PathVariable Long idEvento) throws IOException {

        byte[] zip = ticketService.descargarTicketsPorEvento(idEvento);

        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType("application/zip"))
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"tickets-evento-" + idEvento + ".zip\""
            )
            .body(zip);
        }

        @PostMapping("/{id}/s3")
        public ResponseEntity<String> subirTicketS3(
                @PathVariable Long id) throws IOException {

            ticketService.subirTicketS3(id);

            return ResponseEntity.ok(
                "Ticket subido correctamente a S3"
            );
        }


    @PutMapping("/{id}")
    public ResponseEntity<TicketRespuestaDTO> actualizarDetalleTicket(
        @PathVariable Long id,
        @Valid @RequestBody ActualizarDetalleTicketDTO dto) {

        TicketRespuestaDTO ticketActualizado =
            ticketService.actualizarDetalleTicket(id, dto.getDetalle());

        return ResponseEntity.ok(ticketActualizado);
        }

    }