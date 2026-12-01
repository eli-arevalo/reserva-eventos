package com.duoc.reservaEventos.service;

import com.duoc.reservaEventos.dto.TicketRegistroDTO;
import com.duoc.reservaEventos.dto.TicketRespuestaDTO;
import java.util.Optional;
import java.io.IOException;
import java.util.List;

public interface TicketService {
    TicketRespuestaDTO generarTicket(TicketRegistroDTO ticketRegistroDTO);
    List<TicketRespuestaDTO> listarTickets();
    Optional<TicketRespuestaDTO> obtenerTicketPorId(Long id);
    void eliminarTicket(Long id);
    byte[] descargarTicketsPorUsuario(Long idUsuario) throws IOException;
    byte[] descargarTicketsPorEvento(Long idEvento) throws IOException;
    void subirTicketS3(Long idTicket) throws IOException;
    TicketRespuestaDTO actualizarDetalleTicket(Long id, String detalle);
}
