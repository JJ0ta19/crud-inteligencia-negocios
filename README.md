# Sistema de Inventario - CRUD Inteligencia de Negocios

Este es un sistema completo de gestión de inventarios desarrollado con Spring Boot para el backend y HTML/CSS/JavaScript para el frontend.

## 🚀 Características

- **Gestión de Productos**: CRUD completo para productos con código de barras, precios, stock, etc.
- **Gestión de Categorías**: Administración de categorías con activación/desactivación
- **Gestión de Proveedores**: Control de proveedores con eliminación física/lógica
- **Conteo de Productos**: Visualización de cantidad de productos por categoría y proveedor
- **Alertas de Stock**: Notificaciones para productos con stock bajo
- **Interfaz Responsive**: Design moderno y adaptable

## 🛠️ Tecnologías Utilizadas

### Backend
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **PostgreSQL**
- **Hibernate**
- **Maven**

### Frontend
- **HTML5**
- **CSS3**
- **JavaScript (Vanilla)**
- **Bootstrap Icons**

## 📋 Requisitos Previos

- Java 17 o superior
- Maven 3.6+
- PostgreSQL 12+
- Node.js (para el servidor frontend)

## ⚙️ Configuración

### Base de Datos
1. Crear una base de datos PostgreSQL llamada `supermercado_inventario`
2. Configurar el usuario y contraseña en `application.properties`

### Backend
```bash
cd backend
./mvnw spring-boot:run
```

### Frontend
```bash
cd frontend
npx serve -s . -l 3000
```

## 🌐 Endpoints API

### Productos
- `GET /api/productos` - Listar productos
- `POST /api/productos` - Crear producto
- `PUT /api/productos/{id}` - Actualizar producto
- `DELETE /api/productos/{id}` - Eliminar producto
- `GET /api/productos/stock-bajo` - Productos con stock bajo

### Categorías
- `GET /api/categorias` - Listar categorías
- `POST /api/categorias` - Crear categoría
- `PUT /api/categorias/{id}` - Actualizar categoría
- `DELETE /api/categorias/{id}` - Eliminar categoría (solo si está inactiva)

### Proveedores
- `GET /api/proveedores` - Listar proveedores
- `POST /api/proveedores` - Crear proveedor
- `PUT /api/proveedores/{id}` - Actualizar proveedor
- `DELETE /api/proveedores/{id}` - Eliminar proveedor

## 📊 Funcionalidades Especiales

### Sistema de Estados
- **Categorías**: Pueden ser activadas/desactivadas. Solo se pueden eliminar si están inactivas.
- **Proveedores**: Eliminación física directa del registro.

### Conteo Inteligente
- Muestra la cantidad de productos activos por categoría
- Muestra la cantidad de productos activos por proveedor
- Actualización en tiempo real

### Gestión de Stock
- Alertas automáticas para productos con stock bajo
- Control de stock mínimo y máximo
- Fechas de vencimiento

## 🎨 Interfaz de Usuario

La interfaz incluye:
- Dashboard principal con métricas
- Tablas responsivas con paginación
- Modales para crear/editar registros
- Sistema de notificaciones
- Badges informativos para conteos

## 🔧 Variables de Entorno

```properties
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5000/supermercado_inventario
SPRING_DATASOURCE_USERNAME=tu_usuario
SPRING_DATASOURCE_PASSWORD=tu_contraseña
```

## 📝 Estructura del Proyecto

```
Proyecto/
├── backend/
│   ├── src/main/java/com/proyecto/crud/
│   │   ├── controller/     # Controladores REST
│   │   ├── dto/           # Data Transfer Objects
│   │   ├── entity/        # Entidades JPA
│   │   ├── repository/    # Repositorios
│   │   └── config/        # Configuraciones
│   └── src/main/resources/
└── frontend/
    ├── index.html         # Página principal
    ├── script.js          # Lógica JavaScript
    └── styles.css         # Estilos CSS
```

## 👥 Contribuir

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## 📄 Licencia

Este proyecto está bajo la Licencia MIT - ver el archivo [LICENSE](LICENSE) para más detalles.

## 📞 Contacto

Proyecto desarrollado para el curso de Inteligencia de Negocios

---

⭐ Si te gusta este proyecto, ¡no olvides darle una estrella!
