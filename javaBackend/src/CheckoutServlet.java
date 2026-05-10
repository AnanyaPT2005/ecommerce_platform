import java.io.IOException;
import java.sql.*;
import java.util.Map;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class CheckoutServlet extends HttpServlet {

    protected void doPost(HttpServletRequest req,
            HttpServletResponse res)
            throws IOException, ServletException {

        try {

            HttpSession session = req.getSession();
            System.out.println("CHECKOUT HIT");

            System.out.println(
                    "User ID: " +
                            session.getAttribute("userId"));

            System.out.println(
                    "Cart: " +
                            session.getAttribute("cart"));

            Integer userId = (Integer) session.getAttribute(
                    "userId");

            Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute(
                    "cart");

            if (userId == null ||
                    cart == null ||
                    cart.isEmpty()) {

                res.sendRedirect("products");

                return;
            }

            Connection con = DBConnection.getConnection();

            double total = 0;

            // ✅ CALCULATE TOTAL

            for (Integer productId : cart.keySet()) {

                PreparedStatement ps = con.prepareStatement(

                        "SELECT price FROM products " +

                                "WHERE product_id=?");

                ps.setInt(1, productId);

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {

                    double price = rs.getDouble("price");

                    int qty = cart.get(productId);

                    total += price * qty;
                }
            }

            // ✅ INSERT ORDER

            PreparedStatement orderPs = con.prepareStatement(

                    "INSERT INTO orders " +

                            "(user_id, total_amount, " +

                            "status, payment_status, " +

                            "payment_method) " +

                            "VALUES (?, ?, ?, ?, ?)",

                    Statement.RETURN_GENERATED_KEYS);

            orderPs.setInt(1, userId);

            orderPs.setDouble(2, total);

            orderPs.setString(3, "Placed");

            orderPs.setString(4, "Paid");

            orderPs.setString(5, "Demo Payment");

            orderPs.executeUpdate();
            System.out.println(
                    "ORDER INSERTED");

            // ✅ GET ORDER ID

            ResultSet generatedKeys = orderPs.getGeneratedKeys();

            int orderId = 0;

            if (generatedKeys.next()) {

                orderId = generatedKeys.getInt(1);
            }

            // ✅ INSERT ORDER ITEMS

            for (Integer productId : cart.keySet()) {

                PreparedStatement productPs = con.prepareStatement(

                        "SELECT price FROM products " +

                                "WHERE product_id=?");

                productPs.setInt(1, productId);

                ResultSet rs = productPs.executeQuery();

                if (rs.next()) {

                    double price = rs.getDouble("price");

                    int qty = cart.get(productId);

                    PreparedStatement itemPs = con.prepareStatement(

                            "INSERT INTO order_items " +

                                    "(order_id, product_id, " +

                                    "quantity, price) " +

                                    "VALUES (?, ?, ?, ?)");

                    itemPs.setInt(1, orderId);

                    itemPs.setInt(2, productId);

                    itemPs.setInt(3, qty);

                    itemPs.setDouble(4, price);

                    itemPs.executeUpdate();
                }
            }

            // ✅ CLEAR CART

            session.removeAttribute("cart");

            // ✅ SUCCESS PAGE

            req.setAttribute(
                    "orderId",
                    orderId);

            RequestDispatcher rd = req.getRequestDispatcher(
                    "payment-success.jsp");

            rd.forward(req, res);

        } catch (Exception e) {

            e.printStackTrace();

            res.getWriter().println(
                    "<h2>Checkout Failed</h2>");
        }
    }
}
