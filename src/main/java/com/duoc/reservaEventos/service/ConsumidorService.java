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
    private final ProductorService productorService;

    public ConsumidorService(RabbitTemplate rabbitMQTemplate, ResumenCompraRepository resumenCompraRepository, ProductorService productorService) {
        this.rabbitMQTemplate = rabbitMQTemplate;
        this.resumenCompraRepository = resumenCompraRepository;
        this.productorService = productorService;
    }

    public boolean recibirPdf() {
        
        Message mensaje = rabbitMQTemplate.receive("cola-resumen-compra-eventos");

        if (mensaje == null) {
            return false;
        }

        byte[] pdf = mensaje.getBody();

        try {
            //comprobamos si hay almenos 5 bytes  y luego los c onvertimos en string y vemos si coinciden con la cabecera esperada que es %PDF-
            if (pdf.length < 5 || ! new String(pdf, 0, 5, StandardCharsets.US_ASCII).equals("%PDF-")){
                throw new IllegalArgumentException("El mensaje recibido no es un PDF válido :(");
            }

            ResumenCompra resumenCompra = new ResumenCompra();
            resumenCompra.setPdf(pdf);

            resumenCompraRepository.save(resumenCompra);
            return true;
            
        } catch (RuntimeException e) {
            //enviamos ls bytes originales a la cola de errores
            productorService.enviarPdfError(pdf);

            //propagamos la excepcion para informar el fallo
            throw e;
        }
    }
}