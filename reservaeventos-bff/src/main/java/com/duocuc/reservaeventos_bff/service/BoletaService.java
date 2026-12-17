package com.duocuc.reservaeventos_bff.service;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service 
public interface BoletaService {
 
    ResponseEntity<String> enviarBoleta(Long idReserva, String token);
    ResponseEntity<String> recibirBoleta(String token);
}
