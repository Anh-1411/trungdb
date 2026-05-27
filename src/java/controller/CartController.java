package controller;

import entity.Cart;
import entity.Item;
import entity.ProductVariant;
import entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import model.CartDAO;
import model.CategoryDAO;
import model.ProductVariantDAO;

/**
 * Xử lý giỏ hàng: thêm, bớt, xóa sản phẩm.
 * URL: /cart
 * Tham số:
 *   action = add    → thêm 1 sản phẩm
 *   action = minus  → giảm 1 sản phẩm (nếu còn 1 thì xóa luôn)
 *   action = remove → xóa hẳn sản phẩm khỏi giỏ
 *   pid = variantID của sản phẩm cần thao tác
 */
@WebServlet(name = "CartController", urlPatterns = {"/cart"})
public class CartController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("acc");

        // Chưa đăng nhập → về trang login
        if (user == null) {
            response.sendRedirect("login");
            return;
        }

        CartDAO cartDAO = new CartDAO();
        ProductVariantDAO variantDAO = new ProductVariantDAO();

        // Lấy giỏ hàng đang active, nếu chưa có thì tạo mới
        Cart cart = cartDAO.getActiveCart(user.getUserID());
        if (cart == null) {
            cartDAO.createCart(user.getUserID());
            cart = cartDAO.getActiveCart(user.getUserID());
        }

        String action = request.getParameter("action");
        String pidStr = request.getParameter("pid");

        // Có thao tác với sản phẩm cụ thể
        if (pidStr != null && !pidStr.isEmpty()) {
            try {
                int variantID = Integer.parseInt(pidStr);
                ProductVariant variant = variantDAO.getVariantByID(variantID);

                // Chỉ xử lý nếu sản phẩm còn hàng
                if (variant != null && variant.getStock() > 0) {

                    if ("add".equals(action)) {
                        // Thêm 1 sản phẩm vào giỏ
                        cartDAO.addToCart(cart.getCartID(), variantID, 1);

                    } else if ("minus".equals(action)) {
                        // Giảm số lượng: nếu còn 1 thì xóa luôn
                        List<Item> items = cartDAO.getCartItems(cart.getCartID());
                        for (Item item : items) {
                            if (item.getVariant().getVariantID() == variantID) {
                                if (item.getQuantity() > 1) {
                                    cartDAO.updateQuantity(cart.getCartID(), variantID, item.getQuantity() - 1);
                                } else {
                                    cartDAO.removeItem(cart.getCartID(), variantID);
                                }
                                break;
                            }
                        }

                    } else if ("remove".equals(action)) {
                        // Xóa hẳn sản phẩm khỏi giỏ
                        cartDAO.removeItem(cart.getCartID(), variantID);
                    }
                }

            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }

        // Load lại danh sách giỏ hàng sau khi thao tác
        List<Item> items = cartDAO.getCartItems(cart.getCartID());
        session.setAttribute("cartSize", items.size()); // cập nhật số lượng trên menu
        request.setAttribute("cartItems", items);
        request.setAttribute("categories", new CategoryDAO().getAll());

        request.getRequestDispatcher("cart.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
