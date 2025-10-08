package com.proyecto.crud.config;

import com.proyecto.crud.entity.Categoria;
import com.proyecto.crud.entity.Producto;
import com.proyecto.crud.entity.Proveedor;
import com.proyecto.crud.repository.CategoriaRepository;
import com.proyecto.crud.repository.ProductoRepository;
import com.proyecto.crud.repository.ProveedorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProveedorRepository proveedorRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Override
    public void run(String... args) throws Exception {
        // Solo cargar datos si no existen
        if (categoriaRepository.count() == 0 && proveedorRepository.count() == 0) {
            cargarDatosIniciales();
        }
    }

    private void cargarDatosIniciales() {
        System.out.println("Cargando datos iniciales...");

        // Crear 10 categorías
        List<Categoria> categorias = Arrays.asList(
            crearCategoria("Lácteos", "Productos lácteos como leche, yogurt, queso, mantequilla"),
            crearCategoria("Bebidas", "Bebidas alcohólicas y no alcohólicas, jugos, gaseosas"),
            crearCategoria("Carnes", "Carnes rojas, pollo, pescado y embutidos"),
            crearCategoria("Panadería", "Pan, pasteles, galletas y productos de panadería"),
            crearCategoria("Frutas y Verduras", "Frutas frescas, verduras y hortalizas"),
            crearCategoria("Limpieza", "Productos de limpieza para el hogar"),
            crearCategoria("Cuidado Personal", "Productos de higiene y cuidado personal"),
            crearCategoria("Cereales y Granos", "Arroz, avena, cereales, harinas"),
            crearCategoria("Congelados", "Productos congelados y helados"),
            crearCategoria("Snacks", "Galletas, papas fritas, dulces y bocadillos")
        );
        categoriaRepository.saveAll(categorias);

        // Crear 10 proveedores
        List<Proveedor> proveedores = Arrays.asList(
            crearProveedor("Gloria S.A.", "20087654321", "contacto@gloria.com.pe", "987654321", 
                          "Av. República de Panamá 2461", "Lima", "Perú"),
            crearProveedor("San Fernando", "20011223344", "ventas@sanfernando.com.pe", "555123456", 
                          "Av. Argentina 1710", "Lima", "Perú"),
            crearProveedor("Bimbo Perú", "20099887766", "pedidos@bimbo.com.pe", "444567890", 
                          "Av. Nicolás Ayllón 3820", "Lima", "Perú"),
            crearProveedor("Sapolio", "20055443322", "ventas@sapolio.com.pe", "333789012", 
                          "Av. Tomás Marsano 2562", "Lima", "Perú"),
            crearProveedor("Distribuidora Central S.A.", "12345678901", "ventas@distribuidora.com", "555-0001", 
                          "Av. Central 100", "Ciudad Central", "Colombia"),
            crearProveedor("Alimentos Del Norte Ltda.", "98765432109", "contacto@alimentosnorte.com", "555-0002", 
                          "Calle Norte 200", "Medellín", "Colombia"),
            crearProveedor("Productos Frescos SAS", "11223344556", "info@productosfrescos.com", "555-0003", 
                          "Av. Fresca 300", "Bogotá", "Colombia"),
            crearProveedor("Limpieza Total S.A.", "55667788990", "pedidos@limpiezatotal.com", "555-0004", 
                          "Zona Industrial 400", "Cali", "Colombia"),
            crearProveedor("Panadería Artesanal Ltda.", "99887766554", "ventas@panaderiaartesanal.com", "555-0005", 
                          "Calle Artesanal 500", "Barranquilla", "Colombia"),
            crearProveedor("CocacolaPlus", "83838231", "cocacola@gmail.com", "3106586391", 
                          "Av. Calle 26 #68-35", "Pereira", "Indonesia")
        );
        proveedorRepository.saveAll(proveedores);

        // Crear 10 productos
        List<Producto> productos = Arrays.asList(
            crearProducto("Leche Gloria Entera 1L", "Leche entera UHT Gloria de 1 litro", "LAC001", 
                         "7751271016014", 3.50, 4.20, 50, 10, 100, "Unidad", LocalDate.of(2024, 12, 15), 
                         categorias.get(0), proveedores.get(0)),
            crearProducto("Coca Cola 350ml", "Gaseosa Coca Cola de 350ml lata", "BEB001", 
                         "7702540014052", 1.50, 1.90, 150, 20, 300, "Unidad", null, 
                         categorias.get(1), proveedores.get(9)),
            crearProducto("Pollo Entero Fresco", "Pollo entero fresco, peso promedio 1.5kg", "CAR001", 
                         "7751271025428", 12.00, 16.00, 25, 5, 50, "Unidad", LocalDate.of(2024, 10, 15), 
                         categorias.get(2), proveedores.get(1)),
            crearProducto("Pan Integral Bimbo", "Pan integral en rebanadas", "PAN001", 
                         "7751271030003", 2.50, 3.50, 40, 8, 80, "Unidad", LocalDate.of(2024, 10, 12), 
                         categorias.get(3), proveedores.get(2)),
            crearProducto("Manzanas Rojas", "Manzanas rojas frescas seleccionadas", "FRU001", 
                         "7751271035005", 4.00, 6.00, 30, 10, 60, "Kilogramo", LocalDate.of(2024, 10, 20), 
                         categorias.get(4), proveedores.get(6)),
            crearProducto("Detergente Sapolio 1kg", "Detergente en polvo para ropa", "LIM001", 
                         "7751271040003", 8.50, 12.00, 35, 8, 70, "Unidad", null, 
                         categorias.get(5), proveedores.get(3)),
            crearProducto("Champú Pantene 400ml", "Champú reparación total", "PER001", 
                         "7751271045005", 12.00, 18.00, 20, 5, 40, "Unidad", null, 
                         categorias.get(6), proveedores.get(4)),
            crearProducto("Arroz Superior 5kg", "Arroz blanco extra superior", "CER001", 
                         "7751271050003", 15.00, 20.00, 25, 8, 50, "Unidad", null, 
                         categorias.get(7), proveedores.get(5)),
            crearProducto("Helado de Vainilla 1L", "Helado cremoso de vainilla", "CON001", 
                         "7751271060004", 8.00, 12.50, 15, 5, 30, "Unidad", LocalDate.of(2025, 6, 30), 
                         categorias.get(8), proveedores.get(7)),
            crearProducto("Galletas de Chocolate", "Galletas caseras de chocolate", "SNK001", 
                         "7751271070005", 3.00, 5.00, 60, 15, 120, "Paquete", LocalDate.of(2024, 12, 31), 
                         categorias.get(9), proveedores.get(8))
        );
        productoRepository.saveAll(productos);

        System.out.println("Datos iniciales cargados exitosamente:");
        System.out.println("- 10 categorías");
        System.out.println("- 10 proveedores");
        System.out.println("- 10 productos");
    }

    private Categoria crearCategoria(String nombre, String descripcion) {
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        categoria.setDescripcion(descripcion);
        categoria.setActivo(true);
        categoria.setFechaCreacion(LocalDateTime.now());
        return categoria;
    }

    private Proveedor crearProveedor(String nombre, String rucNit, String email, String telefono, 
                                   String direccion, String ciudad, String pais) {
        Proveedor proveedor = new Proveedor();
        proveedor.setNombre(nombre);
        proveedor.setRucNit(rucNit);
        proveedor.setEmail(email);
        proveedor.setTelefono(telefono);
        proveedor.setDireccion(direccion);
        proveedor.setCiudad(ciudad);
        proveedor.setPais(pais);
        proveedor.setActivo(true);
        proveedor.setFechaCreacion(LocalDateTime.now());
        return proveedor;
    }

    private Producto crearProducto(String nombre, String descripcion, String codigo, String codigoBarras,
                                 double precioCompra, double precioVenta, int stockActual, int stockMinimo,
                                 int stockMaximo, String unidadMedida, LocalDate fechaVencimiento,
                                 Categoria categoria, Proveedor proveedor) {
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setCodigo(codigo);
        producto.setCodigoBarras(codigoBarras);
        producto.setPrecioCompra(BigDecimal.valueOf(precioCompra));
        producto.setPrecioVenta(BigDecimal.valueOf(precioVenta));
        producto.setStockActual(stockActual);
        producto.setStockMinimo(stockMinimo);
        producto.setStockMaximo(stockMaximo);
        producto.setUnidadMedida(unidadMedida);
        producto.setFechaVencimiento(fechaVencimiento);
        producto.setCategoria(categoria);
        producto.setProveedor(proveedor);
        producto.setActivo(true);
        producto.setFechaCreacion(LocalDateTime.now());
        return producto;
    }
}
