package com.back.parking.repository;

import com.back.parking.model.MovimientoParqueadero;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MovimientoParqueaderoRepository extends JpaRepository<MovimientoParqueadero, Long> {
    Optional<MovimientoParqueadero> findFirstByAuto_IdAutoAndHoraSalidaIsNull(Long idAuto);;
}
