package com.sistema.taller.demo.controller;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.sistema.taller.demo.model.CuentaPorCobrar;
import com.sistema.taller.demo.model.DetalleServicio;
import com.sistema.taller.demo.model.Inventario;
import com.sistema.taller.demo.model.MovimientoInventario;
import com.sistema.taller.demo.model.Productos;
import com.sistema.taller.demo.model.Servicios;
import com.sistema.taller.demo.model.Usuario;
import com.sistema.taller.demo.service.ClienteService;
import com.sistema.taller.demo.service.CuentaPorCobrarService;
import com.sistema.taller.demo.service.DetalleServicioService;
import com.sistema.taller.demo.service.InventarioService;
import com.sistema.taller.demo.service.MovimientoInventarioService;
import com.sistema.taller.demo.service.ProductoService;
import com.sistema.taller.demo.service.ServicioService;
import com.sistema.taller.demo.service.UsuarioService;


@Controller
public class ServicioController {
    
    @Autowired
    private ServicioService servicioService;
    @Autowired
    private ClienteService clienteService;
    @Autowired
    private ProductoService productoService;
    @Autowired
    private DetalleServicioService detalleService;
    @Autowired
    private CuentaPorCobrarService cuentaPorCobrarService;
    @Autowired
    private InventarioService inventarioService;
    @Autowired
    private MovimientoInventarioService movimientoInventarioService;
    @Autowired
    private UsuarioService usuarioService;
    
   @GetMapping("/servicios/eliminar/{id}")
public String eliminarServicio(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
    try {
        servicioService.eliminar(id);

        redirectAttributes.addFlashAttribute("mensaje", "Servicio eliminado correctamente.");
        redirectAttributes.addFlashAttribute("tipoMensaje", "success");
    } catch (DataIntegrityViolationException ex) {
        // Error por restricción de clave foránea (FK)
        redirectAttributes.addFlashAttribute("mensaje",
                "No se puede eliminar el servicio porque tiene cuentas por cobrar o detalles asociados.");
        redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
    } catch (Exception ex) {
        // Cualquier otro error general
        redirectAttributes.addFlashAttribute("mensaje",
                "Ocurrió un error al intentar eliminar el servicio: " + ex.getMessage());
        redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
    }

    return "redirect:/servicios";
}

    //pantalla Servicio
    @GetMapping("/servicios")
    public String listarServicios(Model model){
        List<Servicios> servicios = servicioService.obtenerPendientesOParciales();
        model.addAttribute("servicios", servicios);
        return "servicios/serviciospendientes";
    }

    @GetMapping("/servicios/historial")
    public String listarServiciosHistorial(Model model){
        List<Servicios> servicios = servicioService.obtenerTodos();
        model.addAttribute("servicios", servicios);
        return "servicios/servicioshistorial";
    }
    @GetMapping("/servicios/detalle/{id}")
    public String detalleServicio(@PathVariable("id") Integer id, Model model) {
    Servicios servicio = servicioService.obtenerPorId(id);
    if (servicio == null) {
        // Redirigir a otra página o mostrar mensaje de error
        return "redirect:/servicios?error=ServicioNoEncontrado";
    }
    model.addAttribute("servicio", servicio);
    return "servicios/servicio_detalle";
    }
    

    // Formulario nuevo servicio
    @GetMapping("/servicios/nuevo")
    public String mostrarFormularioServicio(Model model) {
    model.addAttribute("clientes", clienteService.obtenerTodos());
    model.addAttribute("inventarios", inventarioService.obtenerTodo()); // 🔹 Cambiado
    model.addAttribute("servicios", new Servicios());
    return "servicios/crear_editar_servicio";
    }


    

