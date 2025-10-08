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
- **PostgreSQL** (Puerto 5000)
- **Hibernate**
- **Maven**
- **Swagger/OpenAPI** para documentación de API

### Frontend
- **HTML5**
- **CSS3**
- **JavaScript (Vanilla)**
- **Bootstrap Icons**

## 📋 Requisitos Previos

- Java 17 o superior
- Maven 3.6+
- PostgreSQL 12+ (Puerto 5000)
- Node.js (para el servidor frontend - Puerto 3000)

## ⚙️ Configuración e Instalación

### 1. Base de Datos PostgreSQL
- **Puerto**: 5000
- **Base de datos**: `supermercado_inventario`
- **Usuario**: postgres
- **Contraseña**: 123456

Crear la base de datos:
```sql
CREATE DATABASE supermercado_inventario;
```

### 2. Backend (Spring Boot)
```bash
# Navegar a la carpeta backend
cd backend

# Ejecutar el proyecto con variables de entorno
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5000/supermercado_inventario"; $env:SPRING_DATASOURCE_PASSWORD="123456"; .\mvnw.cmd spring-boot:run
```

El backend se ejecutará en: **http://localhost:8080**

### 3. Frontend
```bash
# Navegar a la carpeta frontend
cd frontend

# Servir archivos estáticos
npx serve -s . -l 3000
```

El frontend se ejecutará en: **http://localhost:3000**

### 4. Acceso a la Aplicación
Una vez que ambos servicios estén ejecutándose:
- **Frontend**: http://localhost:3000
- **Backend API**: http://localhost:8080
- **📖 Swagger UI (Documentación API)**: http://localhost:8080/swagger-ui/index.html#/

El sistema cargará automáticamente datos de prueba (10 productos, 10 categorías, 10 proveedores)

## 📖 Documentación API Interactiva

La documentación completa de la API está disponible a través de Swagger UI:

**🔗 [http://localhost:8080/swagger-ui/index.html#/](http://localhost:8080/swagger-ui/index.html#/)**

Desde aquí puedes:
- Ver todos los endpoints disponibles
- Probar las APIs directamente
- Ver los modelos de datos
- Descargar la especificación OpenAPI

## 🌐 Endpoints API

> **📖 Documentación Completa**: Accede a Swagger UI en http://localhost:8080/swagger-ui/index.html#/ para ver la documentación interactiva completa de la API.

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

Para Windows PowerShell:
```powershell
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5000/supermercado_inventario"
$env:SPRING_DATASOURCE_PASSWORD="123456"
```

Para Linux/Mac:
```bash
export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5000/supermercado_inventario"
export SPRING_DATASOURCE_PASSWORD="123456"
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
