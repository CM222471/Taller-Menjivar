package com.sistema.taller.demo.repository;

import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.sistema.taller.demo.model.CuentaPorCobrar;

@Repository
public interface CuentaPorCobrarRepository extends JpaRepository<CuentaPorCobrar, Integer> {
    @Query(value = "SELECT * FROM VW_ALERTAS_PAGOS_PENDIENTES", nativeQuery = true)
    List<Map<String, Object>> findAlertasPagosPendientes();
    List<CuentaPorCobrar> findByEstadoIn(List<String> estados);
}

