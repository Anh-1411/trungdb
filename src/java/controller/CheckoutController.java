package controller;

import entity.Cart;
import entity.Item;
import entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.util.List;
import model.CartDAO;
import model.DBContext;
import model.OrderDAO;
import model.OrderDetailDAO;
import model.ProductVariantDAO;

/**
 * Xử lý thanh toán đơn hàng.
 * URL: /checkout
 *
 * Flow 2 bước:
 *   Bước 1 (POST từ cart.jsp): Nhận danh sách sản phẩm được chọn → hiển thị trang checkout
 *   Bước 2 (POST từ checkout.jsp với action=confirm): Xác nhận đặt hàng → lưu vào database
 */
@WebServlet(name = "CheckoutController", urlPatterns = {"/checkout"})
public class CheckoutController extends HttpServlet {

    /**
     * GET: Hiển thị lại trang checkout (dùng selectedItems đã lưu trong session).
     * Nếu không có selectedItems → về giỏ hàng.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("acc");

        if (user == null) {
            response.sendRedirect("login");
            return;
        }

        List<Item> selectedItems = (List<Item>) session.getAttribute("selectedItems");
        if (selectedItems == null || selectedItems.isEmpty()) {
            response.sendRedirect("cart");
            return;
        }

        request.setAttribute("cartItems", selectedItems);
        request.getRequestDispatcher("checkout.jsp").forward(request, response);
    }

    /**
     * POST: Xử lý 2 bước thanh toán.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("acc");

        if (user == null) {
            response.sendRedirect("login");
            return;
        }

        CartDAO cartDAO = new CartDAO();
        Cart cart = cartDAO.getActiveCart(user.getUserID());
        if (cart == null) {
            response.sendRedirect("cart");
            return;
        }

        String action = request.getParameter("action");

        // =============================================
        // BƯỚC 1: Từ cart.jsp → hiển thị checkout.jsp
        // User chọn sản phẩm muốn mua rồi bấm "Thanh toán"
        // =============================================
        if (!"confirm".equals(action)) {

            String[] selectedVariantIDs = request.getParameterValues("selectedVariants");
            if (selectedVariantIDs == null || selectedVariantIDs.length == 0) {
                response.sendRedirect("cart");
                return;
            }

            // Chuyển mảng ID sang Set để tìm kiếm nhanh
            java.util.Set<Integer> selectedSet = new java.util.HashSet<>();
            for (String id : selectedVariantIDs) {
                selectedSet.add(Integer.parseInt(id));
            }

            // Lọc ra chỉ những item được chọn từ giỏ hàng
            List<Item> allItems = cartDAO.getCartItems(cart.getCartID());
            List<Item> selectedItems = new java.util.ArrayList<>();
            for (Item item : allItems) {
                if (selectedSet.contains(item.getVariant().getVariantID())) {
                    selectedItems.add(item);
                }
            }

            if (selectedItems.isEmpty()) {
                response.sendRedirect("cart");
                return;
            }

            // Lưu vào session để dùng ở bước 2
            session.setAttribute("selectedItems", selectedItems);
            request.setAttribute("cartItems", selectedItems);
            request.getRequestDispatcher("checkout.jsp").forward(request, response);
            return;
        }

        // =============================================
        // BƯỚC 2: Từ checkout.jsp → xác nhận đặt hàng
        // User điền địa chỉ, SĐT, chọn phương thức thanh toán rồi bấm "Xác nhận"
        // =============================================
        List<Item> items = (List<Item>) session.getAttribute("selectedItems");
        if (items == null || items.isEmpty()) {
            response.sendRedirect("cart");
            return;
        }

        String paymentMethod  = request.getParameter("paymentMethod");
        String shippingAddress = request.getParameter("shippingAddress");
        String phoneNumber    = request.getParameter("phoneNumber");

        // Tính tổng tiền phía server (không tin vào client)
        double totalPrice = 0;
        for (Item item : items) {
            totalPrice += item.getPrice() * item.getQuantity();
        }

        Connection conn = null;
        try {
            conn = new DBContext().getConnection();
            conn.setAutoCommit(false); // Bắt đầu transaction

            OrderDAO orderDAO       = new OrderDAO(conn);
            OrderDetailDAO detailDAO = new OrderDetailDAO(conn);
            ProductVariantDAO variantDAO = new ProductVariantDAO(conn);

            // Kiểm tra tồn kho trước khi đặt hàng
            for (Item item : items) {
                if (!variantDAO.isEnoughStock(item.getVariant().getVariantID(), item.getQuantity())) {
                    conn.rollback();
                    request.setAttribute("error",
                            "Sản phẩm \"" + item.getProduct().getProductName() + "\" không đủ số lượng trong kho!");
                    request.getRequestDispatcher("cart").forward(request, response);
                    return;
                }
            }

            // Xác định trạng thái đơn hàng theo phương thức thanh toán:
            // - COD:  chưa thanh toán (UNPAID), chờ xử lý (Pending)
            // - BANK: đã thanh toán (PAID), nhưng vẫn chờ giao hàng (Pending)
            String paymentStatus = "COD".equalsIgnoreCase(paymentMethod) ? "UNPAID" : "PAID";
            String orderStatus   = "Pending"; // cả 2 đều bắt đầu từ Pending

            // Tạo đơn hàng
            int orderID = orderDAO.insertOrder(
                    user.getUserID(), totalPrice, paymentMethod,
                    paymentStatus, orderStatus, shippingAddress, phoneNumber
            );

            // Lưu chi tiết từng sản phẩm và trừ tồn kho
            for (Item item : items) {
                int variantID = item.getVariant().getVariantID();
                int qty       = item.getQuantity();
                detailDAO.insertOrderDetail(orderID, variantID, qty, item.getPrice());
                variantDAO.decreaseStock(variantID, qty);
            }

            // Xóa các sản phẩm đã mua khỏi giỏ hàng (giữ lại sản phẩm chưa chọn)
            for (Item item : items) {
                cartDAO.removeItem(cart.getCartID(), item.getVariant().getVariantID());
            }

            conn.commit(); // Lưu tất cả thay đổi

            // Cập nhật số lượng giỏ hàng trên menu
            List<Item> remaining = cartDAO.getCartItems(cart.getCartID());
            session.setAttribute("cartSize", remaining.size());
            session.removeAttribute("selectedItems");

            response.sendRedirect("thankyou.jsp");

        } catch (Exception e) {
            // Có lỗi → rollback toàn bộ, không lưu gì cả
            try { if (conn != null) conn.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
            e.printStackTrace();
            response.sendRedirect("error.jsp");
        } finally {
            // Luôn đóng connection dù thành công hay thất bại
            try {
                if (conn != null) { conn.setAutoCommit(true); conn.close(); }
            } catch (Exception e) { e.printStackTrace(); }
        }
    }
}
