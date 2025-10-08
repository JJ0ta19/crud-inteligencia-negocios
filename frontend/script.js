// Configuración de la API
const API_BASE_URL = 'http://localhost:8080/api';

// Variables globales
let currentSection = 'dashboard';
let currentCategoryId = null;

// Inicialización
document.addEventListener('DOMContentLoaded', function() {
    initializeApp();
});

function initializeApp() {
    setupNavigation();
    setupEventListeners();
    loadDashboardData();
    showSection('dashboard');
}

// Configuración de navegación
function setupNavigation() {
    const navLinks = document.querySelectorAll('.nav-link');
    navLinks.forEach(link => {
        link.addEventListener('click', function(e) {
            e.preventDefault();
            const sectionId = this.getAttribute('href').substring(1);
            showSection(sectionId);
        });
    });
}

function setupEventListeners() {
    // Form submissions
    document.getElementById('categoryForm').addEventListener('submit', handleCategorySubmit);
    document.getElementById('supplierForm').addEventListener('submit', handleSupplierSubmit);
    document.getElementById('productForm').addEventListener('submit', handleProductSubmit);
    
    // Search and filters
    document.getElementById('product-search').addEventListener('input', debounce(searchProducts, 300));
    document.getElementById('category-filter').addEventListener('change', loadProducts);
    
    // Price validation - ensure selling price > buying price
    document.getElementById('producto-precio-compra').addEventListener('input', validatePrices);
    document.getElementById('producto-precio-venta').addEventListener('input', validatePrices);
}

// Navegación entre secciones
function showSection(sectionId) {
    // Ocultar todas las secciones
    document.querySelectorAll('.content-section').forEach(section => {
        section.classList.remove('active');
    });
    
    // Mostrar la sección seleccionada
    document.getElementById(sectionId).classList.add('active');
    
    // Actualizar navegación activa
    document.querySelectorAll('.nav-item').forEach(item => {
        item.classList.remove('active');
    });
    document.querySelector(`[href="#${sectionId}"]`).parentElement.classList.add('active');
    
    currentSection = sectionId;
    
    // Cargar datos específicos de la sección
    switch(sectionId) {
        case 'dashboard':
            loadDashboardData();
            break;
        case 'productos':
            loadProducts();
            loadCategoriesForFilter();
            break;
        case 'categorias':
            loadCategories();
            break;
        case 'proveedores':
            loadSuppliers();
            break;
    }
}

// Funciones de API
async function apiRequest(endpoint, options = {}) {
    showLoading(true);
    try {
        const response = await fetch(`${API_BASE_URL}${endpoint}`, {
            headers: {
                'Content-Type': 'application/json',
                ...options.headers
            },
            ...options
        });
        
        if (!response.ok) {
            // Try to get error message from response
            let errorMessage = `HTTP error! status: ${response.status}`;
            try {
                const errorData = await response.text();
                if (errorData) {
                    errorMessage = errorData;
                }
            } catch (e) {
                // Use default error message if can't parse response
            }
            throw new Error(errorMessage);
        }
        
        const contentType = response.headers.get('content-type');
        if (contentType && contentType.includes('application/json')) {
            return await response.json();
        } else {
            return await response.text();
        }
    } catch (error) {
        console.error('API Error:', error);
        if (error.message.includes('Failed to fetch')) {
            showNotification('Error de conexión con el servidor. Verifique que el backend esté funcionando.', 'error');
        } else {
            showNotification(error.message, 'error');
        }
        throw error;
    } finally {
        showLoading(false);
    }
}

// Dashboard
async function loadDashboardData() {
    try {
        // Cargar estadísticas
        await Promise.all([
            loadDashboardStats(),
            loadRecentProducts(),
            loadStockAlerts()
        ]);
    } catch (error) {
        console.error('Error loading dashboard:', error);
    }
}

async function loadDashboardStats() {
    try {
        const [productos, categorias, proveedores, stockBajo] = await Promise.all([
            apiRequest('/productos'),
            apiRequest('/categorias'),
            apiRequest('/proveedores'),
            apiRequest('/productos/stock-bajo')
        ]);
        
        document.getElementById('total-productos').textContent = productos.totalElements || productos.length || 0;
        document.getElementById('total-categorias').textContent = categorias.totalElements || categorias.length || 0;
        document.getElementById('total-proveedores').textContent = proveedores.totalElements || proveedores.length || 0;
        document.getElementById('stock-bajo').textContent = stockBajo.length || 0;
    } catch (error) {
        console.error('Error loading stats:', error);
    }
}

