# E-Commerce Platform

A Java-based e-commerce web application built using **Java Servlets, JSP, JDBC, MySQL, and Apache Tomcat**, with a separate **Java Swing desktop admin panel**.

## Features

### User Features

- User registration with name, email, password, address, and role selection
- User and Admin login
- Session-based authentication
- Product dashboard with category filtering
- Product images, prices, and stock availability
- Add products to cart
- Increase, decrease, and remove cart items
- View cart total and item subtotals
- Checkout and order creation
- View order history with order details, status, payment status, and purchased products
- Logout functionality

### Admin Features

- Admin authentication with employee code validation
- Web-based admin dashboard
- Add and manage product categories
- Add products with images
- Update product details
- Delete products
- Manage product stock and prices
- Separate Java Swing desktop administration panel
- Desktop CRUD operations for categories and products

## Screenshots

### Login Page

User login interface with support for normal user and administrator login.

![Login Page](jspFrontend/screenshots/login.png)

### Registration Page

User registration page with role selection and administrator employee-code validation.

![Register Page](jspFrontend/screenshots/register.png)

### Product Dashboard

Displays products grouped by category with product images, prices, stock availability, category filtering, and cart navigation.

![Product Dashboard](jspFrontend/screenshots/dashboard.png)

### Shopping Cart

Displays selected products with quantities, subtotals, total price, and quantity management controls.

![Shopping Cart](jspFrontend/screenshots/cart.png)

### Order History

Displays previous orders with order ID, date, status, payment status, total amount, and purchased products.

![Order History](jspFrontend/screenshots/order_history.png)

## Tech Stack

- **Backend:** Java, Jakarta Servlets, JDBC
- **Frontend:** JSP, HTML, CSS, JavaScript
- **Database:** MySQL
- **Web Server:** Apache Tomcat
- **Desktop Admin:** Java Swing

## Architecture

### Web Application

```text
Browser
   ↓
JSP / HTML / CSS / JavaScript
   ↓
Jakarta Servlets
   ↓
JDBC
   ↓
MySQL