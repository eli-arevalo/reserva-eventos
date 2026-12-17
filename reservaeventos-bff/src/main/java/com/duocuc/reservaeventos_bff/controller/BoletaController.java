package com.duocuc.reservaeventos_bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import com.duocuc.reservaeventos_bff.service.BoletaService;

@RestController 
@RequestMapping("/api/bff/boletas")
public class BoletaController {

    private final BoletaService boletaService;

    public BoletaController(BoletaService boletaService){
        this.boletaService = boletaService;
    }

    @PostMapping("/{id}/enviar")
    public ResponseEntity<String> enviarBoleta( @PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
       
        return boletaService.enviarBoleta(id, jwt.getTokenValue());
    }
    
    @PostMapping("/recibir")
    public ResponseEntity<String> recibirBoleta(@AuthenticationPrincipal Jwt jwt){

        return boletaService.recibirBoleta(jwt.getTokenValue());
    }
}