async function loadRecentProducts() {
    try {
        const response = await apiRequest('/productos?size=5');
        const productos = response.content || response;
        
        const tbody = document.getElementById('productos-table-body');
        if (productos.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="loading">No hay productos registrados</td></tr>';
            return;
        }
        
        tbody.innerHTML = productos.map(producto => `
            <tr>
                <td>${producto.nombre}</td>
                <td>${producto.categoria?.nombre || 'Sin categoría'}</td>
                <td>${producto.proveedor?.nombre || 'Sin proveedor'}</td>
                <td>
                    <span class="status-badge ${producto.stockActual <= producto.stockMinimo ? 'status-warning' : 'status-active'}">
                        ${producto.stockActual}
                    </span>
                </td>
                <td>$${producto.precioVenta?.toFixed(2) || '0.00'}</td>
            </tr>
        `).join('');
    } catch (error) {
        document.getElementById('productos-table-body').innerHTML = 
            '<tr><td colspan="5" class="loading">Error al cargar productos</td></tr>';
    }
}

async function loadStockAlerts() {
    try {
        const stockBajo = await apiRequest('/productos/stock-bajo');
        const container = document.getElementById('stock-alerts');
        
        if (stockBajo.length === 0) {
            container.innerHTML = '<div class="loading">No hay alertas de stock</div>';
            return;
        }
        
        container.innerHTML = stockBajo.map(producto => `
            <div class="alert-item">
                <i class="fas fa-exclamation-triangle alert-icon"></i>
                <div class="alert-text">
                    <strong>${producto.nombre}</strong><br>
                    Stock actual: ${producto.stockActual} | Mínimo: ${producto.stockMinimo}
                </div>
            </div>
        `).join('');
    } catch (error) {
        document.getElementById('stock-alerts').innerHTML = 
            '<div class="loading">Error al cargar alertas</div>';
    }
}

// Productos
async function loadProducts() {
    try {
        const searchTerm = document.getElementById('product-search').value;
        const categoryFilter = document.getElementById('category-filter').value;
        
        let endpoint = '/productos';
        const params = new URLSearchParams();
        
        if (searchTerm) {
            endpoint = '/productos/buscar';
            params.append('termino', searchTerm);
        }
        
        if (categoryFilter) {
            endpoint = `/productos/categoria/${categoryFilter}`;
        }
        
        const queryString = params.toString();
        const fullEndpoint = queryString ? `${endpoint}?${queryString}` : endpoint;
        
        const response = await apiRequest(fullEndpoint);
        const productos = response.content || response;
        
        renderProductsTable(productos);
    } catch (error) {
        document.getElementById('productos-list').innerHTML = 
            '<tr><td colspan="8" class="loading">Error al cargar productos</td></tr>';
    }
}

function renderProductsTable(productos) {
    const tbody = document.getElementById('productos-list');
    
    if (productos.length === 0) {
        tbody.innerHTML = '<tr><td colspan="9" class="loading">No se encontraron productos</td></tr>';
        return;
    }
    
    console.log('Rendering products with status:', productos.map(p => ({id: p.id, nombre: p.nombre, activo: p.activo})));
    
    tbody.innerHTML = productos.map(producto => `
        <tr>
            <td>${producto.codigo || '-'}</td>
            <td>${producto.nombre}</td>
            <td>${producto.categoria?.nombre || 'Sin categoría'}</td>
            <td>${producto.proveedor?.nombre || 'Sin proveedor'}</td>
            <td>
                <span class="status-badge ${producto.stockActual <= producto.stockMinimo ? 'status-warning' : 'status-active'}">
                    ${producto.stockActual}
                </span>
            </td>
            <td>${producto.stockMinimo}</td>
            <td>$${producto.precioVenta?.toFixed(2) || '0.00'}</td>
            <td>
                <span class="status-badge ${producto.activo ? 'status-active' : 'status-inactive'}">
                    ${producto.activo ? 'Activo' : 'Inactivo'}
                </span>
            </td>
            <td>
                <div class="action-buttons">
                    <button class="btn-action btn-view" onclick="viewProduct(${producto.id})" title="Ver">
                        <i class="fas fa-eye"></i>
                    </button>
                    <button class="btn-action btn-edit" onclick="editProduct(${producto.id})" title="Editar">
                        <i class="fas fa-edit"></i>
                    </button>
                    <button class="btn-action btn-delete" onclick="deleteProduct(${producto.id})" title="Eliminar">
                        <i class="fas fa-trash"></i>
                    </button>
                </div>
            </td>
        </tr>
    `).join('');
}

