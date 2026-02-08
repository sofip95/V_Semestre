# Guía Paso a Paso: Ejecutar Pruebas CRUD en Postman

## Preparación Inicial

### 1. Configurar Entorno
1. Abrir Postman
2. Click "Environments" → "Create Environment"
3. Nombre: **"Local Development"**
4. Agregar variables:
   ```
   base_url: http://localhost:8080/api/v1
   seller_id: (dejar vacío, se llenará automáticamente)
   product_id: (dejar vacío, se llenará automáticamente)
   ```
5. Guardar y seleccionar este entorno

### 2. Crear Collection
1. Click "New" → "Collection"
2. Nombre: **"Tienda Online API - CRUD Básico"**
3. En la pestaña "Authorization": seleccionar "No Auth"
4. En "Pre-request Script" (opcional): agregar headers comunes
5. Guardar

## Orden de Ejecución de Pruebas

**IMPORTANTE: Ejecutar las pruebas en este orden específico para mantener la integridad de datos**

### FASE 1: Sellers - Casos Exitosos

#### Test 1: Crear Vendedor (201 Created)
```http
POST {{base_url}}/sellers
Content-Type: application/json

{
  "name": "María González Tech",
  "email": "maria.gonzalez@techstore.com",
  "phone": "+57-300-1234567",
  "address": "Carrera 15 #23-45, Bogotá, Colombia"
}
```
**Tests a agregar:**
```javascript
pm.test('Status code is 201', () => pm.response.to.have.status(201));
pm.test('Response has id', () => pm.expect(pm.response.json().id).to.be.a('number'));
pm.test('Email matches', () => pm.expect(pm.response.json().email).to.eql('maria.gonzalez@techstore.com'));
pm.environment.set('seller_id', pm.response.json().id);
```

#### Test 4: Obtener Vendedor por ID (200 OK)
```http
GET {{base_url}}/sellers/{{seller_id}}
```
**Tests:**
```javascript
pm.test('Status code is 200', () => pm.response.to.have.status(200));
pm.test('Response has seller data', () => {
  const seller = pm.response.json();
  pm.expect(seller.id).to.be.a('number');
  pm.expect(seller.name).to.be.a('string');
  pm.expect(seller.email).to.be.a('string');
});
```

#### Test 6: Obtener Todos los Vendedores (200 OK)
```http
GET {{base_url}}/sellers
```
**Tests:**
```javascript
pm.test('Status code is 200', () => pm.response.to.have.status(200));
pm.test('Response is array', () => pm.expect(pm.response.json()).to.be.an('array'));
pm.test('Array has at least one seller', () => pm.expect(pm.response.json().length).to.be.at.least(1));
```

#### Test 7: Actualizar Vendedor (200 OK)
```http
PUT {{base_url}}/sellers/{{seller_id}}
Content-Type: application/json

{
  "name": "María González Tech Store",
  "phone": "+57-300-9999999"
}
```
**Tests:**
```javascript
pm.test('Status code is 200', () => pm.response.to.have.status(200));
pm.test('Name was updated', () => pm.expect(pm.response.json().name).to.eql('María González Tech Store'));
pm.test('Phone was updated', () => pm.expect(pm.response.json().phone).to.eql('+57-300-9999999'));
pm.test('Email unchanged', () => pm.expect(pm.response.json().email).to.eql('maria.gonzalez@techstore.com'));
```

### FASE 2: Products - Casos Exitosos

#### Test 10: Crear Producto (201 Created)
```http
POST {{base_url}}/products
Content-Type: application/json

{
  "name": "Laptop ASUS VivoBook 15",
  "description": "Laptop con procesador Intel Core i5, 8GB RAM, 256GB SSD",
  "price": 2150000.00,
  "stock": 15,
  "sellerId": {{seller_id}}
}
```
**Tests:**
```javascript
pm.test('Status code is 201', () => pm.response.to.have.status(201));
pm.test('Response has id', () => pm.expect(pm.response.json().id).to.be.a('number'));
pm.test('Name matches', () => pm.expect(pm.response.json().name).to.eql('Laptop ASUS VivoBook 15'));
pm.test('Price matches', () => pm.expect(pm.response.json().price).to.eql(2150000.00));
pm.environment.set('product_id', pm.response.json().id);
```

#### Test 13: Obtener Producto por ID (200 OK)
```http
GET {{base_url}}/products/{{product_id}}
```

#### Test 15: Obtener Todos los Productos (200 OK)
```http
GET {{base_url}}/products
```

#### Test 16: Actualizar Producto (200 OK)
```http
PUT {{base_url}}/products/{{product_id}}
Content-Type: application/json

{
  "name": "Laptop ASUS VivoBook 15 Pro",
  "price": 2500000.00,
  "stock": 20
}
```

