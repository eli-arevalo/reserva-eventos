package com.duoc.reservaEventos.service;

import org.springframework.stereotype.Service;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.nio.charset.StandardCharsets;

import org.springframework.amqp.core.Message;

import com.duoc.reservaEventos.repository.ResumenCompraRepository;
import com.duoc.reservaEventos.entity.ResumenCompra;

@Service 
public class ConsumidorService {

    private final RabbitTemplate rabbitMQTemplate;
    private final ResumenCompraRepository resumenCompraRepository;

    public ConsumidorService(RabbitTemplate rabbitMQTemplate, ResumenCompraRepository resumenCompraRepository) {
        this.rabbitMQTemplate = rabbitMQTemplate;
        this.resumenCompraRepository = resumenCompraRepository;
    }

    public void recibirPdf() {
        
        Message mensaje = rabbitMQTemplate.receive("cola-resumen-compra-eventos");

        if (mensaje == null) {
            throw new IllegalStateException("No se recibió ningún mensaje de la cola de RabbitMQ :(");
        }

        byte[] pdf = mensaje.getBody();

        //comprobamos si hay almenos 5 bytes  y luego los c onvertimos en string y vemos si coinciden con la cabecera esperada que es %PDF-
        if (pdf.length < 5 || ! new String(pdf, 0, 5, StandardCharsets.US_ASCII).equals("%PDF-")){
            throw new IllegalArgumentException("El mensaje recibido no es un PDF válido :(");
        }

        ResumenCompra resumenCompra = new ResumenCompra();
        resumenCompra.setPdf(pdf);

        resumenCompraRepository.save(resumenCompra);
    }
}