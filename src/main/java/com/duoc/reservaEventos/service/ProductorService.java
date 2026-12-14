package com.duoc.reservaEventos.service;

import org.springframework.stereotype.Service;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

//la responsabilidad de esta clase es enviar mensajes a rabbitmq
@Service 
public class ProductorService {

    private final RabbitTemplate rabbitMQTemplate;

    public ProductorService(RabbitTemplate rabbitMQTemplate) {
        this.rabbitMQTemplate = rabbitMQTemplate;
    }

    public void enviarPdf(byte[] pdf) {//recibimos el pdf como un arreglo de bytes y lo enviamos al exchange
        rabbitMQTemplate.convertAndSend("exchange.resumenes-compra", "resumen.compra", pdf);
    }

    public void enviarPdfError(byte[] pdf) {
        rabbitMQTemplate.convertAndSend("exchange.resumenes-compra", "resumen.compra.error", pdf);
    }
}