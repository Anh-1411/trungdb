package controller;

import entity.Order;
import entity.OrderDetail;
import entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import model.OrderDAO;
import model.OrderDetailDAO;

/**
 * Xử lý lịch sử đơn hàng của khách hàng.
 * URL: /my-orders
 *
 * - Không có tham số: hiển thị danh sách tất cả đơn hàng của user đang đăng nhập
 * - Có tham số orderID: hiển thị chi tiết 1 đơn hàng cụ thể
 *
 * Bảo mật: chỉ cho xem đơn hàng của chính mình (không xem được của người khác)
 */
@WebServlet(name = "CustomerOrderController", urlPatterns = {"/my-orders"})
public class CustomerOrderController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User acc = (User) session.getAttribute("acc");

        // Chưa đăng nhập → về trang login
        if (acc == null) {
            response.sendRedirect("jsp/auth/login.jsp");
            return;
        }

        OrderDAO orderDAO = new OrderDAO();
        String orderIDStr = request.getParameter("orderID");

        // Có orderID → xem chi tiết 1 đơn hàng
        if (orderIDStr != null) {
            try {
                int orderID = Integer.parseInt(orderIDStr);
                Order order = orderDAO.getOrderByID(orderID);

                // Không tìm thấy hoặc đơn hàng không phải của user này → về danh sách
                if (order == null || order.getUserID() != acc.getUserID()) {
                    response.sendRedirect("my-orders");
                    return;
                }

                // Lấy danh sách sản phẩm trong đơn
                OrderDetailDAO detailDAO = new OrderDetailDAO();
                List<OrderDetail> details = detailDAO.getOrderDetailsByOrderID(orderID);

                request.setAttribute("order", order);
                request.setAttribute("orderDetails", details);
                request.getRequestDispatcher("customer-order-detail.jsp").forward(request, response);

            } catch (NumberFormatException e) {
                response.sendRedirect("my-orders");
            }
            return;
        }

        // Không có orderID → hiển thị danh sách tất cả đơn hàng của user
        List<Order> orders = orderDAO.getOrdersByUserID(acc.getUserID());
        request.setAttribute("orders", orders);
        request.getRequestDispatcher("customer-orders.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
