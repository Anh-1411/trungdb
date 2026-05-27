package controller;

import entity.Cart;
import entity.Item;
import entity.User;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import model.CartDAO;
import model.UserDAO;

/**
 * Xử lý đăng nhập người dùng.
 * URL: /login
 */
@WebServlet(name = "LoginController", urlPatterns = {"/login"})
public class LoginController extends HttpServlet {

    /**
     * GET: Hiển thị trang đăng nhập.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/jsp/auth/login.jsp").forward(request, response);
    }

    /**
     * POST: Xử lý form đăng nhập.
     * - Kiểm tra username/password với database
     * - Nếu đúng: lưu user vào session, load giỏ hàng, chuyển hướng theo role
     * - Nếu sai: báo lỗi, quay lại trang login
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String uName = request.getParameter("username");
        String pWord = request.getParameter("password");

        UserDAO dao = new UserDAO();
        User user = dao.userLogin(uName, pWord);

        // Sai tài khoản hoặc mật khẩu
        if (user == null) {
            request.setAttribute("error", "Tài khoản hoặc mật khẩu không chính xác!");
            request.getRequestDispatcher("/jsp/auth/login.jsp").forward(request, response);
            return;
        }

        // Đăng nhập thành công → lưu user vào session
        HttpSession session = request.getSession();
        session.setAttribute("acc", user);

        // Load giỏ hàng của user (tạo mới nếu chưa có)
        CartDAO cartDAO = new CartDAO();
        Cart cart = cartDAO.getActiveCart(user.getUserID());
        if (cart == null) {
            cartDAO.createCart(user.getUserID());
            cart = cartDAO.getActiveCart(user.getUserID());
        }

        // Lưu số lượng sản phẩm trong giỏ để hiển thị trên menu
        List<Item> items = cartDAO.getCartItems(cart.getCartID());
        session.setAttribute("cartSize", items.size());

        // Chuyển hướng theo role
        String cp = request.getContextPath();
        switch (user.getRole()) {
            case "ADMIN":    response.sendRedirect(cp + "/add-employee"); break;
            case "EMPLOYEE": response.sendRedirect(cp + "/manager");      break;
            default:         response.sendRedirect(cp + "/home");         break;
        }
    }
}
