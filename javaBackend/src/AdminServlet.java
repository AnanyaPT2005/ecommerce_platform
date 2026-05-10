import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.*;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.*;

@MultipartConfig
public class AdminServlet extends HttpServlet {

    protected void doPost(HttpServletRequest req,
                          HttpServletResponse res)
            throws IOException, ServletException {

        String action =
            req.getParameter("action");

        try {

            Connection con =
                DBConnection.getConnection();

            // ✅ ADD CATEGORY

            if ("addCategory".equals(action)) {

                String categoryName =
                    req.getParameter(
                        "categoryName"
                    );

                PreparedStatement ps =
                    con.prepareStatement(
                        "INSERT INTO categories(name) VALUES(?)"
                    );

                ps.setString(1, categoryName);

                ps.executeUpdate();
            }

            // ✅ ADD PRODUCT

            else if ("addProduct".equals(action)) {

                String name =
                    req.getParameter("name");

                String description =
                    req.getParameter("description");

                double price =
                    Double.parseDouble(
                        req.getParameter("price")
                    );

                int stock =
                    Integer.parseInt(
                        req.getParameter("stock")
                    );

                int categoryId =
                    Integer.parseInt(
                        req.getParameter("categoryId")
                    );

                // IMAGE UPLOAD

                Part imagePart =
                    req.getPart("image");

                String fileName =
                    imagePart.getSubmittedFileName();

                String uploadPath =
                    "C:/Users/Admin/apache-tomcat-10.1.54-windows-x64/apache-tomcat-10.1.54/webapps/ecommerce/images";

                File uploadDir =
                    new File(uploadPath);

                if (!uploadDir.exists()) {
                    uploadDir.mkdir();
                }

                Files.copy(
                    imagePart.getInputStream(),

                    new File(
                        uploadPath +
                        File.separator +
                        fileName
                    ).toPath(),

                    StandardCopyOption.REPLACE_EXISTING
                );

                String imagePath =
                    "images/" + fileName;

                PreparedStatement ps =
                    con.prepareStatement(

                        "INSERT INTO products " +

                        "(name, description, price, " +

                        "stock, category_id, image_path) " +

                        "VALUES (?, ?, ?, ?, ?, ?)"
                    );

                ps.setString(1, name);
                ps.setString(2, description);
                ps.setDouble(3, price);
                ps.setInt(4, stock);
                ps.setInt(5, categoryId);
                ps.setString(6, imagePath);

                ps.executeUpdate();
            }

            // ✅ DELETE PRODUCT

            else if ("deleteProduct".equals(action)) {

                int productId =
                    Integer.parseInt(
                        req.getParameter(
                            "productId"
                        )
                    );

                PreparedStatement ps =
                    con.prepareStatement(

                        "DELETE FROM products " +

                        "WHERE product_id = ?"
                    );

                ps.setInt(1, productId);

                ps.executeUpdate();
            }

            // ✅ UPDATE PRODUCT

            else if ("updateProduct".equals(action)) {

                int productId =
                    Integer.parseInt(
                        req.getParameter(
                            "productId"
                        )
                    );

                PreparedStatement ps =
                    con.prepareStatement(

                        "UPDATE products SET " +

                        "name=?, description=?, " +

                        "price=?, stock=? " +

                        "WHERE product_id=?"
                    );

                ps.setString(
                    1,
                    req.getParameter("name")
                );

                ps.setString(
                    2,
                    req.getParameter("description")
                );

                ps.setDouble(
                    3,
                    Double.parseDouble(
                        req.getParameter("price")
                    )
                );

                ps.setInt(
                    4,
                    Integer.parseInt(
                        req.getParameter("stock")
                    )
                );

                ps.setInt(5, productId);

                ps.executeUpdate();
            }

            res.sendRedirect("admin.jsp");

        } catch (Exception e) {

            e.printStackTrace();

            res.getWriter().println(
                "<h2>Admin Operation Failed</h2>"
            );
        }
    }
}