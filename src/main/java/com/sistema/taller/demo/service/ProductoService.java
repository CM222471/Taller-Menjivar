package com.sistema.taller.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sistema.taller.demo.model.Productos;
import com.sistema.taller.demo.repository.ProductosRepository;

@Service
public class ProductoService {

    @Autowired
    private ProductosRepository productoRepository;

    public List<Productos> obtenerTodo() {
      return productoRepository.findAll();
   }

   public Productos obtenertPorProducto(Integer idInteger) {
      return productoRepository.findById(idInteger).orElse(null);

   }

   public Productos guardar(Productos producto) {
      return productoRepository.save(producto);
   }

   public void eliminar(Integer integer) {
      productoRepository.deleteById(integer);
   }

   public List<Productos> obtenerProductoSinInventario() {
      return productoRepository.findProductoSinInventario();
   }

   public List<Productos> obtenerProductoConInventario() {
      return productoRepository.findProductoConInventario();
   }


}