// Categorías
async function loadCategories() {
    try {
        const response = await apiRequest('/categorias');
        const categorias = response.content || response;
        
        renderCategoriesTable(categorias);
    } catch (error) {
        document.getElementById('categorias-list').innerHTML = 
            '<tr><td colspan="6" class="loading">Error al cargar categorías</td></tr>';
    }
}

function renderCategoriesTable(categorias) {
    const tbody = document.getElementById('categorias-list');
    
    if (categorias.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="loading">No hay categorías registradas</td></tr>';
        return;
    }
    
    tbody.innerHTML = categorias.map(categoria => `
        <tr>
            <td>${categoria.id}</td>
            <td>${categoria.nombre}</td>
            <td>${categoria.descripcion || '-'}</td>
            <td>${categoria.cantidadProductos || 0}</td>
            <td>
                <span class="status-badge ${categoria.activo ? 'status-active' : 'status-inactive'}">
                    ${categoria.activo ? 'Activo' : 'Inactivo'}
                </span>
            </td>
            <td>
                <div class="action-buttons">
                    <button class="btn-action btn-edit" onclick="editCategory(${categoria.id})" title="Editar">
                        <i class="fas fa-edit"></i>
                    </button>
                    <button class="btn-action btn-delete" onclick="deleteCategory(${categoria.id})" title="Eliminar">
                        <i class="fas fa-trash"></i>
                    </button>
                </div>
            </td>
        </tr>
    `).join('');
}

async function loadCategoriesForFilter() {
    try {
        const response = await apiRequest('/categorias/activas');
        const categorias = response.content || response;
        
        const select = document.getElementById('category-filter');
        select.innerHTML = '<option value="">Todas las categorías</option>';
        
        categorias.forEach(categoria => {
            select.innerHTML += `<option value="${categoria.id}">${categoria.nombre}</option>`;
        });
    } catch (error) {
        console.error('Error loading categories for filter:', error);
    }
}

// Proveedores
async function loadSuppliers() {
    try {
        const response = await apiRequest('/proveedores');
        const proveedores = response.content || response;
        
        renderSuppliersTable(proveedores);
    } catch (error) {
        document.getElementById('proveedores-list').innerHTML = 
            '<tr><td colspan="8" class="loading">Error al cargar proveedores</td></tr>';
    }
}

function renderSuppliersTable(proveedores) {
    const tbody = document.getElementById('proveedores-list');
    
    if (proveedores.length === 0) {
        tbody.innerHTML = '<tr><td colspan="9" class="loading">No hay proveedores registrados</td></tr>';
        return;
    }
    
    tbody.innerHTML = proveedores.map(proveedor => `
        <tr>
            <td>${proveedor.nombre}</td>
            <td>${proveedor.rucNit || '-'}</td>
            <td>${proveedor.email || '-'}</td>
            <td>${proveedor.telefono || '-'}</td>
            <td>${proveedor.ciudad || '-'}</td>
            <td>${proveedor.pais || '-'}</td>
            <td class="text-center">
                <span class="count-badge">${proveedor.cantidadProductos || 0}</span>
            </td>
            <td>
                <span class="status-badge ${proveedor.activo ? 'status-active' : 'status-inactive'}">
                    ${proveedor.activo ? 'Activo' : 'Inactivo'}
                </span>
            </td>
            <td>
                <div class="action-buttons">
                    <button class="btn-action btn-edit" onclick="editSupplier(${proveedor.id})" title="Editar">
                        <i class="fas fa-edit"></i>
                    </button>
                    <button class="btn-action btn-delete" onclick="deleteSupplier(${proveedor.id})" title="Eliminar">
                        <i class="fas fa-trash"></i>
                    </button>
                </div>
            </td>
        </tr>
    `).join('');
}

