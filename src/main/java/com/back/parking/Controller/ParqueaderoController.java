package com.back.parking.Controller;

import com.back.parking.DTO.EntradaRequest;
import com.back.parking.DTO.MovimientoResponse;
import com.back.parking.DTO.SalidaRequest;
import com.back.parking.service.ParqueaderoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/parqueadero")
public class ParqueaderoController {

    private final ParqueaderoService service;

    public ParqueaderoController(ParqueaderoService service) {
        this.service = service;
    }

    @PostMapping("/entrada")
    public ResponseEntity<MovimientoResponse> entrada(@RequestBody EntradaRequest req) {
        return ResponseEntity.ok(service.entrada(req));
    }

    @PostMapping("/salida")
    public ResponseEntity<MovimientoResponse> salida(@RequestBody SalidaRequest req) {
        return ResponseEntity.ok(service.salida(req));
    }
}
