package com.sistema.taller.demo.service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sistema.taller.demo.model.CuentaPorCobrar;
import com.sistema.taller.demo.repository.CuentaPorCobrarRepository;

@Service
public class CuentaPorCobrarService {

    @Autowired
    private CuentaPorCobrarRepository cuentaPorCobrarRepository;

    public List<Map<String, Object>> obtenerAlertasPagosPendientes() {
        return cuentaPorCobrarRepository.findAlertasPagosPendientes();
    }
    public List<CuentaPorCobrar> obtenerTodos(){
        return cuentaPorCobrarRepository.findAll();
    }
    public CuentaPorCobrar guardar(CuentaPorCobrar cuenta) {
        return cuentaPorCobrarRepository.save(cuenta);
    }

    public void eliminar(Integer id) {
        cuentaPorCobrarRepository.deleteById(id);
    }
    public List<CuentaPorCobrar> obtenerPendientesOParciales() {
        return cuentaPorCobrarRepository.findByEstadoIn(Arrays.asList("Pendiente", "Parcial"));
    }

    public CuentaPorCobrar obtenerPorId(Integer id){
        return cuentaPorCobrarRepository.findById(id).orElse(null);
    }

    
}