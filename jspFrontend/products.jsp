

<%@ page import="java.util.*" %>
<%
Map<Integer, Integer> cartCountMap =
    (Map<Integer, Integer>) session.getAttribute("cart");

int cartCount = 0;

if (cartCountMap != null) {
    for (Integer qty : cartCountMap.values()) {
        cartCount += qty;
    }
}
%>
<%
String userName =
    (String) session.getAttribute(
        "userName"
    );
%>
<!DOCTYPE html>
<html>
<head>
<title>E-commerce Platform</title>

<style>
body {
    font-family: Arial, sans-serif;
    margin: 0;
    background-color: #f3f3f3;
}

/* 🔷 Header */
.header {
    background-color: #232f3e;
    color: white;
    padding: 15px 30px;
    display: flex;
    align-items: center;
    text-align: center;
    justify-content: space-between;
}

.header-left {
    font-size: 22px;
    font-weight: bold;
}

.header-center select {
    padding: 6px;
    border-radius: 4px;
}

.header-right a {
    align-self: self-end;
    margin-left: auto;
    color: white;
    text-decoration: none;
    font-size: 20px;
}

select{
    width: 80%;
    height: 30px;
    border-radius: 5px;
    padding: 5px;
}

/* 🔷 Category section */
.category {
    padding: 20px 30px;
    margin: 5px 10px;
    box-shadow: 0 2px 8px rgba(0,0,0,0.1);
    border-bottom: 1px solid #232f3e;
    
}

.category h2 {
    margin-bottom: 10px;
    color: #232f3e;
    background-color: rgb(144, 208, 214);
    padding: 5px;
}

/* 🔷 Products row */
.products {
    display: flex;
    gap: 20px;

    overflow-x: auto;
    overflow-y: hidden;

    padding-bottom: 10px;

    scroll-behavior: smooth;
}

/* 🔷 Product card */
.card {
    background-color: white;
    border-radius: 8px;
    padding: 12px;
    width: 200px;
    text-align: center;
    box-shadow: 0 2px 8px rgba(0,0,0,0.1);
    transition: transform 0.2s;
    flex-shrink: 0;
}

.card:hover {
    transform: scale(1.05);
}

.card img {
    width: 160px;
    height: 160px;
    object-fit: cover;
    margin-bottom: 10px;
}

.card h4 {
    margin: 5px 0;
}

.price {
    color: #b12704;
    font-weight: bold;
}

.stock {
    font-size: 13px;
    margin: 5px 0;
}

.in-stock {
    color: green;
}

.out-stock {
    color: red;
}

button {
    background-color: #ffd814;
    border: none;
    padding: 8px;
    border-radius: 4px;
    cursor: pointer;
    margin-top: 5px;
}

button:hover {
    background-color: #f7ca00;
}
.floating-buttons {

    position: fixed;

    bottom: 20px;

    right: 20px;

    display: flex;

    flex-direction: column;

    gap: 12px;

    z-index: 1000;
}

.cart-button {

    background-color: #232f3e;

    color: white;

    padding: 14px 20px;

    border-radius: 30px;

    text-decoration: none;

    font-weight: bold;

    box-shadow: 0 2px 10px rgba(0,0,0,0.3);

    text-align: center;
}

.cart-button:hover {

    background-color: #37475a;
}
</style>
</head>

<body>

<!-- 🔷 HEADER -->
<div class="header">
    <div class="header-left">

    <h1>E-Commerce Platform</h1>
    <form method="get" action="">
            <select name="category" onchange="this.form.submit() ">

                <option value="">All</option>

                <%
                List<String> categories = (List<String>) request.getAttribute("categories");
                String selected = request.getParameter("category");

                if (categories != null) {
                    for (String cat : categories) {
                %>

                    <option value="<%= cat %>"
                        <%= cat.equals(selected) ? "selected" : "" %>>
                        <%= cat %>
                    </option>

                <%
                    }
                }
                %>

            </select>
        </form>

    </div>
        

    <div class="header-right">
        <a href="logout.jsp"
   style="
   color:white;
   text-decoration:none;
   background:crimson;
   padding:10px 15px;
   border-radius:6px;">

   Logout

</a>
    </div>

</div>

<h1>

    Welcome
    <%= userName %>

</h1>

<!-- 🔷 PRODUCTS -->

<%
Map<String, List<Map<String, String>>> data =
    (Map<String, List<Map<String, String>>>) request.getAttribute("products");
%>

<% if (data == null || data.isEmpty()) { %>

    <h3 style="padding:20px;">No products found</h3>

<% } else { %>

    <% for (String category : data.keySet()) { %>

        <div class="category">
            <h2><%= category %></h2>

            <div class="products">

<%
List<Map<String, String>> products = data.get(category);

if (products == null || products.isEmpty()) {
%>

    <p>No products in this category</p>

<%
} else {

    for (Map<String, String> p : products) {
%>

        <div class="card">

            <img src="<%= p.get("image") != null ? p.get("image") : "images/default.png" %>">

            <h4><%= p.get("name") %></h4>

            <p class="price">Rs. <%= p.get("price") %></p>

            <%
            int stock = 0;
            try {
                stock = Integer.parseInt(p.get("stock"));
            } catch (Exception e) {}
            %>

            <p class="stock <%= stock > 0 ? "in-stock" : "out-stock" %>">
                <%= stock > 0 ? "In Stock" : "Out of Stock" %>
            </p>

            <form action="cart" method="post">
    
    <input type="hidden"
           name="productId"
           value="<%= p.get("id") %>">

    <button type="submit">
        Add to Cart
    </button>

</form>



        </div>
        

<%
    }
}
%>

            </div>
        </div>

    <% } %>

<% } %>
<div class="floating-buttons">

    <a href="cart" class="cart-button">
         My Cart (<%= cartCount %>)
    </a>

    <a href="my-orders.jsp" class="cart-button">
        My Orders
    </a>

</div>


</body>
</html>