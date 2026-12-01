
package com.duoc.reservaEventos.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActualizarDetalleTicketDTO {

    @NotBlank
    private String detalle;
}
