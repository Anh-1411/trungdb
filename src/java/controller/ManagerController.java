package controller;

import entity.Product;
import entity.ProductVariant;
import entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import model.CategoryDAO;
import model.DashboardDAO;
import model.ProductDAO;
import model.ProductVariantDAO;
import model.ReviewDAO;
import model.OrderDetailDAO;
import model.UserDAO;

/**
 * Controller trung tâm cho trang quản lý (ADMIN/EMPLOYEE).
 * Xử lý nhiều URL liên quan đến quản lý sản phẩm, biến thể, nhân viên.
 *
 * Các URL được xử lý:
 *   GET  /manager        → Danh sách sản phẩm (có tìm kiếm)
 *   GET  /edit-product   → Form chỉnh sửa sản phẩm
 *   GET  /delete-product → Xóa sản phẩm (kèm xóa review, variant, orderDetail liên quan)
 *   GET  /delete-variant → Xóa 1 biến thể sản phẩm
 *   GET  /add-employee   → Form thêm nhân viên (chỉ ADMIN)
 *   GET  /view-reviews   → Xem đánh giá (theo sản phẩm hoặc tất cả)
 *   POST /add-product    → Thêm sản phẩm mới
 *   POST /edit-product   → Lưu chỉnh sửa sản phẩm
 *   POST /add-variant    → Thêm biến thể mới cho sản phẩm
 *   POST /edit-variant   → Lưu chỉnh sửa biến thể
 *   POST /add-employee   → Lưu nhân viên mới (chỉ ADMIN)
 */
@WebServlet(
        name = "ManagerController",
        urlPatterns = {
            "/manager", "/add-product", "/edit-product", "/delete-product",
            "/add-variant", "/edit-variant", "/delete-variant",
            "/add-employee", "/view-reviews"
        }
)
public class ManagerController extends HttpServlet {

    /* ========================== GET ========================== */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        ProductDAO pDao       = new ProductDAO();
        CategoryDAO cDao      = new CategoryDAO();
        ProductVariantDAO vDao = new ProductVariantDAO();
        ReviewDAO rDao        = new ReviewDAO();
        OrderDetailDAO odDao  = new OrderDetailDAO();

