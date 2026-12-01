package com.duoc.reservaEventos.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.duoc.reservaEventos.entity.Ticket;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByReserva_Usuario_IdUsuario(Long idUsuario);

    List<Ticket> findByReserva_Evento_IdEvento(Long idEvento);
}
