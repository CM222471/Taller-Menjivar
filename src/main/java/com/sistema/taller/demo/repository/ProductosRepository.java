package com.sistema.taller.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.sistema.taller.demo.model.Productos;
@Repository 
public interface ProductosRepository extends JpaRepository<Productos, Integer> {
    
    public List<Productos> findByIdCategoria_IdCategoria(Integer idCategoria);

    @Query(value = "SELECT * FROM VW_PRODUCTOS_SIN_INVENTARIO", nativeQuery =  true)
    List<Productos> findProductoSinInventario();

    @Query(value = "SELECT * FROM VW_PRODUCTOS_CON_INVENTARIO", nativeQuery =  true)
    List<Productos> findProductoConInventario();
}