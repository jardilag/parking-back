package com.back.parking.DTO;

public class EntradaRequest {
    public String placa;
    public String tipoVehiculo; // requerido si la placa NO existe
    public Long idEmpleado;
}