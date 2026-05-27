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
import model.OrderDAO;
import model.OrderDetailDAO;

/**
 * Xử lý chi tiết đơn hàng dành cho ADMIN/EMPLOYEE.
 * URL: /orderdetail?orderID=...
 *
 * GET:  Hiển thị thông tin đơn hàng + danh sách sản phẩm + timeline trạng thái
 * POST: Cập nhật trạng thái đơn hàng
 *       - Khi chuyển sang "Completed" với đơn COD → tự động đánh dấu PAID
 *         (vì khách đã nhận hàng và trả tiền mặt)
 */
@WebServlet(name = "OrderDetailController", urlPatterns = {"/orderdetail"})
public class OrderDetailController extends HttpServlet {

    /**
     * GET: Hiển thị chi tiết đơn hàng.
     * Chỉ ADMIN và EMPLOYEE mới được truy cập.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User acc = (User) session.getAttribute("acc");

        // Kiểm tra quyền: chỉ ADMIN hoặc EMPLOYEE
        if (acc == null || (!"EMPLOYEE".equals(acc.getRole()) && !"ADMIN".equals(acc.getRole()))) {
            response.sendRedirect(request.getContextPath() + "/jsp/auth/login.jsp");
            return;
        }

        try {
            String idRaw = request.getParameter("orderID");
            if (idRaw == null) {
                response.sendRedirect("orderhistory");
                return;
            }

            int orderID = Integer.parseInt(idRaw);
            OrderDAO orderDAO       = new OrderDAO();
            OrderDetailDAO detailDAO = new OrderDetailDAO();

            Order order = orderDAO.getOrderByID(orderID);
            if (order == null) {
                response.sendRedirect("orderhistory");
                return;
            }

            request.setAttribute("order",        order);
            request.setAttribute("orderDetails", detailDAO.getOrderDetailsByOrderID(orderID));

        } catch (NumberFormatException e) {
            response.sendRedirect("orderhistory");
            return;
        }

        request.getRequestDispatcher("orderdetail.jsp").forward(request, response);
    }

    /**
     * POST: Cập nhật trạng thái đơn hàng.
     * Tham số: orderID, status (Pending/Processing/Shipping/Completed/Cancelled)
     *
     * Logic đặc biệt:
     *   Nếu status = "Completed" VÀ đơn đang UNPAID
     *   → tự động chuyển PaymentStatus = "PAID"
     *   (áp dụng cho đơn COD: khách nhận hàng = đã trả tiền)
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User acc = (User) session.getAttribute("acc");

        if (acc == null || (!"EMPLOYEE".equals(acc.getRole()) && !"ADMIN".equals(acc.getRole()))) {
            response.sendRedirect(request.getContextPath() + "/jsp/auth/login.jsp");
            return;
        }

        int orderID    = Integer.parseInt(request.getParameter("orderID"));
        String newStatus = request.getParameter("status");

        OrderDAO orderDAO = new OrderDAO();
        Order order = orderDAO.getOrderByID(orderID);

        if (order != null && newStatus != null) {
            // Cập nhật trạng thái đơn hàng
            orderDAO.updateOrderStatus(orderID, newStatus);

            // Nếu đơn hàng hoàn thành và chưa thanh toán (COD)
            // → tự động đánh dấu đã thanh toán vì khách đã trả tiền khi nhận hàng
            if ("Completed".equals(newStatus) && "UNPAID".equals(order.getPaymentStatus())) {
                orderDAO.updatePaymentStatus(orderID, "PAID");
            }

            session.setAttribute("success", "Cập nhật trạng thái đơn hàng #" + orderID + " thành công!");
        }

        response.sendRedirect("orderdetail?orderID=" + orderID);
    }
}