        switch (path) {

            // Trang danh sách sản phẩm, có hỗ trợ tìm kiếm
            case "/manager": {
                String txtSearch = request.getParameter("txtSearch");
                if (txtSearch == null || txtSearch.trim().isEmpty()) {
                    request.setAttribute("data", pDao.getAllProductsAdmin()); // Lấy tất cả (kể cả inactive)
                } else {
                    request.setAttribute("data", pDao.search(txtSearch.trim()));
                }
                request.setAttribute("categories", cDao.getAll());
                request.getRequestDispatcher("productmanager.jsp").forward(request, response);
                break;
            }

            // Form thêm nhân viên - chỉ ADMIN mới được vào
            case "/add-employee": {
                User acc = (User) request.getSession().getAttribute("acc");
                if (acc == null || !"ADMIN".equals(acc.getRole())) {
                    response.sendRedirect("login");
                    return;
                }
                request.getRequestDispatcher("addemployee.jsp").forward(request, response);
                break;
            }

            // Form chỉnh sửa sản phẩm - load thông tin sản phẩm + danh mục + biến thể
            case "/edit-product": {
                String pidRaw = request.getParameter("pid");
                if (pidRaw == null || pidRaw.isEmpty()) {
                    response.sendRedirect("manager");
                    return;
                }
                int pid = Integer.parseInt(pidRaw);
                request.setAttribute("st",         pDao.getProductByID(pid));
                request.setAttribute("categories", cDao.getAll());
                request.setAttribute("variants",   vDao.getVariantsByProductID(pid));
                request.getRequestDispatcher("editproduct.jsp").forward(request, response);
                break;
            }

            // Xóa sản phẩm - phải xóa theo thứ tự: review → orderDetail → variant → product
            // (vì có ràng buộc khóa ngoại trong database)
            case "/delete-product": {
                String pidRaw = request.getParameter("pid");
                if (pidRaw == null || pidRaw.isEmpty()) {
                    response.sendRedirect("manager");
                    return;
                }
                int pid = Integer.parseInt(pidRaw);
                try {
                    rDao.deleteReviewsByProductID(pid);                    // 1. Xóa review
                    List<ProductVariant> variants = vDao.getVariantsByProductID(pid);
                    for (ProductVariant v : variants) {
                        odDao.deleteOrderDetailsByVariantID(v.getVariantID()); // 2. Xóa orderDetail
                    }
                    vDao.deleteVariantsByProductID(pid);                   // 3. Xóa variant
                    boolean success = pDao.deleteProduct(pid);             // 4. Xóa sản phẩm
                    response.sendRedirect(success ? "manager?msg=delete_success" : "manager?msg=delete_fail");
                } catch (Exception e) {
                    e.printStackTrace();
                    response.sendRedirect("manager?msg=delete_fail");
                }
                break;
            }

            // Xóa 1 biến thể - xóa orderDetail liên quan trước, rồi mới xóa variant
            case "/delete-variant": {
                String vidRaw = request.getParameter("variantID");
                String pidRaw = request.getParameter("productID");
                if (vidRaw == null || pidRaw == null) {
                    response.sendRedirect("manager");
                    return;
                }
                try {
                    odDao.deleteOrderDetailsByVariantID(Integer.parseInt(vidRaw));
                    vDao.deleteVariant(Integer.parseInt(vidRaw));
                } catch (Exception e) {
                    e.printStackTrace();
                }
                response.sendRedirect("edit-product?pid=" + pidRaw);
                break;
            }

            // Xem đánh giá - nếu có pid thì lọc theo sản phẩm, không thì lấy tất cả
            case "/view-reviews": {
                String pidRaw = request.getParameter("pid");
                if (pidRaw != null && !pidRaw.isEmpty()) {
                    request.setAttribute("reviews", rDao.getReviewsByProductID(Integer.parseInt(pidRaw)));
                } else {
                    request.setAttribute("reviews", rDao.getAllReviews());
                }
                request.getRequestDispatcher("view-reviews.jsp").forward(request, response);
                break;
            }
        }
    }

    /* ========================== POST ========================== */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String path = request.getServletPath();

        ProductDAO pDao       = new ProductDAO();
        ProductVariantDAO vDao = new ProductVariantDAO();

        // Thêm sản phẩm mới
        if ("/add-product".equals(path)) {
            try {
                Product p = new Product(0,
                        request.getParameter("name"),
                        Integer.parseInt(request.getParameter("category")),
                        request.getParameter("description"),
                        Double.parseDouble(request.getParameter("price")),
                        request.getParameter("image"),
                        request.getParameter("status")
                );
                boolean success = pDao.insertProduct(p);
                response.sendRedirect(success ? "manager?msg=add_success" : "manager?msg=add_fail");
            } catch (Exception e) {
                e.printStackTrace();
                response.sendRedirect("manager?msg=add_fail");
            }
            return;
        }

        // Chỉnh sửa sản phẩm
        if ("/edit-product".equals(path)) {
            try {
                Product p = new Product(
                        Integer.parseInt(request.getParameter("productID")),
                        request.getParameter("name"),
                        Integer.parseInt(request.getParameter("category")),
                        request.getParameter("description"),
                        Double.parseDouble(request.getParameter("price")),
                        request.getParameter("image"),
                        request.getParameter("status")
                );
                boolean success = pDao.updateProduct(p);
                response.sendRedirect(success ? "manager?msg=update_success" : "manager?msg=update_fail");
            } catch (Exception e) {
                e.printStackTrace();
                response.sendRedirect("manager?msg=update_fail");
            }
            return;
        }

        // Thêm biến thể mới cho sản phẩm
        if ("/add-variant".equals(path)) {
            try {
                int productID = Integer.parseInt(request.getParameter("productID"));
                vDao.insertVariant(new ProductVariant(0, productID,
                        request.getParameter("size"),
                        request.getParameter("color"),
                        Double.parseDouble(request.getParameter("price")),
                        Integer.parseInt(request.getParameter("stock"))
                ));
                response.sendRedirect("edit-product?pid=" + productID);
            } catch (Exception e) {
                e.printStackTrace();
                response.sendRedirect("manager");
            }
            return;
        }

        // Chỉnh sửa biến thể
        if ("/edit-variant".equals(path)) {
            try {
                int productID = Integer.parseInt(request.getParameter("productID"));
                vDao.updateVariant(new ProductVariant(
                        Integer.parseInt(request.getParameter("variantID")),
                        productID,
                        request.getParameter("size"),
                        request.getParameter("color"),
                        Double.parseDouble(request.getParameter("price")),
                        Integer.parseInt(request.getParameter("stock"))
                ));
                response.sendRedirect("edit-product?pid=" + productID);
            } catch (Exception e) {
                e.printStackTrace();
                response.sendRedirect("manager");
            }
            return;
        }

        // Thêm nhân viên mới - chỉ ADMIN
        if ("/add-employee".equals(path)) {
            User acc = (User) request.getSession().getAttribute("acc");
            if (acc == null || !"ADMIN".equals(acc.getRole())) {
                response.sendRedirect("login");
                return;
            }

            // Lấy và trim dữ liệu form
            String username = request.getParameter("username") != null ? request.getParameter("username").trim() : "";
            String password = request.getParameter("password") != null ? request.getParameter("password").trim() : "";
            String fullName = request.getParameter("fullName") != null ? request.getParameter("fullName").trim() : "";
            String email    = request.getParameter("email")    != null ? request.getParameter("email").trim()    : "";

            // Validate dữ liệu
            String error = null;
            if (username.length() < 6 || username.length() > 20)  error = "Username phải từ 6 - 20 ký tự!";
            else if (password.length() < 6 || password.length() > 30) error = "Password phải từ 6 - 30 ký tự!";
            else if (fullName.length() < 6 || fullName.length() > 50) error = "Full Name phải từ 6 - 50 ký tự!";
            else if (email.isEmpty()) error = "Email không được để trống!";
            else if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")) error = "Email không đúng định dạng!";

            if (error != null) {
                request.setAttribute("error", error);
                request.getRequestDispatcher("addemployee.jsp").forward(request, response);
                return;
            }

            UserDAO uDao = new UserDAO();
            if (uDao.isUsernameExist(username)) {
                request.setAttribute("error", "Username đã tồn tại!");
                request.getRequestDispatcher("addemployee.jsp").forward(request, response);
                return;
            }

            boolean success = uDao.insertEmployee(username, password, fullName, email);
            if (success) {
                response.sendRedirect("manager?msg=employee_added");
            } else {
                request.setAttribute("error", "Thêm nhân viên thất bại!");
                request.getRequestDispatcher("addemployee.jsp").forward(request, response);
            }
            return;
        }

        response.sendRedirect("manager");
    }
}