// Modal de Categorías
function openCategoryModal(categoryId = null) {
    currentCategoryId = categoryId;
    const modal = document.getElementById('categoryModal');
    const title = document.getElementById('category-modal-title');
    const form = document.getElementById('categoryForm');
    const activoGroup = document.getElementById('categoria-activo-group');
    
    if (categoryId) {
        title.textContent = 'Editar Categoría';
        activoGroup.style.display = 'block'; // Mostrar campo de estado en edición
        loadCategoryData(categoryId);
    } else {
        title.textContent = 'Nueva Categoría';
        activoGroup.style.display = 'none'; // Ocultar campo de estado en creación
        form.reset();
    }
    
    modal.style.display = 'block';
}

function closeCategoryModal() {
    document.getElementById('categoryModal').style.display = 'none';
    currentCategoryId = null;
}

async function loadCategoryData(categoryId) {
    try {
        const categoria = await apiRequest(`/categorias/${categoryId}`);
        document.getElementById('categoria-nombre').value = categoria.nombre;
        document.getElementById('categoria-descripcion').value = categoria.descripcion || '';
        document.getElementById('categoria-activo').value = categoria.activo.toString();
    } catch (error) {
        showNotification('Error al cargar los datos de la categoría', 'error');
    }
}

async function handleCategorySubmit(e) {
    e.preventDefault();
    
    const formData = new FormData(e.target);
    const categoryData = {
        nombre: formData.get('nombre'),
        descripcion: formData.get('descripcion')
    };
    
    // Solo incluir activo si estamos editando
    if (currentCategoryId) {
        categoryData.activo = formData.get('activo') === 'true';
    }
    
    try {
        if (currentCategoryId) {
            await apiRequest(`/categorias/${currentCategoryId}`, {
                method: 'PUT',
                body: JSON.stringify(categoryData)
            });
            showNotification('Categoría actualizada exitosamente', 'success');
        } else {
            await apiRequest('/categorias', {
                method: 'POST',
                body: JSON.stringify(categoryData)
            });
            showNotification('Categoría creada exitosamente', 'success');
        }
        
        closeCategoryModal();
        loadCategories();
        loadDashboardStats();
    } catch (error) {
        showNotification('Error al guardar la categoría', 'error');
    }
}

// Modal de Proveedores
let currentSupplierId = null;

function openSupplierModal(supplierId = null) {
    currentSupplierId = supplierId;
    const modal = document.getElementById('supplierModal');
    const title = document.getElementById('supplier-modal-title');
    const form = document.getElementById('supplierForm');
    
    if (supplierId) {
        title.textContent = 'Editar Proveedor';
        loadSupplierData(supplierId);
    } else {
        title.textContent = 'Nuevo Proveedor';
        form.reset();
    }
    
    modal.style.display = 'block';
}

function closeSupplierModal() {
    document.getElementById('supplierModal').style.display = 'none';
    currentSupplierId = null;
}

async function loadSupplierData(supplierId) {
    try {
        const proveedor = await apiRequest(`/proveedores/${supplierId}`);
        document.getElementById('proveedor-nombre').value = proveedor.nombre;
        document.getElementById('proveedor-ruc').value = proveedor.rucNit || '';
        document.getElementById('proveedor-email').value = proveedor.email || '';
        document.getElementById('proveedor-telefono').value = proveedor.telefono || '';
        document.getElementById('proveedor-direccion').value = proveedor.direccion || '';
        document.getElementById('proveedor-ciudad').value = proveedor.ciudad || '';
        document.getElementById('proveedor-pais').value = proveedor.pais || '';
    } catch (error) {
        showNotification('Error al cargar los datos del proveedor', 'error');
    }
}

async function handleSupplierSubmit(e) {
    e.preventDefault();
    
    const formData = new FormData(e.target);
    const supplierData = {
        nombre: formData.get('nombre'),
        rucNit: formData.get('rucNit'),
        email: formData.get('email'),
        telefono: formData.get('telefono'),
        direccion: formData.get('direccion'),
        ciudad: formData.get('ciudad'),
        pais: formData.get('pais')
    };
    
    try {
        if (currentSupplierId) {
            await apiRequest(`/proveedores/${currentSupplierId}`, {
                method: 'PUT',
                body: JSON.stringify(supplierData)
            });
            showNotification('Proveedor actualizado exitosamente', 'success');
        } else {
            await apiRequest('/proveedores', {
                method: 'POST',
                body: JSON.stringify(supplierData)
            });
            showNotification('Proveedor creado exitosamente', 'success');
        }
        
        closeSupplierModal();
        loadSuppliers();
        loadDashboardStats();
    } catch (error) {
        showNotification('Error al guardar el proveedor', 'error');
    }
}

