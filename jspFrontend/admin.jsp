<%@ page import="java.sql.*" %>
<%@ page import="java.util.*" %>

<%

Integer isAdmin =
    (Integer) session.getAttribute("isAdmin");

if (isAdmin == null || isAdmin != 1) {

    response.sendRedirect("login.jsp");

    return;
}

Connection con = null;

try {

    Class.forName("com.mysql.cj.jdbc.Driver");

    con = DriverManager.getConnection(
        "jdbc:mysql://localhost:3306/ecommerce",
        "root",
        "MYSQL@2027job"
    );

} catch (Exception e) {

    out.println("<h2>DB Connection Failed</h2>");
}

%>

<!DOCTYPE html>
<html>
<head>
<title>Admin Dashboard</title>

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

.logout-btn {

    background-color: crimson;

    color: white;

    border: none;

    padding: 10px 15px;

    border-radius: 6px;

    cursor: pointer;

    text-decoration: none;
}

/* CONTAINER */

.container {
    padding: 30px;
}

/* BOX */

.box {

    background-color: white;

    padding: 20px;

    border-radius: 10px;

    margin-bottom: 30px;

    box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

input, textarea, select {

    width: 100%;

    padding: 10px;

    margin-bottom: 15px;

    border-radius: 6px;

    border: 1px solid #ccc;
}

button {

    background-color: #232f3e;

    color: white;

    border: none;

    padding: 10px 18px;

    border-radius: 6px;

    cursor: pointer;
}

/* TABLE */

table {

    width: 100%;

    border-collapse: collapse;

    margin-top: 15px;
}

table th,
table td {

    border: 1px solid #ccc;

    padding: 10px;

    text-align: center;
}

img {
    width: 80px;
    height: 80px;
    object-fit: cover;
}

.action-btn {

    padding: 6px 12px;

    border-radius: 4px;

    text-decoration: none;

    color: white;
}

.delete-btn {
    background-color: crimson;
}

</style>
</head>

<body>

<!-- HEADER -->

<div class="header">

    <h2>Admin Dashboard</h2>

    <a href="logout.jsp"
       class="logout-btn">

        Logout

    </a>

</div>

<div class="container">

<!-- ADD CATEGORY -->

<div class="box">

    <h2>Add Category</h2>

    <form action="admin-action"
      method="post">

        <input type="hidden"
               name="action"
               value="addCategory">

        <input type="text"
               name="categoryName"
               placeholder="Category Name"
               required>

        <button type="submit">
            Add Category
        </button>

    </form>

</div>

<!-- ADD PRODUCT -->

<div class="box">

    <h2>Add Product</h2>

    <form action="admin-action"
      method="post"
      enctype="multipart/form-data">

        <input type="hidden"
               name="action"
               value="addProduct">

        <input type="text"
               name="name"
               placeholder="Product Name"
               required>

        <textarea name="description"
                  placeholder="Description"></textarea>

        <input type="number"
               step="0.01"
               name="price"
               placeholder="Price"
               required>

        <input type="number"
               name="stock"
               placeholder="Stock"
               required>

        <input type="file"
       name="image"
       required>

        <select name="categoryId" required>

            <option value="">
                Select Category
            </option>

            <%

            Statement catStmt =
                con.createStatement();

            ResultSet catRs =
                catStmt.executeQuery(
                    "SELECT * FROM categories"
                );

            while (catRs.next()) {

            %>

            <option value="<%= catRs.getInt("category_id") %>">

                <%= catRs.getString("name") %>

            </option>

            <%
            }
            %>

        </select>

        <button type="submit">
            Add Product
        </button>

    </form>

</div>

<%

String action =
    request.getParameter("action");

if (action != null) {

    // ADD CATEGORY

    if (action.equals("addCategory")) {

        String categoryName =
            request.getParameter(
                "categoryName"
            );

        PreparedStatement ps =
            con.prepareStatement(
                "INSERT INTO categories(name) VALUES(?)"
            );

        ps.setString(1, categoryName);

        ps.executeUpdate();
    }

    // ADD PRODUCT

    else if (action.equals("addProduct")) {

        PreparedStatement ps =
            con.prepareStatement(
                "INSERT INTO products " +
"(name, description, price, " +
"stock, category_id, image_path) " +
"VALUES (?, ?, ?, ?, ?, ?)"
            );

        ps.setString(1,
            request.getParameter("name"));

        ps.setString(2,
            request.getParameter("description"));

        ps.setDouble(3,
            Double.parseDouble(
                request.getParameter("price")
            ));

        ps.setInt(4,
            Integer.parseInt(
                request.getParameter("stock")
            ));

        ps.setInt(5,
            Integer.parseInt(
                request.getParameter("categoryId")
            ));

        ps.setString(6,
            request.getParameter("image"));

        ps.executeUpdate();
    }

    // DELETE PRODUCT

    else if (action.equals("deleteProduct")) {

        PreparedStatement ps =
            con.prepareStatement(
                "DELETE FROM products " +
"WHERE product_id = ?"
            );

        ps.setInt(
            1,
            Integer.parseInt(
                request.getParameter(
                    "productId"
                )
            )
        );

        ps.executeUpdate();
    }
}

%>

<!-- PRODUCTS TABLE -->

<div class="box">

    <h2>All Products</h2>

    <table>

        <tr>

            <th>ID</th>
            <th>Image</th>
            <th>Name</th>
            <th>Price</th>
            <th>Stock</th>
            <th>Action</th>

        </tr>

        <%

        Statement st =
            con.createStatement();

        ResultSet rs =
            st.executeQuery(
                "SELECT * FROM products"
            );

        while (rs.next()) {

        %>

        <tr>

            <td>
                <%= rs.getInt("product_id") %>
            </td>

            <td>

                <img src="<%= rs.getString("image_path") %>">

            </td>

            <td>
                <%= rs.getString("name") %>
            </td>

            <td>
                ₹ <%= rs.getDouble("price") %>
            </td>

            <td>
                <%= rs.getInt("stock") %>
            </td>

            <td>

                <a href="
                   admin-action?action=deleteProduct
                   &productId=<%= rs.getInt("product_id") %>
                   "
                   class="action-btn delete-btn">

                    Delete

                </a>

            </td>

        </tr>

        <%
        }
        %>

    </table>

</div>

</div>

</body>
</html>