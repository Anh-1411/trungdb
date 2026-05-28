<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Chi tiết đơn hàng #${order.orderID} | Admin</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@4.6.2/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/orderdetail.css">
    <style>
        /* Timeline */
        .timeline { display: flex; justify-content: space-between; position: relative; margin: 24px 0 8px; }
        .timeline::before {
            content: ''; position: absolute; top: 20px; left: 5%; right: 5%;
            height: 4px; background: #dee2e6; z-index: 0;
        }
        .timeline-step { text-align: center; flex: 1; position: relative; z-index: 1; }
        .timeline-dot {
            width: 40px; height: 40px; border-radius: 50%;
            background: #dee2e6; color: #fff;
            display: flex; align-items: center; justify-content: center;
            margin: 0 auto 8px; font-size: 15px;
            border: 3px solid #fff; box-shadow: 0 0 0 2px #dee2e6;
        }
        .timeline-dot.done   { background: #28a745; box-shadow: 0 0 0 2px #28a745; }
        .timeline-dot.active { background: #007bff; box-shadow: 0 0 0 4px rgba(0,123,255,.25); }
        .timeline-dot.cancel { background: #dc3545; box-shadow: 0 0 0 2px #dc3545; }
        .timeline-label { font-size: 11px; font-weight: 700; color: #adb5bd; text-transform: uppercase; }
        .timeline-label.done   { color: #28a745; }
        .timeline-label.active { color: #007bff; }

        .info-label { font-size: 11px; font-weight: 700; color: #6c757d; text-transform: uppercase; margin-bottom: 2px; }
        .info-value { font-size: 15px; font-weight: 600; }
        .badge-status { font-size: 13px; padding: 6px 14px; border-radius: 20px; font-weight: 700; }
        .badge-Pending    { background: #fff3cd; color: #856404; }
        .badge-Processing { background: #cfe2ff; color: #084298; }
        .badge-Shipping   { background: #cff4fc; color: #055160; }
        .badge-Completed  { background: #d1e7dd; color: #0f5132; }
        .badge-Cancelled  { background: #f8d7da; color: #842029; }
        .badge-PAID   { background: #d1e7dd; color: #0f5132; font-size: 12px; padding: 4px 10px; border-radius: 20px; font-weight: 700; }
        .badge-UNPAID { background: #fff3cd; color: #856404; font-size: 12px; padding: 4px 10px; border-radius: 20px; font-weight: 700; }
    </style>
</head>
<body>
    <nav class="navbar navbar-dark bg-dark mb-4 shadow">
        <div class="container-fluid">
            <a class="navbar-brand font-weight-bold" href="${pageContext.request.contextPath}/orderhistory">
                <i class="fas fa-running text-warning mr-2"></i>SportStore Admin
            </a>
            <div class="text-white">
                Xin chào, <strong>${sessionScope.acc.fullName}</strong>
                <a href="${pageContext.request.contextPath}/logout" class="text-warning ml-3">
                    <i class="fas fa-sign-out-alt"></i> LOGOUT
                </a>
            </div>
        </div>
    </nav>

    <div class="container-fluid px-4">

        <a href="${pageContext.request.contextPath}/orderhistory" class="btn btn-outline-secondary btn-sm mb-3">
            <i class="fas fa-arrow-left mr-1"></i> Quay lại danh sách
        </a>

        <c:if test="${not empty sessionScope.success}">
            <div class="alert alert-success alert-dismissible fade show">
                <i class="fas fa-check-circle mr-2"></i>${sessionScope.success}
                <button type="button" class="close" data-dismiss="alert"><span>&times;</span></button>
            </div>
            <c:remove var="success" scope="session"/>
        </c:if>

        <!-- HEADER CARD -->
        <div class="card shadow-sm mb-4" style="border-radius:12px; border:none;">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-start mb-3">
                    <div>
                        <h4 class="font-weight-bold mb-1">
                            <i class="fas fa-file-invoice text-primary mr-2"></i>
                            Đơn hàng #${order.orderID}
                        </h4>
                        <small class="text-muted">
                            <i class="fas fa-clock mr-1"></i>
                            <fmt:formatDate value="${order.orderDate}" pattern="dd/MM/yyyy HH:mm"/>
                        </small>
                    </div>
                    <div class="text-right">
                        <span class="badge-status badge-${order.status}">${order.status}</span>
                        <div class="mt-2">
                            <span class="badge-${order.paymentStatus}">${order.paymentStatus}</span>
                            <small class="text-muted ml-1">${order.paymentMethod}</small>
                        </div>
                    </div>
                </div>

                <!-- TIMELINE -->
                <c:set var="s" value="${order.status}"/>
                <div class="timeline">
                    <c:set var="steps" value="Pending,Processing,Shipping,Completed"/>
                    <!-- Pending -->
                    <div class="timeline-step">
                        <div class="timeline-dot ${'Cancelled' eq s ? 'cancel' : (s eq 'Pending') ? 'active' : 'done'}">
                            <i class="fas fa-shopping-cart"></i>
                        </div>
                        <div class="timeline-label ${'Pending' eq s ? 'active' : 'done'}">Đặt hàng</div>
                    </div>
                    <!-- Processing -->
                    <div class="timeline-step">
                        <div class="timeline-dot ${'Cancelled' eq s ? '' : (s eq 'Processing') ? 'active' : (s eq 'Shipping' or s eq 'Completed') ? 'done' : ''}">
                            <i class="fas fa-cog"></i>
                        </div>
                        <div class="timeline-label ${'Processing' eq s ? 'active' : (s eq 'Shipping' or s eq 'Completed') ? 'done' : ''}">Xử lý</div>
                    </div>
                    <!-- Shipping -->
                    <div class="timeline-step">
                        <div class="timeline-dot ${'Cancelled' eq s ? '' : (s eq 'Shipping') ? 'active' : s eq 'Completed' ? 'done' : ''}">
                            <i class="fas fa-truck"></i>
                        </div>
                        <div class="timeline-label ${'Shipping' eq s ? 'active' : s eq 'Completed' ? 'done' : ''}">Đang giao</div>
                    </div>
                    <!-- Completed / Cancelled -->
                    <div class="timeline-step">
                        <div class="timeline-dot ${'Completed' eq s ? 'done' : 'Cancelled' eq s ? 'cancel' : ''}">
                            <i class="fas ${s eq 'Cancelled' ? 'fa-times' : 'fa-check'}"></i>
                        </div>
                        <div class="timeline-label ${'Completed' eq s ? 'done' : ''}">
                            ${'Cancelled' eq s ? 'Đã hủy' : 'Hoàn thành'}
                        </div>
                    </div>
                </div>

                <hr>

                <!-- THÔNG TIN ĐƠN HÀNG -->
                <div class="row mt-3">
                    <div class="col-md-4 mb-3">
                        <div class="info-label">Địa chỉ giao hàng</div>
                        <div class="info-value">${order.shippingAddress}</div>
                    </div>
                    <div class="col-md-3 mb-3">
                        <div class="info-label">Số điện thoại</div>
                        <div class="info-value">${order.phoneNumber}</div>
                    </div>
                    <div class="col-md-2 mb-3">
                        <div class="info-label">Tổng tiền</div>
                        <div class="info-value text-danger">
                            <fmt:formatNumber value="${order.totalPrice}" type="number"/> $
                        </div>
                    </div>
                    <div class="col-md-3 mb-3">
                        <div class="info-label">Tiền thu khi giao</div>
                        <c:choose>
                            <c:when test="${order.paymentMethod eq 'BANK' and order.paymentStatus eq 'PAID'}">
                                <div class="info-value text-success">0 $ <small>(đã chuyển khoản)</small></div>
                            </c:when>
                            <c:otherwise>
                                <div class="info-value text-danger font-weight-bold">
                                    <fmt:formatNumber value="${order.totalPrice}" type="number"/> $
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <!-- CẬP NHẬT TRẠNG THÁI -->
                <c:if test="${order.status ne 'Completed' and order.status ne 'Cancelled'}">
                    <div class="border rounded p-3 bg-light mt-2">
                        <strong class="d-block mb-2">
                            <i class="fas fa-edit mr-1 text-primary"></i>Cập nhật trạng thái đơn hàng
                        </strong>
                        <form action="${pageContext.request.contextPath}/orderdetail" method="post" class="form-inline">
                            <input type="hidden" name="orderID" value="${order.orderID}">
                            <select name="status" class="form-control form-control-sm mr-2" style="min-width:160px;">
                                <option value="Pending"    ${order.status eq 'Pending'    ? 'selected' : ''}>Pending - Chờ xử lý</option>
                                <option value="Processing" ${order.status eq 'Processing' ? 'selected' : ''}>Processing - Đang xử lý</option>
                                <option value="Shipping"   ${order.status eq 'Shipping'   ? 'selected' : ''}>Shipping - Đang giao</option>
                                <option value="Completed"  ${order.status eq 'Completed'  ? 'selected' : ''}>Completed - Đã giao ✓</option>
                                <option value="Cancelled">Cancelled - Hủy đơn</option>
                            </select>
                            <button type="submit" class="btn btn-primary btn-sm"
                                    onclick="return confirmUpdate(this.form.status.value, '${order.paymentMethod}', '${order.paymentStatus}')">
                                <i class="fas fa-save mr-1"></i>Lưu
                            </button>
                        </form>
                        <c:if test="${order.paymentMethod eq 'COD' and order.paymentStatus eq 'UNPAID'}">
                            <small class="text-warning mt-2 d-block">
                                <i class="fas fa-info-circle mr-1"></i>
                                Đơn COD - khi chuyển sang <strong>Completed</strong> sẽ tự động đánh dấu <strong>PAID</strong>
                            </small>
                        </c:if>
                    </div>
                </c:if>
                <c:if test="${order.status eq 'Completed'}">
                    <div class="alert alert-success mt-2 mb-0">
                        <i class="fas fa-check-circle mr-2"></i>
                        Đơn hàng đã giao thành công. Thanh toán: <strong>${order.paymentStatus}</strong>
                    </div>
                </c:if>
            </div>
        </div>

        <!-- BẢNG SẢN PHẨM -->
        <div class="card shadow-sm" style="border-radius:12px; border:none;">
            <div class="card-header bg-white font-weight-bold" style="border-radius:12px 12px 0 0;">
                <i class="fas fa-box mr-2 text-primary"></i>Sản phẩm trong đơn
            </div>
            <div class="table-responsive">
                <table class="table table-hover mb-0">
                    <thead class="thead-light">
                        <tr>
                            <th>Variant ID</th>
                            <th>Thông tin sản phẩm</th>
                            <th class="text-center">Số lượng</th>
                            <th class="text-right">Đơn giá</th>
                            <th class="text-right">Thành tiền</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:set var="grandTotal" value="0"/>
                        <c:forEach var="d" items="${orderDetails}">
                            <tr>
                                <td class="text-muted font-italic">#${d.variantID}</td>
                                <td>
                                    <div class="font-weight-bold">${d.productName}</div>
                                    <div class="small text-secondary mt-1">
                                        <span class="badge badge-info mr-1">Màu: ${d.color}</span>
                                        <span class="badge badge-secondary">Size: ${d.size}</span>
                                    </div>
                                </td>
                                <td class="text-center font-weight-bold">${d.quantity}</td>
                                <td class="text-right"><fmt:formatNumber value="${d.unitPrice}" type="number"/> $</td>
                                <td class="text-right text-danger font-weight-bold">
                                    <fmt:formatNumber value="${d.quantity * d.unitPrice}" type="number"/> $
                                </td>
                            </tr>
                            <c:set var="grandTotal" value="${grandTotal + (d.quantity * d.unitPrice)}"/>
                        </c:forEach>
                        <c:if test="${empty orderDetails}">
                            <tr>
                                <td colspan="5" class="text-center text-muted py-4">
                                    <i class="fas fa-folder-open fa-2x mb-2 d-block"></i>Không có sản phẩm
                                </td>
                            </tr>
                        </c:if>
                    </tbody>
                    <tfoot>
                        <tr class="bg-light">
                            <th colspan="4" class="text-right">Tổng cộng:</th>
                            <th class="text-right text-danger h5">
                                <fmt:formatNumber value="${grandTotal}" type="number"/> $
                            </th>
                        </tr>
                    </tfoot>
                </table>
            </div>
        </div>

    </div>

    <script src="https://cdn.jsdelivr.net/npm/jquery@3.5.1/dist/jquery.slim.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@4.6.2/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        function confirmUpdate(newStatus, paymentMethod, paymentStatus) {
            if (newStatus === 'Completed' && paymentMethod === 'COD' && paymentStatus === 'UNPAID') {
                return confirm('Xác nhận khách đã nhận hàng và thanh toán COD?\nĐơn hàng sẽ chuyển sang COMPLETED và PAID.');
            }
            if (newStatus === 'Cancelled') {
                return confirm('Bạn có chắc muốn HỦY đơn hàng này?');
            }
            return true;
        }
    </script>
</body>
</html>
