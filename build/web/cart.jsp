<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html>
    <head>
        <title>Giỏ hàng của bạn</title>
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@4.6.2/dist/css/bootstrap.min.css">
        <link href="https://maxcdn.bootstrapcdn.com/font-awesome/4.7.0/css/font-awesome.min.css" rel="stylesheet">
    </head>
    <body>

        <jsp:include page="common/menu.jsp"></jsp:include>

        <div class="container mt-5">
            <h2 class="mb-4"><i class="fa fa-shopping-cart"></i> Giỏ hàng của bạn</h2>

            <!-- Thông báo lỗi -->
            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>

            <c:choose>
                <c:when test="${not empty cartItems}">
                    <form action="${pageContext.request.contextPath}/checkout" method="POST" id="checkoutForm">
                        <table class="table table-hover table-bordered">
                            <thead class="thead-dark text-center">
                                <tr>
                                    <th><input type="checkbox" id="selectAll" title="Chọn tất cả"></th>
                                    <th>Sản phẩm</th>
                                    <th>Biến thể (Size/Màu)</th>
                                    <th>Hình ảnh</th>
                                    <th>Số lượng</th>
                                    <th>Thành tiền</th>
                                    <th>Hành động</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach items="${cartItems}" var="item">
                                    <tr class="text-center cart-row">
                                        <td>
                                            <input type="checkbox" name="selectedVariants"
                                                   value="${item.variant.variantID}"
                                                   class="item-checkbox"
                                                   data-price="${item.price * item.quantity}">
                                        </td>
                                        <td class="text-left font-weight-bold">${item.product.productName}</td>
                                        <td>
                                            <span class="badge badge-info">
                                                Size: ${item.variant.size} - Màu: ${item.variant.color}
                                            </span>
                                        </td>
                                        <td>
                                            <img src="${item.product.image}" width="60" class="img-thumbnail">
                                        </td>
                                        <td>
                                            <a href="cart?action=minus&pid=${item.variant.variantID}"
                                               class="btn btn-sm btn-outline-secondary">-</a>
                                            <span class="mx-2 font-weight-bold">${item.quantity}</span>
                                            <c:choose>
                                                <c:when test="${item.quantity >= item.variant.stock}">
                                                    <button class="btn btn-sm btn-outline-secondary" disabled>+</button>
                                                    <div><small class="text-danger">Đã đạt tối đa</small></div>
                                                </c:when>
                                                <c:otherwise>
                                                    <a href="cart?action=add&pid=${item.variant.variantID}"
                                                       class="btn btn-sm btn-outline-secondary">+</a>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="text-danger item-total">
                                            ${item.price * item.quantity} $
                                        </td>
                                        <td>
                                            <a href="cart?action=remove&pid=${item.variant.variantID}"
                                               class="btn btn-danger btn-sm"
                                               onclick="return confirm('Xóa sản phẩm này?')">
                                                <i class="fa fa-trash"></i> Xóa
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>

                        <div class="text-right mt-3">
                            <h4>
                                Tổng cộng:
                                <span class="text-danger" id="selectedTotal">0 $</span>
                            </h4>
                            <small class="text-muted d-block mb-3">* Chỉ tính các sản phẩm được chọn</small>
                            <a href="home" class="btn btn-secondary">Tiếp tục mua hàng</a>
                            <button type="submit" class="btn btn-success" id="checkoutBtn" disabled
                                    onclick="return validateCheckout()">
                                <i class="fa fa-credit-card"></i> Thanh toán ngay
                            </button>
                        </div>
                    </form>
                </c:when>
                <c:otherwise>
                    <div class="alert alert-warning text-center">
                        Giỏ hàng đang trống! <a href="home">Mua ngay</a>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>

        <jsp:include page="common/footer.jsp"></jsp:include>

        <script>
            const checkboxes = document.querySelectorAll('.item-checkbox');
            const selectAll  = document.getElementById('selectAll');
            const checkoutBtn = document.getElementById('checkoutBtn');
            const selectedTotal = document.getElementById('selectedTotal');

            function updateTotal() {
                let total = 0;
                let anyChecked = false;
                checkboxes.forEach(cb => {
                    if (cb.checked) {
                        total += parseFloat(cb.dataset.price);
                        anyChecked = true;
                    }
                });
                selectedTotal.textContent = total.toFixed(2) + ' $';
                checkoutBtn.disabled = !anyChecked;
            }

            checkboxes.forEach(cb => cb.addEventListener('change', function () {
                updateTotal();
                selectAll.checked = [...checkboxes].every(c => c.checked);
            }));

            selectAll.addEventListener('change', function () {
                checkboxes.forEach(cb => cb.checked = this.checked);
                updateTotal();
            });

            function validateCheckout() {
                const checked = [...checkboxes].filter(cb => cb.checked);
                if (checked.length === 0) {
                    alert('Vui lòng chọn ít nhất một sản phẩm để thanh toán!');
                    return false;
                }
                return true;
            }
        </script>
    </body>
</html>