    //guardar servicio
    @PostMapping("/servicios/crear")
public String guardarServicio(@ModelAttribute Servicios servicio,
                              @RequestParam(value = "productosIds", required = false) List<Long> productosIds,
                              @RequestParam(value = "cantidades", required = false) List<Integer> cantidades,
                              Model model,
                              RedirectAttributes redirectAttributes) {
    try {
        // Validar si hay productos seleccionados
        if (productosIds != null && cantidades != null) {
            for (int i = 0; i < productosIds.size(); i++) {
                Long idProducto = productosIds.get(i);
                Integer cantidad = cantidades.get(i);
                Inventario inventario = inventarioService.buscarPorIdProducto(idProducto.intValue());

                // 🔴 Validación de stock insuficiente
                if (inventario.getStockActual() < cantidad) {
                    model.addAttribute("errorStock", 
                        "Stock insuficiente para el producto: " + inventario.getProducto().getNombreProducto()
                        + " (disponible: " + inventario.getStockActual() + ")");
                    model.addAttribute("clientes", clienteService.obtenerTodos());
                    model.addAttribute("inventarios", inventarioService.obtenerTodo()); // 🔹 Cambiado
                    model.addAttribute("servicios", new Servicios());
                    return "servicios/crear_editar_servicio"; // vuelve al formulario sin perder datos
                }
            }
        }

        // 🔹 Cálculo total y guardado del servicio
        double total = 0;
        double manoDeObra = servicio.getPrecioBase();

        servicio.setEstadoPago("Pendiente");
        servicioService.guardar(servicio);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName(); // nombre de usuario logueado
        Usuario usuario = usuarioService.obtenerPorUsername(username);

        if (productosIds != null && cantidades != null) {
            for (int i = 0; i < productosIds.size(); i++) {
                Long idProducto = productosIds.get(i);
                Integer cantidad = cantidades.get(i);

                DetalleServicio detalle = new DetalleServicio();
                Productos productoUsado = productoService.obtenertPorProducto(idProducto.intValue());
                Inventario inventario = inventarioService.buscarPorIdProducto(idProducto.intValue());

                total += inventario.getPrecioVenta().multiply(BigDecimal.valueOf(cantidad)).doubleValue();

                detalle.setIdServicio(servicio);
                detalle.setIdProducto(productoUsado);
                detalle.setCantidadUsada(cantidad);
                detalle.setSubtotal(inventario.getPrecioVenta().multiply(BigDecimal.valueOf(cantidad)).doubleValue());
                detalleService.guardar(detalle);

                // 🔹 Registrar movimiento en inventario
                MovimientoInventario movimiento = new MovimientoInventario();
                movimiento.setIdProducto(inventario.getProducto());
                movimiento.setIdUsuario(usuario); // Asumiendo que el técnico es el usuario que realiza el movimiento
                movimiento.setTipoMovimiento("SALIDA");
                movimiento.setCantidad(cantidad);
                movimiento.setFechaMovimiento(LocalDateTime.now());
                movimientoInventarioService.guardar(movimiento);

                // 🔹 Actualizar inventario (ya validado)
                inventario.setStockActual(inventario.getStockActual() - cantidad);
                inventarioService.guardar(inventario);
            }
        }

        // 🔹 Actualizar total final del servicio
        Servicios servicioExistente = servicioService.obtenerPorId(servicio.getIdServicio());
        servicioExistente.setPrecioBase(total + manoDeObra);
        servicioService.guardar(servicioExistente);

        // 🔹 Crear cuenta por cobrar
        CuentaPorCobrar cuenta = new CuentaPorCobrar();
        cuenta.setServicio(servicioExistente);
        cuenta.setCliente(servicioExistente.getIdCliente());
        cuenta.setMontoTotal(servicioExistente.getPrecioBase());
        cuenta.setMontoPagado(0.0);
        cuenta.setSaldoPendiente(cuenta.getMontoTotal());
        cuenta.setUltimaFechaPago(LocalDate.now());
        cuenta.setEstado("Pendiente");
        cuentaPorCobrarService.guardar(cuenta);

        redirectAttributes.addFlashAttribute("mensaje", "El servicio se registró exitosamente.");
        redirectAttributes.addFlashAttribute("tipoMensaje", "success");

    } catch (Exception e) {
        e.printStackTrace();
        redirectAttributes.addFlashAttribute("mensaje", "Ocurrió un error al registrar el servicio.");
        redirectAttributes.addFlashAttribute("tipoMensaje", "error");
    }

    return "redirect:/servicios";
}


  
}
