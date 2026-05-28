<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Chi tiáº¿t ÄÆ¡n hÃ ng #${order.orderID}</title>
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@4.6.2/dist/css/bootstrap.min.css">
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
        <style>
            body {
                background: #f8f9fa;
            }
            .detail-card {
                border: none;
                border-radius: 12px;
                box-shadow: 0 2px 12px rgba(0,0,0,0.08);
            }
            .info-label {
                font-size: 12px;
                color: #6c757d;
                text-transform: uppercase;
                font-weight: 600;
            }
            .info-value {
                font-size: 15px;
                font-weight: 600;
            }
            .status-badge {
                font-size: 13px;
                padding: 5px 14px;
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
            .pay-PAID   {
                background: #d1e7dd;
                color: #0f5132;
                padding: 4px 10px;
                border-radius: 20px;
                font-size: 12px;
                font-weight: 600;
            }
            .pay-UNPAID {
                background: #fff3cd;
                color: #856404;
                padding: 4px 10px;
                border-radius: 20px;
                font-size: 12px;
                font-weight: 600;
            }

            /* Timeline tráº¡ng thÃ¡i */
            .timeline {
                display: flex;
                justify-content: space-between;
                position: relative;
                margin: 20px 0;
            }
            .timeline::before {
                content: '';
                position: absolute;
                top: 18px;
                left: 0;
                right: 0;
                height: 3px;
                background: #dee2e6;
                z-index: 0;
            }
            .timeline-step {
                text-align: center;
                flex: 1;
                position: relative;
                z-index: 1;
            }
            .timeline-dot {
                width: 36px;
                height: 36px;
                border-radius: 50%;
                background: #dee2e6;
                display: flex;
                align-items: center;
                justify-content: center;
                margin: 0 auto 6px;
                font-size: 14px;
                color: #fff;
            }
            .timeline-dot.active {
                background: #198754;
            }
            .timeline-dot.current {
                background: #0d6efd;
                box-shadow: 0 0 0 4px rgba(13,110,253,0.2);
            }
            .timeline-dot.cancelled {
                background: #dc3545;
            }
            .timeline-label {
                font-size: 11px;
                color: #6c757d;
                font-weight: 600;
            }
            .timeline-label.active {
                color: #198754;
            }
            .timeline-label.current {
                color: #0d6efd;
            }
        </style>
    </head>
    <body>
        <jsp:include page="common/menu.jsp"/>

        <div class="container mt-4 mb-5">
            <a href="my-orders" class="btn btn-sm btn-outline-secondary mb-3">
                <i class="fas fa-arrow-left mr-1"></i> Quay lại
            </a>

            <div class="card detail-card mb-4">
                <div class="card-body">
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <h5 class="mb-0 font-weight-bold">
                            <i class="fas fa-file-invoice mr-2 text-primary"></i>
                            Đơn hàng #${order.orderID}
                        </h5>
                        <span class="status-badge status-${order.status}">${order.status}</span>
                    </div>

                    <!-- TIMELINE -->
                    <c:set var="s" value="${order.status}"/>
                    <div class="timeline">
                        <div class="timeline-step">
                            <div class="timeline-dot ${'Pending' eq s ? 'current' : (s eq 'Processing' or s eq 'Shipping' or s eq 'Completed') ? 'active' : ''}">
                                <i class="fas fa-shopping-cart"></i>
                            </div>
                            <div class="timeline-label ${'Pending' eq s ? 'current' : (s eq 'Processing' or s eq 'Shipping' or s eq 'Completed') ? 'active' : ''}">Đặt hàng</div>
                        </div>
                        <div class="timeline-step">
                            <div class="timeline-dot ${'Processing' eq s ? 'current' : (s eq 'Shipping' or s eq 'Completed') ? 'active' : ''}">
                                <i class="fas fa-cog"></i>
                            </div>
                            <div class="timeline-label ${'Processing' eq s ? 'current' : (s eq 'Shipping' or s eq 'Completed') ? 'active' : ''}">Xử lý</div>
                        </div>
                        <div class="timeline-step">
                            <div class="timeline-dot ${'Shipping' eq s ? 'current' : s eq 'Completed' ? 'active' : ''}">
                                <i class="fas fa-truck"></i>
                            </div>
                            <div class="timeline-label ${'Shipping' eq s ? 'current' : s eq 'Completed' ? 'active' : ''}">Giao hàng</div>
                        </div>
                        <div class="timeline-step">
                            <div class="timeline-dot ${s eq 'Completed' ? 'active' : s eq 'Cancelled' ? 'cancelled' : ''}">
                                <i class="fas ${s eq 'Cancelled' ? 'fa-times' : 'fa-check'}"></i>
                            </div>
                            <div class="timeline-label ${s eq 'Completed' ? 'active' : ''}">
                                ${s eq 'Cancelled' ? 'Đã hủy' : 'Hoàn thành'}
                            </div>
                        </div>
                    </div>

                    <hr>

                    <!-- THÃNG TIN ÄÆ N HÃNG -->
                    <div class="row">
                        <div class="col-md-3 mb-3">
                            <div class="info-label">Ngày đặt</div>
                            <div class="info-value">
                                <fmt:formatDate value="${order.orderDate}" pattern="dd/MM/yyyy HH:mm"/>
                            </div>
                        </div>
                        <div class="col-md-3 mb-3">
                            <div class="info-label">Phương thức</div>
                            <div class="info-value">${order.paymentMethod}</div>
                        </div>
                        <div class="col-md-3 mb-3">
                            <div class="info-label">Thanh toán</div>
                            <div><span class="pay-${order.paymentStatus}">${order.paymentStatus}</span></div>
                        </div>
                        <div class="col-md-3 mb-3">
                            <div class="info-label">Phone number</div>
                            <div class="info-value">${order.phoneNumber}</div>
                        </div>
                        <div class="col-12">
                            <div class="info-label">Địa chỉ giao hàng</div>
                            <div class="info-value">${order.shippingAddress}</div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Báº¢NG Sáº¢N PHáº¨M -->
            <div class="card detail-card">
                <div class="card-header bg-white font-weight-bold">
                    <i class="fas fa-box mr-2 text-primary"></i>Sản phẩm trong đơn
                </div>
                <div class="card-body p-0">
                    <table class="table mb-0">
                        <thead class="thead-light">
                            <tr>
                                <th>Sản phẩm</th>
                                <th class="text-center">Số lượng</th>
                                <th class="text-right">Đơn giá</th>
                                <th class="text-right">Thành tiền</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:set var="total" value="0"/>
                            <c:forEach var="d" items="${orderDetails}">
                                <tr>
                                    <td>
                                        <div class="font-weight-bold">${d.productName}</div>
                                        <small class="text-muted">
                                            Size: ${d.size} | Màu: ${d.color}
                                        </small>
                                    </td>
                                    <td class="text-center">${d.quantity}</td>
                                    <td class="text-right">
                                        <fmt:formatNumber value="${d.unitPrice}" type="number"/> $
                                    </td>
                                    <td class="text-right text-danger font-weight-bold">
                                        <fmt:formatNumber value="${d.quantity * d.unitPrice}" type="number"/> $
                                    </td>
                                </tr>
                                <c:set var="total" value="${total + d.quantity * d.unitPrice}"/>
                            </c:forEach>
                        </tbody>
                        <tfoot>
                            <tr class="bg-light">
                                <th colspan="3" class="text-right">Tổng cộng:</th>
                                <th class="text-right text-danger h5">
                                    <fmt:formatNumber value="${total}" type="number"/> $
                                </th>
                            </tr>
                        </tfoot>
                    </table>
                </div>
            </div>

            <!-- GHI CHÃ BANK -->
            <c:if test="${order.paymentMethod eq 'BANK' and order.paymentStatus eq 'PAID'}">
                <div class="alert alert-success mt-3">
                    <i class="fas fa-check-circle mr-2"></i>
                    Bạn đã thanh toán chuyển khoản. Khi nhận hàng, tổng tiền sẽ là   <strong>0 $</strong>.
                </div>
            </c:if>
            <c:if test="${order.paymentMethod eq 'COD'}">
                <div class="alert alert-warning mt-3">
                    <i class="fas fa-money-bill-wave mr-2"></i>
                    Vui lòng chuẩn bị <strong><fmt:formatNumber value="${order.totalPrice}" type="number"/>$</strong> khi nhận hàng.
                </div>
            </c:if>
        </div>

        <jsp:include page="common/footer.jsp"/>
    </body>
</html>