// Funciones de acciones
function editCategory(categoryId) {
    openCategoryModal(categoryId);
}

async function deleteCategory(categoryId) {
    if (confirm('¿Está seguro de que desea eliminar esta categoría? Solo se pueden eliminar categorías inactivas.')) {
        try {
            await apiRequest(`/categorias/${categoryId}`, { method: 'DELETE' });
            showNotification('Categoría eliminada exitosamente', 'success');
            loadCategories();
            loadDashboardStats();
        } catch (error) {
            const errorMessage = error.message || 'Error al eliminar la categoría';
            showNotification(errorMessage, 'error');
        }
    }
}

// Modal de Productos
let currentProductId = null;

function openProductModal(productId = null) {
    currentProductId = productId;
    const modal = document.getElementById('productModal');
    const title = document.getElementById('product-modal-title');
    const form = document.getElementById('productForm');
    const activoGroup = document.getElementById('producto-activo-group');
    
    // Habilitar todos los campos del formulario
    enableAllFormFields();
    
    // Asegurar que el botón de envío esté visible y configurado correctamente
    const submitBtn = form.querySelector('button[type="submit"]');
    if (submitBtn) {
        submitBtn.style.display = 'inline-block';
    }
    
    if (productId) {
        title.textContent = 'Editar Producto';
        // Mostrar el campo de estado solo en edición
        activoGroup.style.display = 'block';
        // Configurar botón para edición
        if (submitBtn) {
            submitBtn.textContent = 'Actualizar Producto';
        }
        loadProductData(productId);
    } else {
        title.textContent = 'Nuevo Producto';
        // Ocultar el campo de estado en nuevo producto
        activoGroup.style.display = 'none';
        // Configurar botón para creación
        if (submitBtn) {
            submitBtn.textContent = 'Guardar Producto';
        }
        form.reset();
        // Set default values
        document.getElementById('producto-unidad').value = 'Unidad';
    }
    
    // Load categories and suppliers for dropdowns
    loadCategoriesForProduct();
    loadSuppliersForProduct();
    
    modal.style.display = 'block';
}

function enableAllFormFields() {
    // Lista de todos los campos del formulario de productos
    const fieldIds = [
        'producto-nombre', 'producto-codigo', 'producto-descripcion',
        'producto-categoria', 'producto-proveedor', 'producto-codigo-barras',
        'producto-unidad', 'producto-precio-compra', 'producto-precio-venta',
        'producto-stock-actual', 'producto-stock-minimo', 'producto-stock-maximo',
        'producto-fecha-vencimiento', 'producto-activo'
    ];
    
    fieldIds.forEach(fieldId => {
        const field = document.getElementById(fieldId);
        if (field) {
            field.disabled = false;
            field.readOnly = false;
            field.style.backgroundColor = '';
            field.style.color = '';
            field.style.pointerEvents = '';
        }
    });
}

function closeProductModal() {
    document.getElementById('productModal').style.display = 'none';
    currentProductId = null;
}

async function loadCategoriesForProduct() {
    try {
        console.log('Loading categories for product...');
        const response = await apiRequest('/categorias/activas');
        const categorias = response.content || response;
        
        console.log('Categories API response:', response);
        console.log('Categories loaded:', categorias);
        
        const select = document.getElementById('producto-categoria');
        select.innerHTML = '<option value="">Seleccione una categoría</option>';
        
        if (categorias && categorias.length > 0) {
            categorias.forEach(categoria => {
                console.log('Adding category option:', categoria.id, categoria.nombre);
                select.innerHTML += `<option value="${categoria.id}">${categoria.nombre}</option>`;
            });
            console.log('Total categories added:', categorias.length);
        } else {
            console.log('No categories found');
            select.innerHTML += '<option value="" disabled>No hay categorías disponibles</option>';
        }
    } catch (error) {
        console.error('Error loading categories for product:', error);
        const select = document.getElementById('producto-categoria');
        select.innerHTML = '<option value="" disabled>Error al cargar categorías</option>';
    }
}

