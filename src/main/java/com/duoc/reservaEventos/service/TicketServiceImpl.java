package com.duoc.reservaEventos.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.duoc.reservaEventos.repository.TicketRepository;
import com.duoc.reservaEventos.dto.TicketRegistroDTO;
import com.duoc.reservaEventos.dto.TicketRespuestaDTO;
import com.duoc.reservaEventos.entity.Reserva;
import com.duoc.reservaEventos.entity.Ticket;
import com.duoc.reservaEventos.repository.ReservaRepository;

import java.util.List;
import java.util.Optional;

@Service 
public class TicketServiceImpl implements TicketService{

    private final ReservaRepository reservaRepository;
    private final TicketRepository ticketRepository;

    public TicketServiceImpl(TicketRepository ticketRepository, ReservaRepository reservaRepository){
        this.ticketRepository = ticketRepository;
        this.reservaRepository = reservaRepository;
    }

    @Override//generamos y guardamos el ticket
    public TicketRespuestaDTO generarTicket(TicketRegistroDTO ticketRegistroDTO){
        
        //primero buscamos la reserva
        Reserva reserva = reservaRepository.findById(ticketRegistroDTO.getIdReserva())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Reserva no encontrada :C"
            ));

        //creamos el ticket y lo asociamos con la reserva 
        Ticket ticket = new Ticket();
        ticket.setReserva(reserva);

        //guardamos el ticket en la bd oracle
        Ticket ticketGuardado =ticketRepository.save(ticket);

        //construimos y devolvemos respuesta
        return new TicketRespuestaDTO(
            ticketGuardado.getIdTicket(),
            ticketGuardado.getReserva().getIdReserva(),
            ticketGuardado.getClaveS3()
        );
    }

    @Override 
    public List<TicketRespuestaDTO> listarTickets(){

        List<Ticket> tickets = ticketRepository.findAll();

        return tickets.stream()
            .map(ticket -> new TicketRespuestaDTO(
                ticket.getIdTicket(),
                ticket.getReserva().getIdReserva(),
                ticket.getClaveS3()
            ))
            .toList();
    }

    @Override 
    public Optional<TicketRespuestaDTO> obtenerTicketPorId(Long id){
        
        return ticketRepository.findById(id)
            .map( ticket -> new TicketRespuestaDTO(
                ticket.getIdTicket(),
                ticket.getReserva().getIdReserva(),
                ticket.getClaveS3()
            ));
    }
    @Override
    public void eliminarTicket(Long id) {

        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Ticket no encontrado :C"
            ));

        ticketRepository.delete(ticket);
    }
}
