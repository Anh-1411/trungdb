package controller;

import entity.Review;
import entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import model.ReviewDAO;

/**
 * Xử lý đánh giá sản phẩm.
 * URL: /review
 *
 * GET:  Dành cho ADMIN - xem toàn bộ danh sách đánh giá
 * POST: Dành cho khách hàng - thêm hoặc xóa đánh giá
 *
 * Điều kiện để được đánh giá:
 *   - BANK + PAID: được review ngay sau khi thanh toán
 *   - COD + Completed: được review sau khi nhân viên xác nhận giao hàng thành công
 *   - Mỗi lần mua hợp lệ = 1 lượt review (mua 2 lần = 2 lượt)
 */
@WebServlet(name = "ReviewController", urlPatterns = {"/review"})
public class ReviewController extends HttpServlet {

    /**
     * GET: Hiển thị tất cả đánh giá (chỉ ADMIN mới vào được).
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User acc = (User) session.getAttribute("acc");

        // Chưa đăng nhập
        if (acc == null) {
            session.setAttribute("error", "Bạn cần đăng nhập.");
            response.sendRedirect("login");
            return;
        }

        // Không phải ADMIN
        if (!"ADMIN".equalsIgnoreCase(acc.getRole())) {
            session.setAttribute("error", "Bạn không có quyền truy cập.");
            response.sendRedirect("home");
            return;
        }

        try {
            ReviewDAO dao = new ReviewDAO();
            List<Review> list = dao.getAllReviews();
            request.setAttribute("reviews", list);
            request.setAttribute("user", acc);
            request.getRequestDispatcher("view-reviews.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * POST: Xử lý thêm hoặc xóa đánh giá.
     * Tham số: action = "add" hoặc "delete"
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        User acc = (User) session.getAttribute("acc");

        // Chưa đăng nhập
        if (acc == null) {
            session.setAttribute("error", "Vui lòng đăng nhập để thực hiện chức năng này.");
            response.sendRedirect("login");
            return;
        }

        String action = request.getParameter("action");
        ReviewDAO dao = new ReviewDAO();
        int userID = acc.getUserID();

        try {

            // ==================
            // THÊM ĐÁNH GIÁ
            // ==================
            if ("add".equals(action)) {

                int productID = Integer.parseInt(request.getParameter("productID"));
                int rating    = Integer.parseInt(request.getParameter("rating"));
                String comment = request.getParameter("comment");

                // Kiểm tra còn lượt review không
                if (!dao.canUserReview(userID, productID)) {
                    session.setAttribute("error",
                            "Bạn không có lượt đánh giá. Cần mua bằng BANK (đã thanh toán) hoặc COD (đã giao thành công).");
                    response.sendRedirect("detail?pid=" + productID);
                    return;
                }

                // Tạo và lưu đánh giá
                Review r = new Review();
                r.setProductID(productID);
                r.setUserID(userID);
                r.setRating(rating);
                r.setComment(comment);
                dao.insertReview(r);

                session.setAttribute("success", "Đánh giá đã được gửi.");
                response.sendRedirect("detail?pid=" + productID);
            }

            // ==================
            // XÓA ĐÁNH GIÁ
            // ==================
            else if ("delete".equals(action)) {

                int reviewID = Integer.parseInt(request.getParameter("reviewID"));
                String redirectTo = request.getParameter("redirectTo");

                Review review = dao.getReviewByID(reviewID);

                // Chỉ cho xóa nếu là chủ review hoặc ADMIN
                if (review != null &&
                        (review.getUserID() == userID || "ADMIN".equalsIgnoreCase(acc.getRole()))) {
                    dao.deleteReview(reviewID);
                    session.setAttribute("success", "Xóa đánh giá thành công.");
                }

                // Nếu xóa từ trang detail (customer) → quay lại detail
                // Nếu xóa từ trang admin → quay lại danh sách review
                if ("detail".equals(redirectTo)) {
                    int productID = Integer.parseInt(request.getParameter("productID"));
                    response.sendRedirect("detail?pid=" + productID);
                } else {
                    response.sendRedirect("review");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