async function loadSuppliersForProduct() {
    try {
        console.log('Loading suppliers for product...');
        const response = await apiRequest('/proveedores/activos');
        const proveedores = response.content || response;
        
        console.log('Suppliers API response:', response);
        console.log('Suppliers loaded:', proveedores);
        
        const select = document.getElementById('producto-proveedor');
        select.innerHTML = '<option value="">Sin proveedor</option>';
        
        if (proveedores && proveedores.length > 0) {
            proveedores.forEach(proveedor => {
                console.log('Adding supplier option:', proveedor.id, proveedor.nombre);
                select.innerHTML += `<option value="${proveedor.id}">${proveedor.nombre}</option>`;
            });
            console.log('Total suppliers added:', proveedores.length);
        } else {
            console.log('No suppliers found');
            select.innerHTML += '<option value="" disabled>No hay proveedores disponibles</option>';
        }
    } catch (error) {
        console.error('Error loading suppliers for product:', error);
        const select = document.getElementById('producto-proveedor');
        select.innerHTML = '<option value="" disabled>Error al cargar proveedores</option>';
    }
}

async function loadProductData(productId) {
    try {
        const producto = await apiRequest(`/productos/${productId}`);
        
        console.log('Product data received:', producto);
        
        // Cargar primero las categorías y proveedores
        await loadCategoriesForProduct();
        await loadSuppliersForProduct();
        
        // Llenar los campos básicos con los datos del producto
        document.getElementById('producto-nombre').value = producto.nombre || '';
        document.getElementById('producto-codigo').value = producto.codigo || '';
        document.getElementById('producto-descripcion').value = producto.descripcion || '';
        document.getElementById('producto-codigo-barras').value = producto.codigoBarras || '';
        document.getElementById('producto-unidad').value = producto.unidadMedida || 'Unidad';
        document.getElementById('producto-precio-compra').value = producto.precioCompra || '';
        document.getElementById('producto-precio-venta').value = producto.precioVenta || '';
        document.getElementById('producto-stock-actual').value = producto.stockActual || 0;
        document.getElementById('producto-stock-minimo').value = producto.stockMinimo || 0;
        document.getElementById('producto-stock-maximo').value = producto.stockMaximo || '';
        
        if (producto.fechaVencimiento) {
            document.getElementById('producto-fecha-vencimiento').value = producto.fechaVencimiento;
        }
        
        // Seleccionar categoría (asegurándonos de que existe)
        const categoriaSelect = document.getElementById('producto-categoria');
        if (producto.categoria?.id) {
            console.log('Setting category ID:', producto.categoria.id);
            console.log('Category name:', producto.categoria.nombre);
            
            // Verificar que la opción existe antes de seleccionarla
            const categoriaOption = categoriaSelect.querySelector(`option[value="${producto.categoria.id}"]`);
            if (categoriaOption) {
                categoriaSelect.value = producto.categoria.id;
                console.log('Category selected successfully');
            } else {
                console.error('Category option not found in select');
                // Agregar la opción si no existe
                const option = new Option(producto.categoria.nombre, producto.categoria.id);
                categoriaSelect.add(option);
                categoriaSelect.value = producto.categoria.id;
            }
        } else {
            console.log('No category data found in product');
        }
        
        // Seleccionar proveedor (opcional)
        const proveedorSelect = document.getElementById('producto-proveedor');
        if (producto.proveedor?.id) {
            console.log('Setting supplier ID:', producto.proveedor.id);
            console.log('Supplier name:', producto.proveedor.nombre);
            
            // Verificar que la opción existe antes de seleccionarla
            const proveedorOption = proveedorSelect.querySelector(`option[value="${producto.proveedor.id}"]`);
            if (proveedorOption) {
                proveedorSelect.value = producto.proveedor.id;
                console.log('Supplier selected successfully');
            } else {
                console.error('Supplier option not found in select');
                // Agregar la opción si no existe
                const option = new Option(producto.proveedor.nombre, producto.proveedor.id);
                proveedorSelect.add(option);
                proveedorSelect.value = producto.proveedor.id;
            }
        } else {
            console.log('No supplier data found in product');
            proveedorSelect.value = '';
        }
        
        // Cargar el estado activo/inactivo
        const activoSelect = document.getElementById('producto-activo');
        if (activoSelect) {
            activoSelect.value = producto.activo ? 'true' : 'false';
            console.log('Product status set to:', producto.activo, 'Select value:', activoSelect.value);
        }
        
        // Asegurar que todos los campos estén habilitados
        enableAllFormFields();
        
    } catch (error) {
        console.error('Error loading product data:', error);
        showNotification('Error al cargar los datos del producto', 'error');
    }
}

