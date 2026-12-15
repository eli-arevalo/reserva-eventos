package com.duoc.reservaEventos.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.duoc.reservaEventos.repository.TicketRepository;
import com.duoc.reservaEventos.dto.TicketRegistroDTO;
import com.duoc.reservaEventos.dto.TicketRespuestaDTO;
import com.duoc.reservaEventos.entity.Reserva;
import com.duoc.reservaEventos.entity.Ticket;
import com.duoc.reservaEventos.repository.ReservaRepository;

import java.util.List;
import java.util.Optional;

import com.duoc.reservaEventos.pdf.TicketPdfService;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.springframework.transaction.annotation.Transactional;

@Service 
public class TicketServiceImpl implements TicketService{

    private final ReservaRepository reservaRepository;
    private final TicketRepository ticketRepository;
    private final TicketPdfService ticketPdfService;
    private final S3Service s3Service;
    private final ProductorService productorService;

    public TicketServiceImpl(
            TicketRepository ticketRepository,
            ReservaRepository reservaRepository,
            TicketPdfService ticketPdfService,
            S3Service s3Service,
            ProductorService productorService) {

        this.ticketRepository = ticketRepository;
        this.reservaRepository = reservaRepository;
        this.ticketPdfService = ticketPdfService;
        this.s3Service = s3Service;
        this.productorService = productorService;
    }

    @Override//generamos y guardamos el ticket
    @Transactional
    public TicketRespuestaDTO generarTicket(TicketRegistroDTO ticketRegistroDTO){
        
        //primero buscamos la reserva
        Reserva reserva = reservaRepository.findById(ticketRegistroDTO.getIdReserva())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Reserva no encontrada :C"
            ));

        //creamos el ticket y lo asociamos con la reserva 
        Ticket ticket = new Ticket();
        ticket.setReserva(reserva);

        //guardamos el ticket en la bd oracle
        Ticket ticketGuardado =ticketRepository.save(ticket);

        //generamos el PDF del ticket
        byte[] pdf;

        try {
            pdf = ticketPdfService.generarPdf(reserva);
        } catch (IOException e) {
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error al generar el PDF del ticket",
                e
            );
        }

        //subimos el PDF a S3 y lo enviamos a RabbitMQ
        try {

            String claveS3 = s3Service.subirTicketPdf(
                ticketGuardado.getIdTicket(), pdf
            );

            //guardamos la clave del archivo en Oracle
            ticketGuardado.setClaveS3(claveS3);
            ticketRepository.save(ticketGuardado);

            //enviamos el PDF a la cola principal
            productorService.enviarPdf(pdf);

        } catch (RuntimeException e) {

            //intentamos enviar el PDF a la cola de errores
            try {
                productorService.enviarPdfError(pdf);
            } catch (RuntimeException errorCola) {
                e.addSuppressed(errorCola);
            }

            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error al procesar el ticket",
                e
            );
        }

        //construimos y devolvemos respuesta
        return new TicketRespuestaDTO(
            ticketGuardado.getIdTicket(),
            ticketGuardado.getReserva().getIdReserva(),
            ticketGuardado.getClaveS3(),
            ticketGuardado.getDetalle()
        );
    }

    @Override 
    public List<TicketRespuestaDTO> listarTickets(){

        List<Ticket> tickets = ticketRepository.findAll();

        return tickets.stream()
            .map(ticket -> new TicketRespuestaDTO(
                ticket.getIdTicket(),
                ticket.getReserva().getIdReserva(),
                ticket.getClaveS3(),
                ticket.getDetalle()
            ))
            .toList();
    }

    @Override 
    public Optional<TicketRespuestaDTO> obtenerTicketPorId(Long id){
        
        return ticketRepository.findById(id)
            .map( ticket -> new TicketRespuestaDTO(
                ticket.getIdTicket(),
                ticket.getReserva().getIdReserva(),
                ticket.getClaveS3(),
                ticket.getDetalle()
            ));
    }
    @Override
    public void eliminarTicket(Long id) {

        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Ticket no encontrado :C"
            ));

        ticketRepository.delete(ticket);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] descargarTicketsPorUsuario(Long idUsuario) throws IOException {

        List<Ticket> tickets =
            ticketRepository.findByReserva_Usuario_IdUsuario(idUsuario);

        return generarZipTickets(tickets);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] descargarTicketsPorEvento(Long idEvento) throws IOException {

        List<Ticket> tickets =
            ticketRepository.findByReserva_Evento_IdEvento(idEvento);

        return generarZipTickets(tickets);
    }

    //metodo auxiliar para reunir los pdf en un archivo zip
    private byte[] generarZipTickets(List<Ticket> tickets) throws IOException {

        if (tickets.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No se encontraron tickets"
            );
        }

        ByteArrayOutputStream salida = new ByteArrayOutputStream();

        try (ZipOutputStream zip = new ZipOutputStream(salida)) {

            for (Ticket ticket : tickets) {

                //generamos el pdf usando la reserva asociada
                byte[] pdf = ticketPdfService.generarPdf(ticket.getReserva());

                //agregamos cada pdf al zip
                ZipEntry archivo = new ZipEntry(
                    "ticket-" + ticket.getIdTicket() + ".pdf"
                );

                zip.putNextEntry(archivo);
                zip.write(pdf);
                zip.closeEntry();
            }
        }

        return salida.toByteArray();
    }

    @Override
    @Transactional
    public void subirTicketS3(Long idTicket) throws IOException {

        //bscamos el ticket en Oracle
        Ticket ticket = ticketRepository.findById(idTicket)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Ticket no encontrado :C"
            ));

        //generamos el pdf desde su reserva
        byte[] pdf = ticketPdfService.generarPdf(ticket.getReserva());

        //subimos el pdf a s3 y recuperamos su clave
        String claveS3 = s3Service.subirTicketPdf(idTicket, pdf);

        //asociamos la clave s3 con nuestro ticket
        ticket.setClaveS3(claveS3);

        //actualizams el registro en oracle
        ticketRepository.save(ticket);
    }

    @Override
    @Transactional
    public TicketRespuestaDTO actualizarDetalleTicket(Long id, String detalle) {

        //buscamos el ticket en orace
        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Ticket no encontrado :C"
            ));

        ticket.setDetalle(detalle);

        Ticket ticketActualizado = ticketRepository.save(ticket);

        //deevolvemos los datos actualizados
        return new TicketRespuestaDTO(
            ticketActualizado.getIdTicket(),
            ticketActualizado.getReserva().getIdReserva(),
            ticketActualizado.getClaveS3(),
            ticketActualizado.getDetalle()
        );
    }

}
