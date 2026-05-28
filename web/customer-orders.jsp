<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Lịch sử đơn hàng</title>
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@4.6.2/dist/css/bootstrap.min.css">
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
        <style>
            body {
                background: #f8f9fa;
            }
            .order-card {
                border: none;
                border-radius: 12px;
                box-shadow: 0 2px 12px rgba(0,0,0,0.08);
                margin-bottom: 16px;
                transition: transform 0.2s;
            }
            .order-card:hover {
                transform: translateY(-2px);
            }
            .status-badge {
                font-size: 13px;
                padding: 5px 12px;
                border-radius: 20px;
                font-weight: 600;
            }
            .status-Pending    {
                background: #fff3cd;
                color: #856404;
            }
            .status-Processing {
                background: #cfe2ff;
                color: #084298;
            }
            .status-Shipping   {
                background: #cff4fc;
                color: #055160;
            }
            .status-Completed  {
                background: #d1e7dd;
                color: #0f5132;
            }
            .status-Cancelled  {
                background: #f8d7da;
                color: #842029;
            }
            .pay-badge {
                font-size: 12px;
                padding: 4px 10px;
                border-radius: 20px;
                font-weight: 600;
            }
            .pay-PAID   {
                background: #d1e7dd;
                color: #0f5132;
            }
            .pay-UNPAID {
                background: #fff3cd;
                color: #856404;
            }
        </style>
    </head>
    <body>
        <jsp:include page="common/menu.jsp"/>

        <div class="container mt-4 mb-5">
            <h4 class="mb-4"><i class="fas fa-history mr-2"></i>Lịch sử đơn hàng của tôi</h4>

            <c:if test="${not empty sessionScope.success}">
                <div class="alert alert-success">${sessionScope.success}</div>
                <c:remove var="success" scope="session"/>
            </c:if>

            <c:choose>
                <c:when test="${empty orders}">
                    <div class="text-center py-5 text-muted">
                        <i class="fas fa-box-open fa-3x mb-3 d-block"></i>
                        Bạn chưa có đơn hàng nào.
                        <a href="home" class="d-block mt-2">Mua ngay</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <c:forEach var="o" items="${orders}">
                        <div class="card order-card">
                            <div class="card-body">
                                <div class="d-flex justify-content-between align-items-start">
                                    <div>
                                        <h6 class="mb-1 font-weight-bold">
                                            Đơn hàng #${o.orderID}
                                        </h6>
                                        <small class="text-muted">
                                            <i class="fas fa-clock mr-1"></i>
                                            <fmt:formatDate value="${o.orderDate}" pattern="dd/MM/yyyy HH:mm"/>
                                        </small>
                                    </div>
                                    <div class="text-right">
                                        <span class="status-badge status-${o.status}">${o.status}</span>
                                    </div>
                                </div>

                                <hr class="my-2">

                                <div class="row align-items-center">
                                    <div class="col-md-4">
                                        <small class="text-muted">Tổng tiền</small>
                                        <div class="font-weight-bold text-danger">
                                            <fmt:formatNumber value="${o.totalPrice}" type="number"/> $
                                        </div>
                                    </div>
                                    <div class="col-md-3">
                                        <small class="text-muted">Thanh toán</small>
                                        <div>
                                            <span class="pay-badge pay-${o.paymentStatus}">${o.paymentStatus}</span>
                                        </div>
                                    </div>
                                    <div class="col-md-3">
                                        <small class="text-muted">Phương thức</small>
                                        <div class="font-weight-bold">${o.paymentMethod}</div>
                                    </div>
                                    <div class="col-md-2 text-right">
                                        <a href="my-orders?orderID=${o.orderID}"
                                           class="btn btn-sm btn-outline-primary">
                                            <i class="fas fa-eye mr-1"></i>Chi tiết
                                        </a>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </div>

        <jsp:include page="common/footer.jsp"/>
    </body>
</html>
