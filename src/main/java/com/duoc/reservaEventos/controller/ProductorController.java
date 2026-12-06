package com.duoc.reservaEventos.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.ResponseEntity;
import java.io.IOException;

import com.duoc.reservaEventos.service.ProductorService;
import com.duoc.reservaEventos.service.ReservaService;

@RestController
@RequestMapping("/api/reservas")
public class ProductorController {

    private final ProductorService productorService;
    private final ReservaService reservaService;

    public ProductorController(ProductorService productorService, ReservaService reservaService) {
        this.productorService = productorService;//envia el pdf generado 
        this.reservaService = reservaService;//genera el pdf
    }

    @PostMapping("/{id}/enviar-boleta")
    public ResponseEntity<String> enviarPdf(@PathVariable Long id) throws IOException {
      
        //generamos el pdf de la boleta de la reserva
        byte[] pdf = reservaService.generarPdf(id);

        //enviamos el pdf a la cola de RabbitMQ
        productorService.enviarPdf(pdf);

        return ResponseEntity.ok("PDF enviado a RabbitMQ correctamente ₊ ⊹₍ᐢᐢ₎ ᰔᩚ");
    }
}