package com.proyecto.crud.repository;

import com.proyecto.crud.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    
    // Buscar por nombre (ignorando mayúsculas y minúsculas)
    Optional<Categoria> findByNombreIgnoreCase(String nombre);
    
    // Buscar todas las categorías activas
    List<Categoria> findByActivoTrue();
    
    // Buscar todas las categorías activas ordenadas por nombre
    List<Categoria> findByActivoTrueOrderByNombre();
    
    // Buscar categorías por nombre que contenga un texto específico
    @Query("SELECT c FROM Categoria c WHERE LOWER(c.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')) AND c.activo = true")
    List<Categoria> findByNombreContainingIgnoreCaseAndActivoTrue(@Param("nombre") String nombre);
    
    // Verificar si existe una categoría por nombre
    boolean existsByNombre(String nombre);
    
    // Contar productos por categoría
    @Query("SELECT COUNT(p) FROM Producto p WHERE p.categoria.id = :categoriaId AND p.activo = true")
    Long countProductosByCategoria(@Param("categoriaId") Long categoriaId);
    
    // Verificar si existe una categoría con el mismo nombre (excluyendo un ID específico)
    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM Categoria c " +
           "WHERE LOWER(c.nombre) = LOWER(:nombre) AND (:id IS NULL OR c.id != :id)")
    boolean existsByNombreIgnoreCaseAndIdNot(@Param("nombre") String nombre, @Param("id") Long id);
}
