import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class LoginServlet extends HttpServlet {

    protected void doPost(HttpServletRequest req,
            HttpServletResponse res)
            throws IOException, ServletException {

        String email = req.getParameter("email");

        String password = req.getParameter("password");

        String role = req.getParameter("role");

        String empCode = req.getParameter("empCode");

        try {

            Connection con = DBConnection.getConnection();

            String sql = """
                        SELECT *
                        FROM users
                        WHERE email = ?
                        AND password = ?
                    """;

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                int isAdmin = rs.getInt("is_admin");

                // ✅ ADMIN LOGIN

                if (role.equals("admin")) {

                    if (isAdmin != 1 ||
                            !empCode.equals("ADMIN123")) {

                        req.setAttribute(
                                "error",
                                "Invalid Employee Code");

                        RequestDispatcher rd = req.getRequestDispatcher(
                                "login.jsp");

                        rd.forward(req, res);

                        return;
                    }
                }

                // ✅ USER LOGIN

                HttpSession session = req.getSession();

                session.setAttribute(
                        "userId",
                        rs.getInt("user_id"));

                session.setAttribute(
                        "userName",
                        rs.getString("name"));

                session.setAttribute(
                        "isAdmin",
                        rs.getInt("is_admin"));

                session.setAttribute(
                        "userId",
                        rs.getInt("user_id"));

                session.setAttribute(
                        "userName",
                        rs.getString("name"));

                session.setAttribute(
                        "isAdmin",
                        isAdmin);
                System.out.println(
                        "LOGIN SESSION CREATED");

                System.out.println(
                        "User ID: " +
                                session.getAttribute("userId"));

                System.out.println(
                        "User Name: " +
                                session.getAttribute("userName"));
                // stay logged in

                session.setMaxInactiveInterval(
                        60 * 60 * 24 * 7);

                // ✅ ROLE REDIRECT

                if (isAdmin == 1) {

                    res.sendRedirect("admin.jsp");

                } else {

                    res.sendRedirect("products");
                }

            } else {

                req.setAttribute(
                        "error",
                        "Invalid Email or Password");

                RequestDispatcher rd = req.getRequestDispatcher(
                        "login.jsp");

                rd.forward(req, res);
            }

        } catch (Exception e) {

            e.printStackTrace();

            res.getWriter().println(
                    "<h2>Login Failed</h2>");
        }
    }
}