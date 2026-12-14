package com.duoc.reservaEventos.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.net.http.HttpResponse;

import org.springframework.http.ResponseEntity;
import com.duoc.reservaEventos.service.ConsumidorService;

//en esta clase vamos a recibir la peticion para consumir una boleta
@RestController
@RequestMapping("/api/reservas")
public class ConsumidorController {

    private final ConsumidorService consumidorService;

    public ConsumidorController(ConsumidorService consumidorService) {
        this.consumidorService = consumidorService;
    }

    @PostMapping("/recibir-boleta")
    public ResponseEntity<String> recibirPdf(){

        //comprobamos si se procesó bien el pdf
        boolean procesado = consumidorService.recibirPdf();
        
        if (procesado) {
            return ResponseEntity.ok("PDF recibido de RabbitMQ correctamente ₍ᐢ. .ᐢ₎ ₊˚⊹♡");
        }
        return ResponseEntity.noContent().build();
    }
}