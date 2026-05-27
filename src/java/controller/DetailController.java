package controller;

import entity.Product;
import entity.ProductVariant;
import entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import model.ProductDAO;
import model.ProductVariantDAO;
import model.ReviewDAO;

/**
 * Xử lý trang chi tiết sản phẩm.
 * URL: /detail?pid=...
 * - Hiển thị thông tin sản phẩm, các biến thể (size/màu), đánh giá
 * - Kiểm tra xem user hiện tại có được phép review không
 */
@WebServlet(name = "DetailController", urlPatterns = {"/detail"})
public class DetailController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pidRaw = request.getParameter("pid");

        // Không có pid → về trang chủ
        if (pidRaw == null || pidRaw.isEmpty()) {
            response.sendRedirect("home");
            return;
        }

        try {
            int productId = Integer.parseInt(pidRaw);

            ProductDAO productDAO       = new ProductDAO();
            ProductVariantDAO variantDAO = new ProductVariantDAO();
            ReviewDAO reviewDAO         = new ReviewDAO();

            // Lấy thông tin sản phẩm
            Product product = productDAO.getProductByID(productId);
            if (product == null) {
                response.sendRedirect("home");
                return;
            }

            // Lấy danh sách biến thể (size, màu, tồn kho)
            List<ProductVariant> variants = variantDAO.getVariantsByProductID(productId);

            // Lấy danh sách đánh giá và điểm trung bình
            request.setAttribute("reviews",   reviewDAO.getReviewsByProductID(productId));
            request.setAttribute("avgRating", reviewDAO.getAverageRating(productId));

            // Kiểm tra user có được phép review không:
            // - BANK + PAID: được review ngay
            // - COD + Completed: được review sau khi nhận hàng
            // - Mỗi lần mua hợp lệ = 1 lượt review
            boolean canReview = false;
            HttpSession session = request.getSession();
            User user = (User) session.getAttribute("acc");
            if (user != null) {
                canReview = reviewDAO.canUserReview(user.getUserID(), productId);
            }

            request.setAttribute("canReview", canReview);
            request.setAttribute("product",   product);
            request.setAttribute("variants",  variants);

            request.getRequestDispatcher("detail.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            response.sendRedirect("home");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
