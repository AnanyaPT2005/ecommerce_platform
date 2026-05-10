<%@ page import="java.sql.*" %>
<%@ page import="java.util.*" %>

<%

Integer userId =
    (Integer) session.getAttribute(
        "userId"
    );

if (userId == null) {

    response.sendRedirect("login.jsp");

    return;
}

Connection con = null;

try {

    Class.forName(
        "com.mysql.cj.jdbc.Driver"
    );

    con = DriverManager.getConnection(
        "jdbc:mysql://localhost:3306/ecommerce",
        "root",
        "MYSQL@2027job"
    );

} catch (Exception e) {

    out.println(
        "<h2>DB Connection Failed</h2>"
    );
}

%>

<!DOCTYPE html>
<html>
<head>
<title>My Orders</title>

<style>

body {

    margin: 0;

    font-family: Arial;

    background-color: #f3f3f3;
}

/* HEADER */

.header {

    background-color: #232f3e;

    color: white;

    padding: 15px 30px;

    display: flex;

    justify-content: space-between;

    align-items: center;
}

.back-btn {

    background-color: white;

    color: black;

    text-decoration: none;

    padding: 10px 15px;

    border-radius: 6px;
}

/* CONTAINER */

.container {
    padding: 30px;
}

/* ORDER BOX */

.order-box {

    background-color: white;

    padding: 20px;

    border-radius: 10px;

    margin-bottom: 25px;

    box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

/* ITEM */

.item {

    display: flex;

    align-items: center;

    gap: 20px;

    margin-top: 15px;

    border-top: 1px solid #ddd;

    padding-top: 15px;
}

.item img {

    width: 100px;

    height: 100px;

    object-fit: cover;

    border-radius: 6px;
}

</style>
</head>

<body>

<!-- HEADER -->

<div class="header">

    <h2>My Orders</h2>

    <a href="products"
       class="back-btn">

         Back to Products

    </a>

</div>

<div class="container">

<%

PreparedStatement orderPs =
    con.prepareStatement(

        "SELECT * FROM orders " +

        "WHERE user_id=? " +

        "ORDER BY order_date DESC"
    );

orderPs.setInt(1, userId);

ResultSet ordersRs =
    orderPs.executeQuery();

boolean hasOrders = false;

while (ordersRs.next()) {

    hasOrders = true;

    int orderId =
        ordersRs.getInt("order_id");

%>

<div class="order-box">

    <h2>

        Order #<%= orderId %>

    </h2>

    <p>

        Date:
        <%= ordersRs.getTimestamp(
                "order_date"
            )
        %>

    </p>

    <p>

        Status:
        <strong>

            <%= ordersRs.getString(
                    "status"
                )
            %>

        </strong>

    </p>

    <p>

        Payment:
        <strong>

            <%= ordersRs.getString(
                    "payment_status"
                )
            %>

        </strong>

    </p>

    <p>

        Total:
        Rs <%= ordersRs.getDouble(
                "total_amount"
            )
        %>

    </p>

    <!-- ORDER ITEMS -->

    <%

    PreparedStatement itemPs =
        con.prepareStatement(

            "SELECT oi.*, p.name, p.image_path " +

            "FROM order_items oi " +

            "JOIN products p " +

            "ON oi.product_id = p.product_id " +

            "WHERE oi.order_id=?"
        );

    itemPs.setInt(1, orderId);

    ResultSet itemsRs =
        itemPs.executeQuery();

    while (itemsRs.next()) {

    %>

    <div class="item">

        <img src="<%= itemsRs.getString(
                        "image_path"
                    )
                %>">

        <div>

            <h3>

                <%= itemsRs.getString(
                        "name"
                    )
                %>

            </h3>

            <p>

                Quantity:
                <%= itemsRs.getInt(
                        "quantity"
                    )
                %>

            </p>

            <p>

                Price:
                Rs. <%= itemsRs.getDouble(
                        "price"
                    )
                %>

            </p>

        </div>

    </div>

    <%
    }
    %>

</div>

<%
}
%>

<% if (!hasOrders) { %>

    <h2>
        No orders yet
    </h2>

<% } %>

</div>

</body>
</html>