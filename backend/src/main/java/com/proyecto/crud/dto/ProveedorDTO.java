package com.proyecto.crud.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ProveedorDTO {
    
    private Long id;
    
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String nombre;
    
    @Size(max = 20, message = "El RUC/NIT no puede superar los 20 caracteres")
    private String rucNit;
    
    @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres")
    private String telefono;
    
    @Email(message = "Formato de email inválido")
    @Size(max = 100, message = "El email no puede superar los 100 caracteres")
    private String email;
    
    @Size(max = 200, message = "La dirección no puede superar los 200 caracteres")
    private String direccion;
    
    @Size(max = 50, message = "La ciudad no puede superar los 50 caracteres")
    private String ciudad;
    
    @Size(max = 50, message = "El país no puede superar los 50 caracteres")
    private String pais;
    
    private Boolean activo;
    
    private Long cantidadProductos;
    
    // Constructors
    public ProveedorDTO() {}
    
    public ProveedorDTO(String nombre, String rucNit, String telefono, String email) {
        this.nombre = nombre;
        this.rucNit = rucNit;
        this.telefono = telefono;
        this.email = email;
        this.activo = true;
    }
    
    // Constructor desde Proveedor + cantidad
    public ProveedorDTO(com.proyecto.crud.entity.Proveedor proveedor, Long cantidadProductos) {
        this.id = proveedor.getId();
        this.nombre = proveedor.getNombre();
        this.rucNit = proveedor.getRucNit();
        this.email = proveedor.getEmail();
        this.telefono = proveedor.getTelefono();
        this.direccion = proveedor.getDireccion();
        this.ciudad = proveedor.getCiudad();
        this.pais = proveedor.getPais();
        this.activo = proveedor.getActivo();
        this.cantidadProductos = cantidadProductos;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public String getRucNit() {
        return rucNit;
    }
    
    public void setRucNit(String rucNit) {
        this.rucNit = rucNit;
    }
    
    public String getTelefono() {
        return telefono;
    }
    
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getDireccion() {
        return direccion;
    }
    
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
    
    public String getCiudad() {
        return ciudad;
    }
    
    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }
    
    public String getPais() {
        return pais;
    }
    
    public void setPais(String pais) {
        this.pais = pais;
    }
    
    public Boolean getActivo() {
        return activo;
    }
    
    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
    
    public Long getCantidadProductos() {
        return cantidadProductos;
    }
    
    public void setCantidadProductos(Long cantidadProductos) {
        this.cantidadProductos = cantidadProductos;
    }
    
    @Override
    public String toString() {
        return "ProveedorDTO{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", rucNit='" + rucNit + '\'' +
                ", telefono='" + telefono + '\'' +
                ", email='" + email + '\'' +
                ", ciudad='" + ciudad + '\'' +
                ", pais='" + pais + '\'' +
                ", activo=" + activo +
                ", cantidadProductos=" + cantidadProductos +
                '}';
    }
}
