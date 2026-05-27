package controller;

import entity.Order;
import entity.User;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.Map;
import model.OrderDAO;

/**
 * Xử lý trang lịch sử đơn hàng dành cho ADMIN/EMPLOYEE.
 * URL: /orderhistory
 *
 * GET:  Hiển thị danh sách tất cả đơn hàng, có thể lọc theo ngày và trạng thái thanh toán
 * POST: Cập nhật trạng thái đơn hàng hoặc trạng thái thanh toán trực tiếp từ bảng
 *       action = "updateStatus"  → đổi Status (Pending/Processing/Shipping/Completed/Cancelled)
 *       action = "updatePayment" → đổi PaymentStatus (PAID/UNPAID)
 */
@WebServlet(name = "OrderHistory", urlPatterns = {"/orderhistory"})
public class OrderHistoryController extends HttpServlet {

    /**
     * GET: Hiển thị danh sách đơn hàng với bộ lọc.
     * Chỉ ADMIN và EMPLOYEE mới được truy cập.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession();
        User acc = (User) session.getAttribute("acc");

        // Kiểm tra quyền truy cập
        if (acc == null || (!"EMPLOYEE".equals(acc.getRole()) && !"ADMIN".equals(acc.getRole()))) {
            resp.sendRedirect(req.getContextPath() + "/jsp/auth/login.jsp");
            return;
        }

        // Lấy các tham số lọc từ form (có thể null nếu không lọc)
        String from          = req.getParameter("from");          // Lọc từ ngày
        String to            = req.getParameter("to");            // Lọc đến ngày
        String paymentStatus = req.getParameter("paymentStatus"); // Lọc theo thanh toán

        // Lấy danh sách đơn hàng kèm tên khách hàng
        OrderDAO dao = new OrderDAO();
        Map<Order, String> ordersWithName = dao.getAllOrdersWithCustomerName(from, to, paymentStatus);

        // Truyền dữ liệu sang JSP
        req.setAttribute("ordersWithName", ordersWithName);
        req.setAttribute("from",           from);
        req.setAttribute("to",             to);
        req.setAttribute("paymentStatus",  paymentStatus);

        req.getRequestDispatcher("orderhistory.jsp").forward(req, resp);
    }

    /**
     * POST: Cập nhật trạng thái đơn hàng hoặc thanh toán.
     * Được gọi khi nhân viên thay đổi dropdown trên bảng danh sách.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        User acc = (User) session.getAttribute("acc");

        if (acc == null || (!"EMPLOYEE".equals(acc.getRole()) && !"ADMIN".equals(acc.getRole()))) {
            resp.sendRedirect(req.getContextPath() + "/jsp/auth/login.jsp");
            return;
        }

        String action = req.getParameter("action");
        OrderDAO dao  = new OrderDAO();

        if ("updateStatus".equals(action)) {
            // Cập nhật trạng thái đơn hàng (Pending → Processing → Shipping → Completed...)
            int orderID    = Integer.parseInt(req.getParameter("orderID"));
            String newStatus = req.getParameter("status");
            boolean success  = dao.updateOrderStatus(orderID, newStatus);
            session.setAttribute(success ? "success" : "error",
                    success ? "Cập nhật trạng thái đơn hàng thành công!" : "Cập nhật trạng thái thất bại!");

        } else if ("updatePayment".equals(action)) {
            // Cập nhật trạng thái thanh toán (UNPAID → PAID)
            int orderID          = Integer.parseInt(req.getParameter("orderID"));
            String newPayStatus  = req.getParameter("paymentStatus");
            boolean success      = dao.updatePaymentStatus(orderID, newPayStatus);
            session.setAttribute(success ? "success" : "error",
                    success ? "Cập nhật trạng thái thanh toán thành công!" : "Cập nhật trạng thái thanh toán thất bại!");
        }

        resp.sendRedirect("orderhistory");
    }
}
