package com.proyecto.crud.service;

import com.proyecto.crud.dto.CategoriaDTO;
import com.proyecto.crud.dto.ProductoDTO;
import com.proyecto.crud.dto.ProveedorDTO;
import com.proyecto.crud.entity.Categoria;
import com.proyecto.crud.entity.Producto;
import com.proyecto.crud.entity.Proveedor;
import com.proyecto.crud.repository.CategoriaRepository;
import com.proyecto.crud.repository.ProveedorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class MapperService {
    
    @Autowired
    private CategoriaRepository categoriaRepository;
    
    @Autowired
    private ProveedorRepository proveedorRepository;
    
    // ===================== CATEGORIA MAPPERS =====================
    
    public CategoriaDTO toDTO(Categoria categoria) {
        if (categoria == null) return null;
        
        return new CategoriaDTO(
            categoria.getId(),
            categoria.getNombre(),
            categoria.getDescripcion(),
            categoria.getActivo()
        );
    }
    
    public Categoria toEntity(CategoriaDTO dto) {
        if (dto == null) return null;
        
        Categoria categoria = new Categoria();
        categoria.setNombre(dto.getNombre());
        categoria.setDescripcion(dto.getDescripcion());
        categoria.setActivo(dto.getActivo() != null ? dto.getActivo() : true);
        categoria.setFechaCreacion(LocalDateTime.now());
        
        return categoria;
    }
    
    public void updateEntity(CategoriaDTO dto, Categoria categoria) {
        if (dto == null || categoria == null) return;
        
        categoria.setNombre(dto.getNombre());
        categoria.setDescripcion(dto.getDescripcion());
        categoria.setActivo(dto.getActivo());
        categoria.setFechaActualizacion(LocalDateTime.now());
    }
    
    // ===================== PROVEEDOR MAPPERS =====================
    
    public ProveedorDTO toDTO(Proveedor proveedor) {
        if (proveedor == null) return null;
        
        ProveedorDTO dto = new ProveedorDTO();
        dto.setId(proveedor.getId());
        dto.setNombre(proveedor.getNombre());
        dto.setRucNit(proveedor.getRucNit());
        dto.setTelefono(proveedor.getTelefono());
        dto.setEmail(proveedor.getEmail());
        dto.setDireccion(proveedor.getDireccion());
        dto.setCiudad(proveedor.getCiudad());
        dto.setPais(proveedor.getPais());
        dto.setActivo(proveedor.getActivo());
        
        return dto;
    }
    
    public Proveedor toEntity(ProveedorDTO dto) {
        if (dto == null) return null;
        
        Proveedor proveedor = new Proveedor();
        proveedor.setNombre(dto.getNombre());
        proveedor.setRucNit(dto.getRucNit());
        proveedor.setTelefono(dto.getTelefono());
        proveedor.setEmail(dto.getEmail());
        proveedor.setDireccion(dto.getDireccion());
        proveedor.setCiudad(dto.getCiudad());
        proveedor.setPais(dto.getPais());
        proveedor.setActivo(dto.getActivo() != null ? dto.getActivo() : true);
        proveedor.setFechaCreacion(LocalDateTime.now());
        
        return proveedor;
    }
    
    public void updateEntity(ProveedorDTO dto, Proveedor proveedor) {
        if (dto == null || proveedor == null) return;
        
        proveedor.setNombre(dto.getNombre());
        proveedor.setRucNit(dto.getRucNit());
        proveedor.setTelefono(dto.getTelefono());
        proveedor.setEmail(dto.getEmail());
        proveedor.setDireccion(dto.getDireccion());
        proveedor.setCiudad(dto.getCiudad());
        proveedor.setPais(dto.getPais());
        proveedor.setActivo(dto.getActivo());
        proveedor.setFechaActualizacion(LocalDateTime.now());
    }
    
    // ===================== PRODUCTO MAPPERS =====================
    
    public ProductoDTO toDTO(Producto producto) {
        if (producto == null) return null;
        
        ProductoDTO dto = new ProductoDTO();
        dto.setId(producto.getId());
        dto.setCodigo(producto.getCodigo());
        dto.setCodigoBarras(producto.getCodigoBarras());
        dto.setNombre(producto.getNombre());
        dto.setDescripcion(producto.getDescripcion());
        dto.setPrecioCompra(producto.getPrecioCompra());
        dto.setPrecioVenta(producto.getPrecioVenta());
        dto.setStockActual(producto.getStockActual());
        dto.setStockMinimo(producto.getStockMinimo());
        dto.setStockMaximo(producto.getStockMaximo());
        dto.setUnidadMedida(producto.getUnidadMedida());
        dto.setFechaVencimiento(producto.getFechaVencimiento());
        dto.setActivo(producto.getActivo());
        
        // Incluir información de relaciones
        if (producto.getCategoria() != null) {
            dto.setCategoriaId(producto.getCategoria().getId());
            dto.setCategoriaNombre(producto.getCategoria().getNombre());
        }
        
        if (producto.getProveedor() != null) {
            dto.setProveedorId(producto.getProveedor().getId());
            dto.setProveedorNombre(producto.getProveedor().getNombre());
        }
        
        return dto;
    }
    
    public Producto toEntity(ProductoDTO dto) {
        if (dto == null) return null;
        
        Producto producto = new Producto();
        producto.setCodigo(dto.getCodigo());
        producto.setCodigoBarras(dto.getCodigoBarras());
        producto.setNombre(dto.getNombre());
        producto.setDescripcion(dto.getDescripcion());
        producto.setPrecioCompra(dto.getPrecioCompra());
        producto.setPrecioVenta(dto.getPrecioVenta());
        producto.setStockActual(dto.getStockActual());
        producto.setStockMinimo(dto.getStockMinimo());
        producto.setStockMaximo(dto.getStockMaximo());
        producto.setUnidadMedida(dto.getUnidadMedida());
        producto.setFechaVencimiento(dto.getFechaVencimiento());
        producto.setActivo(dto.getActivo() != null ? dto.getActivo() : true);
        producto.setFechaCreacion(LocalDateTime.now());
        
        // Cargar relaciones desde la BD (AQUÍ SÍ HAY CONEXIÓN A BD)
        if (dto.getCategoriaId() != null) {
            Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
            producto.setCategoria(categoria);
        }
        
        if (dto.getProveedorId() != null) {
            Proveedor proveedor = proveedorRepository.findById(dto.getProveedorId())
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));
            producto.setProveedor(proveedor);
        }
        
        return producto;
    }
    
    public void updateEntity(ProductoDTO dto, Producto producto) {
        if (dto == null || producto == null) return;
        
        producto.setCodigo(dto.getCodigo());
        producto.setCodigoBarras(dto.getCodigoBarras());
        producto.setNombre(dto.getNombre());
        producto.setDescripcion(dto.getDescripcion());
        producto.setPrecioCompra(dto.getPrecioCompra());
        producto.setPrecioVenta(dto.getPrecioVenta());
        producto.setStockActual(dto.getStockActual());
        producto.setStockMinimo(dto.getStockMinimo());
        producto.setStockMaximo(dto.getStockMaximo());
        producto.setUnidadMedida(dto.getUnidadMedida());
        producto.setFechaVencimiento(dto.getFechaVencimiento());
        producto.setActivo(dto.getActivo());
        producto.setFechaActualizacion(LocalDateTime.now());
        
        // Actualizar relaciones desde la BD (AQUÍ SÍ HAY CONEXIÓN A BD)
        if (dto.getCategoriaId() != null) {
            Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
            producto.setCategoria(categoria);
        }
        
        if (dto.getProveedorId() != null) {
            Proveedor proveedor = proveedorRepository.findById(dto.getProveedorId())
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));
            producto.setProveedor(proveedor);
        }
    }
}
