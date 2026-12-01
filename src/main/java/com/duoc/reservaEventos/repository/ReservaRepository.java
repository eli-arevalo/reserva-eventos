package com.duoc.reservaEventos.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;

import com.duoc.reservaEventos.entity.Reserva;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    
    //suma las entradas reservadas para un evento
    @Query (
        "SELECT COALESCE(SUM(r.cantidadSolicitada), 0) " + //sumamos las entradas reservadas y si no hay aun devuelve 0
        "FROM Reserva r " + //aca consultamos la entidad reserva
        "WHERE r.evento.idEvento = :idEvento" //filtramos por el id del evento
    ) 
    Long sumarEntradasReservadas(@Param ("idEvento") Long idEvento);

    //cuenta cuantas reservcas tiene un evento
    long countByEvento_IdEvento(Long idEvento);

    //suma los montos de las reservas de un evento
    @Query(
    "SELECT COALESCE(SUM(r.precioTotal), 0) " +
    "FROM Reserva r " +
    "WHERE r.evento.idEvento = :idEvento"
    )
    BigDecimal sumarMontoReservas(@Param("idEvento") Long idEvento);
}
