package com.back.parking.DTO;

import java.time.OffsetDateTime;

public class MovimientoResponse {
    public Long idMovimiento;
    public String placa;
    public boolean inparking;
    public OffsetDateTime horaEntrada;
    public OffsetDateTime horaSalida;

    public MovimientoResponse(Long idMovimiento, String placa, boolean inparking,
                              OffsetDateTime horaEntrada, OffsetDateTime horaSalida) {
        this.idMovimiento = idMovimiento;
        this.placa = placa;
        this.inparking = inparking;
        this.horaEntrada = horaEntrada;
        this.horaSalida = horaSalida;
    }
}