async function handleProductSubmit(e) {
    e.preventDefault();
    
    // Get form values directly from elements to ensure we get the correct values
    const nombre = document.getElementById('producto-nombre').value;
    const codigo = document.getElementById('producto-codigo').value;
    const descripcion = document.getElementById('producto-descripcion').value;
    const categoriaId = document.getElementById('producto-categoria').value;
    const proveedorId = document.getElementById('producto-proveedor').value;
    const codigoBarras = document.getElementById('producto-codigo-barras').value;
    const unidadMedida = document.getElementById('producto-unidad').value;
    const precioCompra = document.getElementById('producto-precio-compra').value;
    const precioVenta = document.getElementById('producto-precio-venta').value;
    const stockActual = document.getElementById('producto-stock-actual').value;
    const stockMinimo = document.getElementById('producto-stock-minimo').value;
    const stockMaximo = document.getElementById('producto-stock-maximo').value;
    const fechaVencimiento = document.getElementById('producto-fecha-vencimiento').value;
    const activo = document.getElementById('producto-activo').value;
    
    console.log('Form values:', {
        nombre, codigo, descripcion, categoriaId, proveedorId, 
        codigoBarras, unidadMedida, precioCompra, precioVenta, 
        stockActual, stockMinimo, stockMaximo, fechaVencimiento, activo
    });
    
    // Check required fields
    if (!nombre || nombre.trim() === '') {
        showNotification('El nombre del producto es obligatorio', 'error');
        return;
    }
    
    if (!categoriaId || categoriaId === '') {
        showNotification('Debe seleccionar una categoría', 'error');
        return;
    }
    
    // Proveedor es opcional - no validamos
    
    if (!precioCompra || parseFloat(precioCompra) <= 0) {
        showNotification('El precio de compra debe ser mayor a 0', 'error');
        return;
    }
    
    if (!precioVenta || parseFloat(precioVenta) <= 0) {
        showNotification('El precio de venta debe ser mayor a 0', 'error');
        return;
    }
    
    if (stockActual === null || stockActual === '' || parseInt(stockActual) < 0) {
        showNotification('El stock actual debe ser mayor o igual a 0', 'error');
        return;
    }
    
    if (stockMinimo === null || stockMinimo === '' || parseInt(stockMinimo) < 0) {
        showNotification('El stock mínimo debe ser mayor o igual a 0', 'error');
        return;
    }
    
    const productData = {
        nombre: nombre.trim(),
        codigo: codigo ? codigo.trim() : null,
        descripcion: descripcion ? descripcion.trim() : null,
        categoria: {
            id: parseInt(categoriaId)
        },
        codigoBarras: codigoBarras ? codigoBarras.trim() : null,
        unidadMedida: unidadMedida || 'Unidad',
        precioCompra: parseFloat(precioCompra),
        precioVenta: parseFloat(precioVenta),
        stockActual: parseInt(stockActual),
        stockMinimo: parseInt(stockMinimo),
        stockMaximo: stockMaximo ? parseInt(stockMaximo) : null,
        fechaVencimiento: fechaVencimiento || null
    };
    
    // Agregar activo solo cuando es edición
    if (currentProductId) {
        productData.activo = activo === 'true';
    }
    
    // Agregar proveedor solo si se seleccionó uno
    if (proveedorId && proveedorId !== '') {
        productData.proveedor = {
            id: parseInt(proveedorId)
        };
    }
    
    // Validate prices
    if (productData.precioVenta <= productData.precioCompra) {
        showNotification('El precio de venta debe ser mayor al precio de compra', 'error');
        return;
    }
    
    console.log('Sending product data:', productData);
    
    try {
        if (currentProductId) {
            await apiRequest(`/productos/${currentProductId}`, {
                method: 'PUT',
                body: JSON.stringify(productData)
            });
            showNotification('Producto actualizado exitosamente', 'success');
        } else {
            await apiRequest('/productos', {
                method: 'POST',
                body: JSON.stringify(productData)
            });
            showNotification('Producto creado exitosamente', 'success');
        }
        
        closeProductModal();
        // Agregar un pequeño delay para asegurar que la BD se actualice
        setTimeout(() => {
            loadProducts();
            loadDashboardStats();
        }, 500);
    } catch (error) {
        console.error('Error saving product:', error);
        // The apiRequest function already shows the notification
    }
}

