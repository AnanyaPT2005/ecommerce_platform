import java.sql.*;
import java.util.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class ProductServlet extends HttpServlet {

    protected void doGet(HttpServletRequest req, HttpServletResponse res) {

        try {
            Connection con = DBConnection.getConnection();

            // ✅ Handle DB failure early
            if (con == null) {
                res.setContentType("text/html");
                res.getWriter().println("<h2>Database connection failed</h2>");
                return;
            }

            List<String> categories = new ArrayList<>();

            String catSql = "SELECT name FROM categories";
            Statement catSt = con.createStatement();
            ResultSet catRs = catSt.executeQuery(catSql);

            while (catRs.next()) {
                categories.add(catRs.getString("name"));
            }

            // send to JSP
            req.setAttribute("categories", categories);

            // ✅ Get filter BEFORE query

            String categoryFilter = req.getParameter("category");

            String sql;
            PreparedStatement ps;

            if (categoryFilter != null && !categoryFilter.isEmpty()) {

                sql = """
                            SELECT p.product_id, p.name, p.price, p.stock, p.image_path,
                                   c.name AS category_name
                            FROM products p
                            JOIN categories c ON p.category_id = c.category_id
                            WHERE c.name = ?
                            ORDER BY c.name
                        """;

                ps = con.prepareStatement(sql);
                ps.setString(1, categoryFilter);

            } else {

                sql = """
                            SELECT p.product_id, p.name, p.price, p.stock, p.image_path,
                                   c.name AS category_name
                            FROM products p
                            JOIN categories c ON p.category_id = c.category_id
                            ORDER BY c.name
                        """;

                ps = con.prepareStatement(sql);
            }
            ps = con.prepareStatement(sql);

            // ✅ Set parameter if filter exists
            if (categoryFilter != null && !categoryFilter.isEmpty()) {
                ps.setString(1, categoryFilter);
            }

            ResultSet rs = ps.executeQuery();
            System.out.println("Selected category: " + req.getParameter("category"));

            // ✅ Group by category
            Map<String, List<Map<String, String>>> grouped = new LinkedHashMap<>();

            while (rs.next()) {

                String category = rs.getString("category_name");

                grouped.putIfAbsent(category, new ArrayList<>());

                // if product exists
                if (rs.getString("name") != null) {

                    Map<String, String> product = new HashMap<>();
                    product.put("id", String.valueOf(rs.getInt("product_id")));
                    product.put("name", rs.getString("name"));
                    product.put("price", String.valueOf(rs.getDouble("price")));
                    product.put("stock", String.valueOf(rs.getInt("stock")));
                    product.put("image", rs.getString("image_path"));

                    grouped.get(category).add(product);
                }
            }

            // ✅ Send to JSP
            req.setAttribute("products", grouped);

            RequestDispatcher rd = req.getRequestDispatcher("products.jsp");
            rd.forward(req, res);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}