package com.back.parking.service;

import com.back.parking.DTO.EntradaRequest;
import com.back.parking.DTO.MovimientoResponse;
import com.back.parking.DTO.SalidaRequest;
import com.back.parking.model.Auto;
import com.back.parking.model.MovimientoParqueadero;
import com.back.parking.repository.AutoRepository;
import com.back.parking.repository.MovimientoParqueaderoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
public class ParqueaderoService {

    private final AutoRepository autoRepository;
    private final MovimientoParqueaderoRepository movRepository;

    public ParqueaderoService(AutoRepository autoRepository,
                              MovimientoParqueaderoRepository movRepository) {
        this.autoRepository = autoRepository;
        this.movRepository = movRepository;
    }

    private String normalizarPlaca(String placa) {
        if (placa == null) return null;
        return placa.trim().toUpperCase();
    }

    @Transactional
    public MovimientoResponse entrada(EntradaRequest req) {
        String placa = normalizarPlaca(req.placa);
        if (placa == null || placa.length() < 5) throw new IllegalArgumentException("Placa inválida.");
        if (req.idEmpleado == null) throw new IllegalArgumentException("idEmpleado es requerido.");

        Auto auto = autoRepository.findByPlaca(placa).orElse(null);

        if (auto == null) {
            if (req.tipoVehiculo == null || req.tipoVehiculo.isBlank()) {
                throw new IllegalArgumentException("tipoVehiculo es requerido para crear un auto nuevo.");
            }
            auto = new Auto();
            auto.setPlaca(placa);
            auto.setTipoVehiculo(req.tipoVehiculo.trim().toUpperCase());
            auto.setInparking(false);
        }

        if (auto.isInparking()) {
            throw new IllegalStateException("El vehículo ya está registrado como DENTRO del parqueadero.");
        }

        movRepository
                .findFirstByAuto_IdAutoAndHoraSalidaIsNull(auto.getIdAuto())
                .ifPresent(m -> {
                    throw new IllegalStateException(
                            "Ya existe un movimiento abierto para ese vehículo (entrada sin salida)."
                    );
                });

        auto.setInparking(true);
        autoRepository.save(auto);

        MovimientoParqueadero mov = new MovimientoParqueadero();
        mov.setAuto(auto);
        mov.setIdEmpleado(req.idEmpleado);
        mov.setHoraEntrada(OffsetDateTime.now());
        mov.setHoraSalida(null);
        mov = movRepository.save(mov);

        return new MovimientoResponse(mov.getIdMovimiento(), placa, true, mov.getHoraEntrada(), null);
    }

    @Transactional
    public MovimientoResponse salida(SalidaRequest req) {
        String placa = normalizarPlaca(req.placa);
        if (placa == null || placa.length() < 5) throw new IllegalArgumentException("Placa inválida.");
        if (req.idEmpleado == null) throw new IllegalArgumentException("idEmpleado es requerido.");

        Auto auto = autoRepository.findByPlaca(placa)
                .orElseThrow(() -> new IllegalStateException("La placa no existe en auto. No se puede registrar salida."));

        if (!auto.isInparking()) {
            throw new IllegalStateException("El vehículo NO está dentro del parqueadero.");
        }

        MovimientoParqueadero mov = movRepository
                .findFirstByAuto_IdAutoAndHoraSalidaIsNull(auto.getIdAuto())
                .orElseThrow(() -> new IllegalStateException(
                        "No existe un movimiento abierto (entrada sin salida)."
                ));
        mov.setHoraSalida(OffsetDateTime.now());
        movRepository.save(mov);

        auto.setInparking(false);
        autoRepository.save(auto);

        return new MovimientoResponse(mov.getIdMovimiento(), placa, false, mov.getHoraEntrada(), mov.getHoraSalida());
    }
}
