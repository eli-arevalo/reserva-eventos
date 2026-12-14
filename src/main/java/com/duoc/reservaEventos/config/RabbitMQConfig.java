package com.duoc.reservaEventos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.beans.factory.annotation.Qualifier;

//esta es una clase de config. que nos permite  declarar nuestros componentes de rabbitmq

@Configuration
public class RabbitMQConfig {

    //declaramos colas, exchange y bindings para el resumen de compra de tickets de eventos
    @Bean
    public Queue colaResumenCompraEventos(){
        return new Queue("cola-resumen-compra-eventos", true); //true para que sea duradera
    }

    @Bean
    public Queue colaResumenCompraErrores(){
        return new Queue("cola-resumen-compra-errores", true);
    }

    @Bean    
    public DirectExchange exchangeResumenesCompra() {
        return new DirectExchange("exchange.resumenes-compra", true , false); //true para que sea duradera, false para que no sea auto-delete
    }

    @Bean
    public Binding bindingResumenesCompra(
        @Qualifier("colaResumenCompraEventos") Queue colaResumenCompraEventos, @Qualifier("exchangeResumenesCompra") DirectExchange exchangeResumenesCompra) {

        return BindingBuilder
            .bind(colaResumenCompraEventos)
            .to(exchangeResumenesCompra)
            .with("resumen.compra"); //routing key
    }

    @Bean
    public Binding bindingResumenesCompraErrores(
        @Qualifier("colaResumenCompraErrores") Queue colaResumenCompraErrores, @Qualifier("exchangeResumenesCompra") DirectExchange exchangeResumenesCompra) {

        return BindingBuilder
            .bind(colaResumenCompraErrores)
            .to(exchangeResumenesCompra)
            .with("resumen.compra.error");
    }
}
