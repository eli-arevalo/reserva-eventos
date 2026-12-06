package com.duoc.reservaEventos.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.*;

@Entity
@Table(name = "RESUMEN_COMPRA")
@Getter 
@Setter 
@NoArgsConstructor 
public class ResumenCompra {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idResumen;

    @Lob //lob indica a jpa que el atributo representa un objeto grande, al utilizarlo acá con byte nos permite mapear el arch. binario aun BLOB en oracle, o sea almacenamos el contenido binario del pdf
    @Column(name = "PDF", nullable = false)
    private byte[] pdf;
}