### FASE 3: Casos de Error (400, 404)

#### Test 2: Crear Vendedor - Email Duplicado (400 Bad Request)
```http
POST {{base_url}}/sellers
Content-Type: application/json

{
  "name": "Otro Vendedor",
  "email": "maria.gonzalez@techstore.com",
  "phone": "+57-300-9876543"
}
```

#### Test 3: Crear Vendedor - Datos Inválidos (400 Bad Request)
```http
POST {{base_url}}/sellers
Content-Type: application/json

{
  "name": "",
  "email": "email-invalido",
  "phone": "+57-300-1111111"
}
```

#### Test 5: Obtener Vendedor - No Encontrado (404 Not Found)
```http
GET {{base_url}}/sellers/99999
```

#### Test 11: Crear Producto - Vendedor Inexistente (400 Bad Request)
```http
POST {{base_url}}/products
Content-Type: application/json

{
  "name": "Producto Test",
  "description": "Descripción test",
  "price": 100000.00,
  "stock": 10,
  "sellerId": 99999
}
```

#### Test 12: Crear Producto - Datos Inválidos (400 Bad Request)
```http
POST {{base_url}}/products
Content-Type: application/json

{
  "name": "",
  "price": -1000,
  "stock": -5,
  "sellerId": {{seller_id}}
}
```

#### Test 14: Obtener Producto - No Encontrado (404 Not Found)
```http
GET {{base_url}}/products/99999
```

### FASE 4: Integridad Referencial y Eliminación

#### Test 22: Intentar Eliminar Vendedor con Productos (409 Conflict)
```http
DELETE {{base_url}}/sellers/{{seller_id}}
```
**Resultado esperado: 409** porque el vendedor tiene productos asociados

#### Test 19: Eliminar Producto (204 No Content)
```http
DELETE {{base_url}}/products/{{product_id}}
```

#### Test 20: Intentar Eliminar Producto Ya Eliminado (404 Not Found)
```http
DELETE {{base_url}}/products/{{product_id}}
```

#### Test 23: Eliminar Vendedor sin Productos (204 No Content)
```http
DELETE {{base_url}}/sellers/{{seller_id}}
```
**Solo después de eliminar todos sus productos**

#### Test 24: Intentar Eliminar Vendedor Ya Eliminado (404 Not Found)
```http
DELETE {{base_url}}/sellers/{{seller_id}}
```

## Automatización con Newman (CLI)

### Exportar y ejecutar con Newman
```bash
# Instalar Newman
npm install -g newman

# Exportar collection y environment desde Postman
# Ejecutar todas las pruebas
newman run "Tienda-Online-CRUD.postman_collection.json" \
  -e "Local-Development.postman_environment.json" \
  --reporters cli,html \
  --reporter-html-export results.html
```

## Validaciones Clave por Endpoint

### Sellers Controller
- **POST /sellers (201)**: ID generado, email único, timestamps creados
- **POST /sellers (400)**: Email duplicado, campos vacíos, formato inválido
- **GET /sellers/{id} (200)**: Datos completos del vendedor
- **GET /sellers/{id} (404)**: ID inexistente
- **GET /sellers (200)**: Array de vendedores, mínimo 1 elemento
- **PUT /sellers/{id} (200)**: Solo campos enviados actualizados, email sin cambios
- **PUT /sellers/{id} (404)**: ID inexistente para actualizar
- **PUT /sellers/{id} (400)**: Datos inválidos en actualización
- **DELETE /sellers/{id} (409)**: Vendedor con productos asociados
- **DELETE /sellers/{id} (204)**: Vendedor sin productos eliminado
- **DELETE /sellers/{id} (404)**: ID inexistente para eliminar

### Products Controller  
- **POST /products (201)**: ID generado, vendedor válido, timestamps creados
- **POST /products (400)**: Vendedor inexistente, precio negativo, stock negativo
- **GET /products/{id} (200)**: Datos completos del producto
- **GET /products/{id} (404)**: ID inexistente
- **GET /products (200)**: Array de productos, mínimo 1 elemento
- **PUT /products/{id} (200)**: Solo campos enviados actualizados, sellerId sin cambios
- **PUT /products/{id} (404)**: ID inexistente para actualizar
- **PUT /products/{id} (400)**: Datos inválidos en actualización
- **DELETE /products/{id} (204)**: Producto eliminado exitosamente
- **DELETE /products/{id} (404)**: ID inexistente para eliminar

## Tips para Debugging
- Verificar que la aplicación esté ejecutándose en `http://localhost:8080`
- Revisar logs de la aplicación para errores de validación
- Usar `console.log(pm.response.json())` en Tests para debugging
- Verificar que las variables de entorno se actualicen correctamente
- Confirmar que Content-Type sea `application/json` para POST/PUT