import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class RegisterServlet extends HttpServlet {

    protected void doPost(HttpServletRequest req,
            HttpServletResponse res)
            throws IOException, ServletException {

        String name = req.getParameter("name");

        String email = req.getParameter("email");

        String password = req.getParameter("password");

        String address = req.getParameter("address");

        String role = req.getParameter("role");

        String empCode = req.getParameter("empCode");

        try {

            Connection con = DBConnection.getConnection();

            int isAdmin = 0;

            // ✅ Admin validation

            if (role.equals("admin")) {

                if (!empCode.equals("ADMIN123")) {

                    req.setAttribute(
                            "error",
                            "Invalid Employee Code");

                    RequestDispatcher rd = req.getRequestDispatcher(
                            "register.jsp");

                    rd.forward(req, res);

                    return;

                }

                isAdmin = 1;
            }

            String sql = """
                        INSERT INTO users
                        (name, email, password,
                         address, is_admin, emp_code)

                        VALUES (?, ?, ?, ?, ?, ?)
                    """;

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setString(4, address);
            ps.setInt(5, isAdmin);
            ps.setString(6, empCode);

            ps.executeUpdate();

            res.sendRedirect("login.jsp");

        } catch (Exception e) {

            e.printStackTrace();

            res.getWriter().println(
                    "<h2>Registration Failed</h2>");
        }
    }
}