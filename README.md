# 🍴 Restaurant Management System (RMS)

A full-fledged **Restaurant Management System** built with **Spring Boot** and **AWS cloud services** to streamline and automate restaurant operations such as **table reservations, menu browsing, order management, and billing**.

This project was developed by a team of 9 interns under my leadership, with a strong focus on **scalability, security, and cloud-native architecture**.

---

## 🚀 Features

- **User Authentication & Role-Based Access**
    - Secure login with **AWS Cognito** and **JWT-based access control**
    - Roles: **Admin, Staff, Customer**

- **Menu Management**
    - CRUD operations for food items
    - Dynamic updates for availability

- **Table Reservation System**
    - Real-time reservation tracking
    - Prevents double-booking

- **Order Placement & Tracking**
    - Customers can browse menu and place orders
    - Staff can manage and update order status

- **Billing & Order History**
    - Automated bill generation
    - Track previous orders and payments

- **Robust APIs**
    - RESTful endpoints via **Spring Boot + API Gateway**
    - Input validation and exception handling

---

## 🛠️ Tech Stack

**Backend:**
- Java, Spring Boot, Spring Data JPA, Spring Security
- JWT for authentication & role-based access

**Database:**
- AWS DynamoDB (NoSQL)
- MySQL / PostgreSQL (for relational setup, optional)

**Cloud Services (AWS):**
- **AWS Lambda** → Serverless execution for lightweight operations
- **AWS Cognito** → Secure user authentication
- **AWS DynamoDB** → NoSQL database storage
- **AWS API Gateway** → Endpoint management
- **AWS S3** → Static file/resource storage

**Build & Tools:**
- Maven
- Postman (API testing)
- IntelliJ IDEA / VS Code

**Deployment:**
- Hosted locally during development
- Deployable on AWS or Kubernetes cluster

---

## 🧠 Learning Highlights

- Built **clean architecture** with a modular and scalable approach
- Implemented **JWT-based authentication** and role-based security policies
- Practiced both **monolithic and microservices architecture**
- Designed REST APIs following industry standards
- Integrated **AWS services** for real-world, production-like deployment
- Gained experience in **team leadership**, task delegation, and cross-functional collaboration

---

## ⚙️ Installation & Setup

### 1️⃣ Clone the Repository
```bash
git clone https://github.com/rm2372/Restaurant-management-system.git
cd Restaurant-management-system

2️⃣ Configure Database
For DynamoDB (AWS)
Update application.yml with your AWS credentials:
aws:
  accessKey: YOUR_AWS_ACCESS_KEY
  secretKey: YOUR_AWS_SECRET_KEY
  region: YOUR_REGION
  
For MySQL/PostgreSQL
Update application.properties:

properties

spring.datasource.url=jdbc:mysql://localhost:3306/rms
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.hibernate.ddl-auto=update

3️⃣ Build the Project
bash
Copy
Edit
mvn clean install

4️⃣ Run the Application
bash
Copy
Edit
mvn spring-boot:run

5️⃣ Access APIs
Base URL (local): http://localhost:8080/api

Swagger UI (if enabled): http://localhost:8080/swagger-ui.html


📂 Project Structure
Restaurant-management-system
│── src/main/java/com/rms/...
│   ├── config/         # Security & AWS Configurations
│   ├── controller/     # REST Controllers
│   ├── dto/            # Data Transfer Objects
│   ├── entity/         # Database Entities
│   ├── repository/     # JPA Repositories
│   ├── service/        # Business Logic
│   └── exception/      # Exception Handling
│
│── src/main/resources/
│   ├── application.yml / application.properties
│   └── static/         # Static resources (if any)
│
└── pom.xml             # Maven Dependencies
