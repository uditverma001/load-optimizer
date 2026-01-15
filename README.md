# SmartLoad Optimizer – Teleport Take-Home Assignment

This microservice computes all Pareto-optimal load combinations for a truck,
based on weight, volume, time-window constraints, hazmat rules, and route normalization.

---

## 🔧 Tech Stack

- Java 21
- Spring Boot 3.2.2
- Maven
- Docker
- Lombok

---

## 🧠 Core Features

### ✔ Full Bitmask Subset Search

Evaluates up to 4 million combinations efficiently.

### ✔ Constraints Applied

- Weight limit
- Volume limit
- Time window (must not overlap)
- Hazmat isolation (hazmat orders must ship alone)
- Route normalization ("LA" == "Los Angeles", etc.)

### ✔ Pareto Frontier

Returns all non-dominated solutions based on:

- Total revenue
- Weight utilization
- Volume utilization

---

## 🚀 Running the Service

### 1. Build locally

mvn clean package

### 2. Run locally

mvn spring-boot:run

### 3. Docker Build

docker build -t load-optimizer .

### 4. Docker Run

docker run -p 8080:8080 load-optimizer

---

## 📡 API

### `POST /optimize`

Example request:

```json
{
  "truck": {
    "id": "T1",
    "maxWeightLbs": 45000,
    "maxVolumeCuft": 3000
  },
  "orders": []
}
```
