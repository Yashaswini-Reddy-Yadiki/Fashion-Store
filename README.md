# 🛍️ FashionStore · Full-Stack Fashion E-Commerce Application

[![Java](https://img.shields.io/badge/Java-17-orange)](https://www.oracle.com/java/)
[![JSP](https://img.shields.io/badge/JSP-3.1-blue)](https://jakarta.ee/specifications/pages/)
[![Servlet](https://img.shields.io/badge/Jakarta_Servlets-6.0-green)](https://jakarta.ee/specifications/servlet/)
[![MySQL](https://img.shields.io/badge/Database-MySQL%20Compatible-blue)](https://www.mysql.com/)
[![Maven](https://img.shields.io/badge/Build-Maven-red)](https://maven.apache.org/)
[![Docker](https://img.shields.io/badge/Container-Docker-2496ED)](https://www.docker.com/)
[![Render](https://img.shields.io/badge/Deployed-Render-46E3B7)](https://render.com/)

A full-stack fashion e-commerce web application developed using **Java, Servlets, JSP, JDBC and MySQL**. FashionStore provides a seamless online shopping experience with product discovery, search and filtering, user authentication, shopping cart management, checkout, order management and wishlist functionality.

🔗 **Live Application:** [Visit FashionStore](https://fashion-store-mzs2.onrender.com/)

💻 **GitHub Repository:** [FashionStore Source Code](https://github.com/Yashaswini-Reddy-Yadiki/Fashion-Store)

---

## 🌟 Features & Capabilities

### 01. Dynamic Product Discovery

- Dynamic product listing retrieved from the database.
- Browse products across different fashion categories.
- Dedicated product details pages.
- Product images, descriptions, colours and pricing.
- Search products using keywords.

### 02. Advanced Product Filtering

- Filter products by category.
- Filter by colour and size.
- Set minimum and maximum price ranges.
- Filter products based on stock availability.
- Sort products by newest arrivals, price and product name.

### 03. User Authentication & Profile Management

- User registration with input validation.
- Secure login and logout functionality.
- Password hashing using BCrypt.
- Session-based user authentication.
- User profile management.
- Protected application routes.

### 04. Shopping Cart Management

- Add products to the shopping cart.
- Update product quantities.
- Remove products from the cart.
- Calculate cart subtotal dynamically.
- Associate shopping carts with authenticated users.
- Maintain cart item relationships using database foreign keys.

### 05. Checkout & Order Management

- Checkout with Cash on Delivery (COD).
- Shipping information management.
- Unique order number generation.
- Order placement and confirmation.
- Store individual order items.
- View previous orders.
- View detailed order information.
- Maintain order status and shipping details.

### 06. Wishlist Management

- Add and remove products from the wishlist.
- View saved wishlist items.
- Maintain wishlist information for users.

---

## 🛠️ Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Java 17 |
| Backend | Java Servlets |
| Presentation Layer | JSP |
| Database Connectivity | JDBC |
| Database | MySQL / TiDB Cloud |
| Frontend | HTML5, CSS3, JavaScript |
| Styling | Custom CSS |
| Architecture | MVC Architecture |
| Design Pattern | DAO Pattern |
| Application Server | Apache Tomcat 10.1 |
| Build Tool | Apache Maven |
| IDE | Eclipse |
| Password Security | BCrypt |
| Containerization | Docker |
| Version Control | Git & GitHub |
| Cloud Application Hosting | Render |

---

## 🏗️ Application Architecture

FashionStore follows the **Model-View-Controller (MVC)** architectural pattern with a layered approach to separate presentation, request handling and database operations.

### Request Processing Flow

```text
             CUSTOMER
                 |
                 v
              BROWSER
                 |
                 v
             JSP VIEWS
                 |
                 v
          JAVA SERVLETS
            (Controller)
                 |
                 v
            DAO LAYER
                 |
                 v
          JDBC CONNECTION
                 |
                 v
             DATABASE
                 |
                 v
          RESULT / RESPONSE
                 |
                 v
              BROWSER
```

### Architectural Components

- **Model:** Represents application data and business entities.
- **View:** JSP pages responsible for displaying information.
- **Controller:** Servlets process HTTP requests and coordinate application operations.
- **DAO:** Handles database operations and separates SQL logic from controllers.
- **Database:** Stores users, products, categories, carts, orders and related records.

---

## 🗄️ Database Design

The application uses a relational database with nine tables.

| Table | Responsibility |
|---|---|
| users | Stores registered customer information |
| categories | Maintains product categories |
| products | Stores product information and pricing |
| product_variants | Manages product sizes and stock |
| carts | Maintains customer shopping carts |
| cart_items | Stores products added to carts |
| orders | Stores customer order information |
| order_items | Stores individual products in each order |
| wishlist_items | Stores customers' saved products |

### Key Database Relationships

- One user can have one shopping cart.
- One cart can contain multiple cart items.
- One product can have multiple product variants.
- One product belongs to a category.
- One user can place multiple orders.
- One order can contain multiple order items.
- Cart items and order items reference product variants.

---

## 📂 Project Structure

```text
FashionStore/
│
├── docs/
│   ├── README.md
│   ├── architecture.md
│   ├── database.md
│   └── controller-dao-interaction.md
│
├── src/
│   └── main/
│       ├── java/
│       │   ├── controller/
│       │   ├── dao/
│       │   ├── dao/impl/
│       │   ├── model/
│       │   ├── filter/
│       │   └── util/
│       │
│       ├── resources/
│       │
│       └── webapp/
│           ├── WEB-INF/
│           │   ├── views/
│           │   └── web.xml
│           │
│           ├── assets/
│           │   ├── css/
│           │   ├── js/
│           │   └── images/
│           │
│           └── index.html
│
├── Dockerfile
├── .dockerignore
├── .gitignore
└── pom.xml
```

---

## ⚙️ Running the Project Locally

### Prerequisites

Install the following:

- JDK 17 or later compatible JDK.
- Apache Maven.
- MySQL Server.
- Apache Tomcat 10.1.
- Eclipse IDE.

### 1. Clone the repository

```bash
git clone https://github.com/Yashaswini-Reddy-Yadiki/Fashion-Store.git
```

### 2. Open the project

Import the cloned project into Eclipse as an existing Maven project.

### 3. Configure database connectivity

Provide these environment variables:

```text
FASHIONSTORE_DB_URL=jdbc:mysql://localhost:3306/fashion_store
FASHIONSTORE_DB_USER=your_database_username
FASHIONSTORE_DB_PASSWORD=your_database_password
```

Alternatively, configure the database through a local `db.properties` file.

### 4. Build the application

```bash
mvn clean package
```

The generated WAR file will be available inside:

```text
target/FashionStore-0.0.1-SNAPSHOT.war
```

### 5. Run using Apache Tomcat

Deploy the generated WAR file to Apache Tomcat 10.1 and start the server.

---

## ☁️ Cloud Deployment

FashionStore is deployed using Docker and Render.

| Component | Platform |
|---|---|
| Source Code Management | GitHub |
| Application Hosting | Render |
| Application Runtime | Apache Tomcat |
| Containerization | Docker |
| Cloud Database | TiDB Cloud |

### Deployment Workflow

```text
       LOCAL DEVELOPMENT
               |
               v
             GIT
               |
               v
            GITHUB
               |
               v
         RENDER BUILD
               |
               v
          DOCKER IMAGE
               |
               v
         APACHE TOMCAT
               |
               v
        LIVE APPLICATION
               |
               v
        TIDB CLOUD DATABASE
```

The application connects to TiDB Cloud using JDBC and environment-based database configuration.

---

## 🔐 Security Considerations

- Password hashing using BCrypt.
- PreparedStatement for parameterized SQL operations.
- Session-based authentication.
- Authentication checks for protected operations.
- Environment variables for sensitive database configuration.
- Git and Docker ignore rules to prevent sensitive configuration files from being included in deployments.

---

## 🎯 Project Objectives

- Develop a complete customer-facing fashion e-commerce application.
- Understand real-world Java web application development.
- Implement MVC architecture and DAO design pattern.
- Design and maintain relational database relationships.
- Integrate Java Servlets with MySQL using JDBC.
- Implement secure user authentication and session handling.
- Deploy a Java web application using Docker and cloud hosting.

---

## 🚀 Future Enhancements

- Online payment gateway integration.
- Admin dashboard for inventory and product management.
- Email notifications for order confirmation.
- Product reviews and ratings.
- Improved order tracking.
- Product recommendations.
- Enhanced mobile shopping experience.

---

## 👩‍💻 Developer

Developed as a full-stack Java web development project, covering frontend development, backend implementation, database design, version control and cloud deployment.

🔗 **Live Demo:** https://fashion-store-mzs2.onrender.com/

💻 **Source Code:** https://github.com/Yashaswini-Reddy-Yadiki/Fashion-Store

---

⭐ If you find this project interesting, feel free to explore the source code and live application.
