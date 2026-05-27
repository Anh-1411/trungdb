package controller;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.UserDAO;

/**
 * Xử lý đăng ký tài khoản khách hàng.
 * URL: /register
 */
@WebServlet(name = "RegisterController", urlPatterns = {"/register"})
public class RegisterController extends HttpServlet {

    /**
     * GET: Hiển thị trang đăng ký.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/jsp/auth/register.jsp").forward(request, response);
    }

    /**
     * POST: Xử lý form đăng ký.
     * - Validate dữ liệu đầu vào (độ dài, định dạng email, mật khẩu khớp...)
     * - Nếu hợp lệ: lưu vào database, chuyển sang trang login
     * - Nếu lỗi: báo lỗi, quay lại trang đăng ký
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Lấy dữ liệu từ form và trim khoảng trắng
        String username  = request.getParameter("username")  != null ? request.getParameter("username").trim()  : "";
        String password  = request.getParameter("password")  != null ? request.getParameter("password").trim()  : "";
        String rePassword = request.getParameter("rePassword") != null ? request.getParameter("rePassword").trim() : "";
        String fullName  = request.getParameter("fullName")  != null ? request.getParameter("fullName").trim()  : "";
        String email     = request.getParameter("email")     != null ? request.getParameter("email").trim()     : "";

        // Kiểm tra từng điều kiện, gán lỗi nếu vi phạm
        String error = null;
        if (username.length() < 6 || username.length() > 20) {
            error = "Username phải từ 6 - 20 ký tự!";
        } else if (password.length() < 6 || password.length() > 30) {
            error = "Password phải từ 6 - 30 ký tự!";
        } else if (!password.equals(rePassword)) {
            error = "Mật khẩu xác nhận không khớp!";
        } else if (fullName.length() < 6 || fullName.length() > 50) {
            error = "Full Name phải từ 6 - 50 ký tự!";
        } else if (email.isEmpty()) {
            error = "Email không được để trống!";
        } else if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")) {
            error = "Email không đúng định dạng!";
        }

        // Có lỗi → quay lại trang đăng ký kèm thông báo
        if (error != null) {
            request.setAttribute("error", error);
            request.getRequestDispatcher("/jsp/auth/register.jsp").forward(request, response);
            return;
        }

        // Lưu vào database
        UserDAO dao = new UserDAO();
        boolean success = dao.register(username, password, fullName, email);

        if (success) {
            // Đăng ký thành công → chuyển sang trang login
            response.sendRedirect(request.getContextPath() + "/login");
        } else {
            // Username đã tồn tại
            request.setAttribute("error", "Username đã tồn tại!");
            request.getRequestDispatcher("/jsp/auth/register.jsp").forward(request, response);
        }
    }
}