function validatePrices() {
    const precioCompra = parseFloat(document.getElementById('producto-precio-compra').value);
    const precioVenta = parseFloat(document.getElementById('producto-precio-venta').value);
    
    if (precioCompra && precioVenta && precioVenta <= precioCompra) {
        document.getElementById('producto-precio-venta').setCustomValidity(
            'El precio de venta debe ser mayor al precio de compra'
        );
    } else {
        document.getElementById('producto-precio-venta').setCustomValidity('');
    }
}

// Funciones de productos
function viewProduct(productId) {
    console.log('Opening product in view mode:', productId);
    openProductModal(productId);
    
    // Make form read-only
    const form = document.getElementById('productForm');
    const inputs = form.querySelectorAll('input, select, textarea');
    inputs.forEach(input => input.disabled = true);
    
    // Hide submit button and show only cancel button
    const submitBtn = form.querySelector('button[type="submit"]');
    if (submitBtn) {
        submitBtn.style.display = 'none';
        console.log('Submit button hidden for view mode');
    }
    
    // Change modal title
    document.getElementById('product-modal-title').textContent = 'Ver Producto';
}

function editProduct(productId) {
    console.log('Opening product in edit mode:', productId);
    openProductModal(productId);
    
    // Ensure form is editable
    enableAllFormFields();
    
    // Show submit button
    const form = document.getElementById('productForm');
    const submitBtn = form.querySelector('button[type="submit"]');
    if (submitBtn) {
        submitBtn.style.display = 'inline-block';
        submitBtn.textContent = 'Actualizar Producto';
        console.log('Submit button shown and configured for edit mode');
    }
    
    // Change modal title
    document.getElementById('product-modal-title').textContent = 'Editar Producto';
}

async function deleteProduct(productId) {
    if (confirm('¿Está seguro de que desea eliminar este producto?')) {
        try {
            await apiRequest(`/productos/${productId}`, { method: 'DELETE' });
            showNotification('Producto eliminado exitosamente', 'success');
            loadProducts();
            loadDashboardStats();
        } catch (error) {
            showNotification('Error al eliminar el producto', 'error');
        }
    }
}

// Funciones de proveedores
function editSupplier(supplierId) {
    openSupplierModal(supplierId);
}

async function deleteSupplier(supplierId) {
    if (confirm('¿Está seguro de que desea eliminar este proveedor?')) {
        try {
            await apiRequest(`/proveedores/${supplierId}`, { method: 'DELETE' });
            showNotification('Proveedor eliminado exitosamente', 'success');
            loadSuppliers();
            loadDashboardStats();
        } catch (error) {
            showNotification('Error al eliminar el proveedor', 'error');
        }
    }
}

// Búsqueda de productos
function searchProducts() {
    loadProducts();
}

// Refresh stock alerts
function refreshStockAlerts() {
    loadStockAlerts();
}

// Utilidades
function showLoading(show) {
    const overlay = document.getElementById('loadingOverlay');
    overlay.style.display = show ? 'flex' : 'none';
}

function showNotification(message, type = 'info') {
    // Crear elemento de notificación
    const notification = document.createElement('div');
    notification.className = `notification notification-${type}`;
    notification.textContent = message;
    
    // Estilos de la notificación
    notification.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        padding: 1rem 1.5rem;
        border-radius: 8px;
        color: white;
        font-weight: 500;
        z-index: 9999;
        opacity: 0;
        transform: translateX(100%);
        transition: all 0.3s ease;
    `;
    
    // Colores según el tipo
    const colors = {
        success: '#10b981',
        error: '#ef4444',
        warning: '#f59e0b',
        info: '#3b82f6'
    };
    
    notification.style.backgroundColor = colors[type] || colors.info;
    
    document.body.appendChild(notification);
    
    // Animar entrada
    setTimeout(() => {
        notification.style.opacity = '1';
        notification.style.transform = 'translateX(0)';
    }, 100);
    
    // Remover después de 3 segundos
    setTimeout(() => {
        notification.style.opacity = '0';
        notification.style.transform = 'translateX(100%)';
        setTimeout(() => {
            document.body.removeChild(notification);
        }, 300);
    }, 3000);
}

function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

// Cerrar modal al hacer clic fuera
window.onclick = function(event) {
    const categoryModal = document.getElementById('categoryModal');
    const supplierModal = document.getElementById('supplierModal');
    const productModal = document.getElementById('productModal');
    
    if (event.target === categoryModal) {
        closeCategoryModal();
    }
    if (event.target === supplierModal) {
        closeSupplierModal();
    }
    if (event.target === productModal) {
        closeProductModal();
    }
}
