package model;

import entity.OrderDetail;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDetailDAO extends DBContext {

    private final Connection conn;

    public OrderDetailDAO() {
        this.conn = null; // dùng getConnection() mỗi lần
    }

    public OrderDetailDAO(Connection conn) {
        this.conn = conn; // dùng transaction connection
    }

    private Connection getConn() throws SQLException {
        if (conn != null) return conn;
        return getConnection();
    }

    public List<OrderDetail> getOrderDetailsByOrderID(int orderID) {
        List<OrderDetail> list = new ArrayList<>();

        String sql = """
            SELECT 
                od.OrderID, od.VariantID, od.Quantity, od.UnitPrice,
                p.ProductName, pv.Color, pv.Size
            FROM OrderDetails od
            JOIN ProductVariants pv ON od.VariantID = pv.VariantID
            JOIN Products p ON pv.ProductID = p.ProductID
            WHERE od.OrderID = ?
        """;

        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, orderID);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                OrderDetail od = new OrderDetail();
                od.setOrderID(rs.getInt("OrderID"));
                od.setVariantID(rs.getInt("VariantID"));
                od.setQuantity(rs.getInt("Quantity"));
                od.setUnitPrice(rs.getDouble("UnitPrice"));
                od.setProductName(rs.getString("ProductName"));
                od.setColor(rs.getString("Color"));
                od.setSize(rs.getString("Size"));
                list.add(od);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy OrderDetail", e);
        }
        return list;
    }

    public void insertOrderDetail(int orderID, int variantID, int quantity, double unitPrice) throws SQLException {
        String sql = "INSERT INTO OrderDetails (OrderID, VariantID, Quantity, UnitPrice) VALUES (?, ?, ?, ?)";
        // Khi dùng trong transaction, conn không null, không đóng
        Connection c = getConn();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, orderID);
            ps.setInt(2, variantID);
            ps.setInt(3, quantity);
            ps.setDouble(4, unitPrice);
            ps.executeUpdate();
        }
    }

    public void deleteOrderDetailsByVariantID(int variantID) throws SQLException {
        String sql = "DELETE FROM OrderDetails WHERE VariantID = ?";
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, variantID);
            ps.executeUpdate();
        }
    }
}
