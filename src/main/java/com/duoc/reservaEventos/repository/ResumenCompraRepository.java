package com.duoc.reservaEventos.repository;
import com.duoc.reservaEventos.entity.ResumenCompra;
import org.springframework.data.jpa.repository.JpaRepository;

//gracias a esta clase podremos guardar nuestros objetos resumenCompra que contienen los pdf recibidoos
public interface ResumenCompraRepository extends JpaRepository<ResumenCompra, Long> {
}