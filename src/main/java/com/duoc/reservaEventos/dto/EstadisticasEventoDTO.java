
package com.duoc.reservaEventos.dto;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EstadisticasEventoDTO {

    private Long idEvento;
    private String nombreEvento;
    private Long totalReservas;
    private Long entradasReservadas;
    private BigDecimal montoTotalReservas;

}
