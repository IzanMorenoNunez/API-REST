# API REST - Conversor de Monedas (Spring Boot + JWT)

Proyecto base para la práctica de Programación de Servicios y Procesos.

## Tecnologías
- Java 21
- Spring Boot 3
- Spring Web
- Spring Security
- JWT (jjwt)
- Spring Data JPA
- H2 (persistencia en fichero)
- Springdoc OpenAPI (Swagger)

## Arquitectura
- `controller`: endpoints HTTP
- `service`: lógica de negocio
- `repository`: acceso a datos
- `model`: entidades JPA
- `security`: JWT + filtro
- `dto`: modelos request/response
- `exception`: manejo global de errores

## Requisitos previos
- JDK 21
- Maven 3.9+

## Cómo ejecutar
1. Compilar:
   ```bash
   mvn clean package
   ```
2. Ejecutar:
   ```bash
   mvn spring-boot:run
   ```
3. Swagger:
   - http://localhost:8080/swagger-ui/index.html
4. Interfaz web visual:
   - http://localhost:8080/

## Autenticación
### Registrar usuario
`POST /api/auth/register`
```json
{
  "name": "Izan",
  "email": "izan@example.com",
  "password": "123456"
}
```

### Login
`POST /api/auth/login`
```json
{
  "email": "izan@example.com",
  "password": "123456"
}
```

Respuesta:
```json
{
  "token": "<JWT_TOKEN>"
}
```

Enviar en endpoints protegidos:
`Authorization: Bearer <JWT_TOKEN>`

## Endpoints CRUD de conversiones
- `GET /api/conversions` (público)
- `GET /api/conversions/{id}` (público)
- `POST /api/conversions` (protegido)
- `PUT /api/conversions/{id}` (protegido)
- `DELETE /api/conversions/{id}` (protegido)

## Interfaz visual incluida
- Selector de moneda origen/destino.
- Cálculo automático en pantalla (`importe * tasa`).
- Registro y login desde la propia interfaz.
- Guardado de conversión con token JWT.

## Recurso principal: CurrencyConversion
Campos:
- `id`
- `sourceCurrency` (ISO 4217, 3 letras, ej. `EUR`)
- `targetCurrency` (ISO 4217, 3 letras, ej. `USD`)
- `sourceAmount`
- `exchangeRate`
- `convertedAmount` (calculado automáticamente)
- `conversionDate`
- `ownerEmail`

### Ejemplo creación de conversión
`POST /api/conversions`
```json
{
  "sourceCurrency": "EUR",
  "targetCurrency": "USD",
  "sourceAmount": 150.00,
  "exchangeRate": 1.0825
}
```

## Notas importantes
- Las contraseñas se guardan con hash BCrypt, nunca en texto plano.
- `POST`, `PUT` y `DELETE` requieren JWT.
- `PUT` y `DELETE` solo los puede hacer el usuario propietario de la conversión.
- La cantidad convertida se calcula en servidor: `sourceAmount * exchangeRate`.
- Base de datos H2 en fichero: `./data/apirestdb`.

## Para la entrega
- Subir el proyecto al repositorio Git.
- Preparar una página (Google Sites o similar) con:
  - tecnologías
  - diagrama simple de arquitectura
  - lista de endpoints
  - explicación del sistema de autenticación
  - colección Postman
