package com.duocuc.reservaeventos_bff.service;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.web.client.RestClient;//restClient nos permiter realizar peticiones http a otra app, en este caso nuestro reservaEventos :D

@Service 
public class BoletaServiceImpl implements BoletaService {

    private final RestClient restClient; //primero declaramos un atributo de tipo RestClient, que despues vamos a usar en los metodos de la clase pa realizar las peticiones http

    public BoletaServiceImpl(@Value("${backend.base-url}") String baseUrl){//aca le indicamos a spring el valor de una variable definida en el aplication properties

        this.restClient = RestClient.builder().baseUrl(baseUrl).build();//iniciamos la construccion y configuracion del cliente http :O
    }

    @Override 
    public ResponseEntity<String> enviarBoleta(Long idReserva, String token){

        return restClient.post()//aca indicamos que queremos hacer un POST

            .uri("/api/reservas/{id}/enviar-boleta", idReserva)//luego indicamos el endpoint al cual le queremos enviar el POST
            .headers(headers -> headers.setBearerAuth(token))//como reserva eventos está protegido >:) le agregamos el token de auth.
            .exchange((request, response) ->  //el exchange ejecuta la peticion http. Y request, response es una expresion lambda que recibe la solicitud http realizada y la respuesta entregada por el backend (tambien http)
                ResponseEntity.status(response.getStatusCode())//obtenemos el codigo http que respondio nuestro reservaEventos
                    .body(response.bodyTo(String.class))// y finalmente convertimos la respuesta a string
            );
    }

    @Override
    public ResponseEntity<String> recibirBoleta(String token){

        return restClient.post()

            .uri("/api/reservas/recibir-boleta")
            .headers(headers -> headers.setBearerAuth(token))
            .exchange((request, response) ->
                ResponseEntity.status(response.getStatusCode())
                    .body(response.bodyTo(String.class))
            );
    }
}