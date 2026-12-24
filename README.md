# Cross-Application-REST-API
* **Student ID:** 73176

* **Partner's student ID:** 73484

* **Deployed application:** https://cross-app-73176.onrender.com

* **Partner's deployed application:** https://cross-application-rest-api-ti3j.onrender.com

* **Partner's GitHub repository:** https://github.com/vistula-team-project-73484/Cross-Application-REST-API

## Description of the application

A product management application built with Java, Spring Boot and Vaadin. It provides create, read, update and delete operations for its own products, stored in a Neon PostgreSQL database, and exposes them through a REST API. Its backend also retrieves partner's products through their REST API and displays them separately as external products. If the partner API is unavailable, local product features remain available.

## REST API documentation

Base URL: `https://cross-app-73176.onrender.com`

| Method | Path | Description | Status |
|---|---|---|---|
| GET | `/api/products` | List products | 200 |
| GET | `/api/products/{id}` | Get one product | 200, 404 |
| POST | `/api/products` | Create product | 201, 400 |
| PUT | `/api/products/{id}` | Update product | 200, 400, 404 |
| DELETE | `/api/products/{id}` | Delete product | 204, 404 |
| GET | `/api/info` | Get application information | 200 |

Example Request:

```http
POST /api/products
Content-Type: application/json

{"name":"Desk Lamp","description":"LED, adjustable","price":24.99,"stock":12}
```

Example Response:

```
{"id":1,"name":"Wireless Headphones","description":"Bluetooth, black","price":49.99,"stock":20}
```

Example `/api/info` Response:

```
{"studentId":"73176","applicationName":"Cross-Application-REST-API","version":"1.0.0"}
```

## Architecture diagram showing both applications, their databases and API communication

```mermaid
flowchart LR
  U[Browser] --> A[Application 73176]
  A --> DA[(Neon PostgreSQL)]
  B[Application 73484] --> DB[(Partner database)]
  A -- GET /api/products --> B
  B -- GET /api/products --> A
```

## Instructions for running the application locally

Requires JDK 21 or newer.

```
git clone https://github.com/vistula-team-project-73176/Cross-Application-REST-API
cd Cross-Application-REST-API
$env:PARTNER_API_URL="https://cross-application-rest-api-ti3j.onrender.com"
.\mvnw.cmd spring-boot:run
```

Open http://localhost:8080. Set `DB_URL`, `DB_USER` and `DB_PASSWORD` in your environment if you want to connect to Neon locally.

## Screenshots demonstrating both local and external data.
### Local & External Products
<img width="947" height="438" alt="image" src="https://github.com/user-attachments/assets/894e3b34-9482-4584-8830-2850adc16448" />

### REST API Response
<img width="586" height="503" alt="image" src="https://github.com/user-attachments/assets/d9f641f8-8382-4f47-8cca-00e78cef5a71" />

### Partner API unavailable
<img width="460" height="427" alt="Screenshot 2026-12-24 142217" src="https://github.com/user-attachments/assets/45d402cb-8fd6-4c72-b921-50e50fbaf6ea" />
