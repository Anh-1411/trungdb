package controller;

import entity.Category;
import entity.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import model.CategoryDAO;
import model.ProductDAO;

/**
 * Xử lý trang chủ: hiển thị sản phẩm, tìm kiếm, lọc theo danh mục, phân trang.
 * URL: /home
 */
@WebServlet(name = "HomeController", urlPatterns = {"/home"})
public class HomeController extends HttpServlet {

    /**
     * GET: Hiển thị danh sách sản phẩm.
     * Có 3 chế độ:
     *   1. Tìm kiếm theo tên (txtSearch)
     *   2. Lọc theo danh mục (cid)
     *   3. Trang chủ bình thường với phân trang (index)
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        ProductDAO productDAO = new ProductDAO();
        CategoryDAO categoryDAO = new CategoryDAO();

        String cidRaw    = request.getParameter("cid");
        String txtSearch = request.getParameter("txtSearch");
        String indexRaw  = request.getParameter("index");

        // Trang hiện tại (mặc định là 1)
        int index = 1;
        if (indexRaw != null) {
            try { index = Integer.parseInt(indexRaw); }
            catch (NumberFormatException e) { index = 1; }
        }

        List<Product> products;
        int endPage = 0;

        if (txtSearch != null && !txtSearch.trim().isEmpty()) {
            // Chế độ 1: Tìm kiếm theo tên sản phẩm
            products = productDAO.search(txtSearch.trim());

        } else if (cidRaw != null && !cidRaw.trim().isEmpty()) {
            // Chế độ 2: Lọc theo danh mục
            try {
                products = productDAO.getProductsByCategory(Integer.parseInt(cidRaw));
            } catch (NumberFormatException e) {
                products = productDAO.getNext6Product(index);
                endPage = productDAO.getTotalPage();
            }

        } else {
            // Chế độ 3: Trang chủ với phân trang (6 sản phẩm/trang)
            products = productDAO.getNext6Product(index);
            endPage = productDAO.getTotalPage();
        }

        // Truyền dữ liệu sang JSP
        request.setAttribute("data",       products);
        request.setAttribute("categories", categoryDAO.getAll());
        request.setAttribute("tag",        cidRaw);
        request.setAttribute("txtS",       txtSearch);
        request.setAttribute("endP",       endPage);
        request.setAttribute("saveIndex",  index);

        request.getRequestDispatcher("home.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
