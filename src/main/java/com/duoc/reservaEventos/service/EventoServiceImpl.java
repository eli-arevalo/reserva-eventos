
package com.duoc.reservaEventos.service;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.duoc.reservaEventos.entity.Evento;
import com.duoc.reservaEventos.dto.EstadisticasEventoDTO;

import com.duoc.reservaEventos.repository.EventoRepository;
import com.duoc.reservaEventos.repository.ReservaRepository;

import java.util.Optional;
import java.util.List;
import java.math.BigDecimal;

@Service
public class EventoServiceImpl implements EventoService {

    private final EventoRepository eventoRepository;
    private final ReservaRepository reservaRepository;

    public EventoServiceImpl(
            EventoRepository eventoRepository,
            ReservaRepository reservaRepository) {

        this.eventoRepository = eventoRepository;
        this.reservaRepository = reservaRepository;
    }

    @Override
    public Evento crearEvento(Evento evento) {
        return eventoRepository.save(evento);
    }

    @Override
    public List<Evento> listarEventos() {
        return eventoRepository.findAll();
    }

    @Override
    public Optional<Evento> obtenerEventoPorId(Long id) {
        return eventoRepository.findById(id);
    }

    @Override
    public EstadisticasEventoDTO obtenerEstadisticasEvento(Long idEvento) {

        Evento evento = eventoRepository.findById(idEvento)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Evento no encontrado"
            ));

        long totalReservas =
            reservaRepository.countByEvento_IdEvento(idEvento);

        Long entradasReservadas =
            reservaRepository.sumarEntradasReservadas(idEvento);

        BigDecimal montoTotalReservas =
            reservaRepository.sumarMontoReservas(idEvento);

        return new EstadisticasEventoDTO(
            evento.getIdEvento(),
            evento.getNombreEvento(),
            totalReservas,
            entradasReservadas,
            montoTotalReservas
        );
    }
}
