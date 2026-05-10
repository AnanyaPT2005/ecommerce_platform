import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class CartServlet extends HttpServlet {

    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        String productIdStr = req.getParameter("productId");

        System.out.println("CART SERVLET HIT");
        System.out.println("Product ID: " + productIdStr);

        if (productIdStr == null) {
            res.getWriter().println("Product ID missing");
            return;
        }

        int productId = Integer.parseInt(productIdStr);

        HttpSession session = req.getSession();

        Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute("cart");

        if (cart == null) {
            cart = new HashMap<>();
        }

        // ✅ get action
        String action = req.getParameter("action");

        if (action == null) {
            action = "add";
        }

        // ✅ ADD
        if (action.equals("add")) {

            cart.put(productId,
                    cart.getOrDefault(productId, 0) + 1);

        }

        // ✅ INCREASE
        else if (action.equals("increase")) {

            cart.put(productId,
                    cart.getOrDefault(productId, 0) + 1);

        }

        // ✅ DECREASE
        else if (action.equals("decrease")) {

            int qty = cart.getOrDefault(productId, 0);

            if (qty > 1) {
                cart.put(productId, qty - 1);
            } else {
                cart.remove(productId);
            }
        }

        // ✅ REMOVE
        else if (action.equals("remove")) {

            cart.remove(productId);
        }

        session.setAttribute("cart", cart);

        System.out.println(cart);

        // ✅ redirect to cart page
        // res.sendRedirect("products");
        if (action.equals("add")) {

            res.sendRedirect("products");

        } else {

            res.sendRedirect("cart");

        }
    }

    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException, ServletException {

        HttpSession session = req.getSession();
        String action = req.getParameter("action");

        if ("clear".equals(action)) {

            session.removeAttribute("cart");

            res.sendRedirect("products");

            return;
        }

        Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute("cart");

        List<Map<String, String>> cartItems = new ArrayList<>();

        double total = 0;

        try {

            Connection con = DBConnection.getConnection();

            if (cart != null) {

                for (Integer productId : cart.keySet()) {

                    String sql = """
                                SELECT name, price, image_path
                                FROM products
                                WHERE product_id = ?
                            """;

                    PreparedStatement ps = con.prepareStatement(sql);

                    ps.setInt(1, productId);

                    ResultSet rs = ps.executeQuery();

                    if (rs.next()) {

                        int qty = cart.get(productId);

                        double price = rs.getDouble("price");

                        double subtotal = price * qty;

                        total += subtotal;

                        Map<String, String> item = new HashMap<>();

                        item.put("id",
                                String.valueOf(productId));

                        item.put("name",
                                rs.getString("name"));

                        item.put("price",
                                String.valueOf(price));

                        item.put("image",
                                rs.getString("image_path"));

                        item.put("qty",
                                String.valueOf(qty));

                        item.put("subtotal",
                                String.valueOf(subtotal));

                        cartItems.add(item);
                    }
                }
            }

            req.setAttribute("cartItems", cartItems);

            req.setAttribute("total", total);

            RequestDispatcher rd = req.getRequestDispatcher("cart.jsp");

            rd.forward(req, res);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
