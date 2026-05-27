package controller;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.DashboardDAO;

/**
 * Xử lý trang Dashboard (tổng quan) dành cho ADMIN.
 * URL: /dashboard
 * - Hiển thị các thống kê: tổng sản phẩm, đã bán, doanh thu
 * - Danh sách khách hàng và nhân viên
 */
@WebServlet(name = "DashboardController", urlPatterns = {"/dashboard"})
public class DashboardController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        DashboardDAO dao = new DashboardDAO();

        // Lấy các số liệu thống kê và truyền sang JSP
        request.setAttribute("totalProducts", dao.getTotalProducts());  // Tổng số sản phẩm
        request.setAttribute("soldProducts",  dao.getSoldProducts());   // Số sản phẩm đã bán
        request.setAttribute("totalRevenue",  dao.getTotalRevenue());   // Tổng doanh thu
        request.setAttribute("customerList",  dao.getCustomerList());   // Danh sách khách hàng
        request.setAttribute("employeeList",  dao.getEmployeeList());   // Danh sách nhân viên

        request.getRequestDispatcher("dashboard.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
