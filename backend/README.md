# Sistema de Inventario para Supermercado - Backend

Este es un sistema CRUD para gestión de inventario de supermercado desarrollado con Spring Boot 3, PostgreSQL y Swagger para documentación de API.

## 🏪 Características del Sistema

- **Gestión de Categorías**: Organización de productos por categorías (Lácteos, Bebidas, Carnes, etc.)
- **Gestión de Proveedores**: Control de proveedores con información completa de contacto
- **Gestión de Productos**: Control completo del inventario con precios, stock y fechas de vencimiento
- **Control de Stock**: Alertas de stock bajo y gestión de stock mínimo/máximo
- **Trazabilidad**: Fechas de creación y actualización en todas las entidades
- **Validaciones**: Validaciones robustas en todos los campos
- **Documentación API**: Documentación automática con Swagger

## 🗄️ Modelo de Datos

### Entidades Principales

1. **Categoría**
   - ID, Nombre, Descripción
   - Estado activo/inactivo
   - Auditoría de fechas

2. **Proveedor**
   - Información de contacto completa
   - RUC/NIT, Email, Teléfono
   - Dirección con ciudad y país
   - Estado activo/inactivo

3. **Producto**
   - Información básica (nombre, descripción, códigos)
   - Precios de compra y venta
   - Control de stock (actual, mínimo, máximo)
   - Fecha de vencimiento
   - Relaciones con Categoría y Proveedor

## 🛠️ Tecnologías Utilizadas

- **Spring Boot 3.2.0** - Framework principal
- **Spring Data JPA** - Para manejo de datos
- **PostgreSQL** - Base de datos
- **Swagger/OpenAPI** - Documentación de API
- **Bean Validation** - Validaciones
- **Maven** - Gestión de dependencias
- **Java 17** - Versión de Java

## Requisitos Previos

- Java 17 o superior
- PostgreSQL instalado y ejecutándose
- Maven (incluido Maven Wrapper en el proyecto)

## 📋 Configuración de Base de Datos

1. Instala PostgreSQL si no lo tienes
2. Abre pgAdmin y crea una base de datos llamada `supermercado_inventario`
3. Actualiza las credenciales en `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/supermercado_inventario
   spring.datasource.username=postgres
   spring.datasource.password=tu_password_aqui
   ```
4. (Opcional) Ejecuta el script `data-inicial.sql` para cargar datos de prueba

## Instalación y Ejecución

### Opción 1: Usando Maven Wrapper (Recomendado)

```bash
# Limpiar y compilar el proyecto
./mvnw clean compile

# Ejecutar la aplicación
./mvnw spring-boot:run
```

### Opción 2: Usando Maven local

```bash
# Limpiar y compilar el proyecto
mvn clean compile

# Ejecutar la aplicación
mvn spring-boot:run
```

## Estructura del Proyecto

```
src/
├── main/
│   ├── java/
│   │   └── com/proyecto/crud/
│   │       ├── CrudBackendApplication.java      # Clase principal
│   │       ├── config/                          # Configuraciones
│   │       │   └── SwaggerConfig.java
│   │       ├── controller/                      # Controladores REST
│   │       │   └── HealthController.java
│   │       ├── dto/                            # Data Transfer Objects
│   │       ├── entity/                         # Entidades JPA
│   │       ├── repository/                     # Repositorios
│   │       └── service/                        # Servicios de negocio
│   └── resources/
│       └── application.properties              # Configuración de la aplicación
└── test/                                       # Tests
```

## URLs Importantes

Una vez que la aplicación esté ejecutándose:

- **API Base URL**: http://localhost:8080/api
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api-docs
- **Health Check**: http://localhost:8080/api/health

## Características

- ✅ Configuración de Spring Boot
- ✅ Integración con PostgreSQL
- ✅ Documentación automática con Swagger
- ✅ Estructura de proyecto organizada
- ✅ Configuración de validaciones
- ✅ DevTools para desarrollo

## Próximos Pasos

1. Crear entidades (modelos)
2. Implementar repositorios
3. Desarrollar servicios
4. Crear controladores CRUD
5. Agregar validaciones
6. Escribir tests

## Contribución

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request
