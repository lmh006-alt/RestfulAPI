<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="layout" tagdir="/WEB-INF/tags" %>
<layout:admin title="Quản lý Product">
<section id="crud" data-resource="product">
    <div class="d-flex justify-content-between align-items-center gap-2 mb-3">
        <h1 class="h3 mb-0">Quản lý Product</h1>
        <button type="button" id="add-record" class="btn btn-primary">Thêm Product</button>
    </div>
    <div id="page-message" class="alert d-none" role="status"></div>
    <div class="table-responsive">
        <table class="table table-striped table-bordered align-middle">
            <thead class="table-dark">
                <tr>
                    <th scope="col">ID</th>
                    <th scope="col">Ảnh</th>
                    <th scope="col">Tên</th>
                    <th scope="col">Category</th>
                    <th scope="col">Đơn giá</th>
                    <th scope="col">Giảm giá (%)</th>
                    <th scope="col">Số lượng</th>
                    <th scope="col">Trạng thái</th>
                    <th scope="col">Mô tả</th>
                    <th scope="col">Thao tác</th>
                </tr>
            </thead>
            <tbody id="records"></tbody>
        </table>
    </div>
    <div class="modal" id="record-modal" tabindex="-1" aria-labelledby="modal-title" aria-hidden="true">
        <div class="modal-dialog modal-lg">
            <form id="record-form" class="modal-content" enctype="multipart/form-data" method="post">
                <div class="modal-header">
                    <h2 class="modal-title h5" id="modal-title">Thêm Product</h2>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                </div>
                <div class="modal-body">
                    <div id="form-error" class="alert alert-danger d-none" role="alert"></div>
                    <div class="row g-3">
                        <div class="col-12">
                            <label class="form-label" for="productName">Tên sản phẩm</label>
                            <input class="form-control" id="productName" name="productName" maxlength="500" required>
                        </div>
                        <div class="col-sm-6">
                            <label class="form-label" for="categoryId">Category</label>
                            <select class="form-select" id="categoryId" name="categoryId" required></select>
                        </div>
                        <div class="col-sm-6">
                            <label class="form-label" for="quantity">Số lượng</label>
                            <input class="form-control" id="quantity" name="quantity" type="number" min="0" max="2147483647" step="1" required>
                        </div>
                        <div class="col-sm-6">
                            <label class="form-label" for="unitPrice">Đơn giá</label>
                            <input class="form-control" id="unitPrice" name="unitPrice" type="number" min="0" step="any" required>
                        </div>
                        <div class="col-sm-6">
                            <label class="form-label" for="discount">Giảm giá (%)</label>
                            <input class="form-control" id="discount" name="discount" type="number" min="0" max="100" step="any" required>
                        </div>
                        <div class="col-12">
                            <label class="form-label" for="status">Trạng thái</label>
                            <input class="form-control" id="status" name="status" type="number" min="-32768" max="32767" step="1" required>
                        </div>
                        <div class="col-12">
                            <label class="form-label" for="description">Mô tả</label>
                            <textarea class="form-control" id="description" name="description" maxlength="500" rows="2"></textarea>
                        </div>
                        <div class="col-12">
                            <label class="form-label" for="imageInput">Ảnh sản phẩm</label>
                            <input class="form-control" id="imageInput" name="imageFile" type="file" accept="image/jpeg,image/png,image/gif,image/webp">
                        </div>
                    </div>
                    <div id="current-image" class="mt-3"></div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Đóng</button>
                    <button type="submit" class="btn btn-primary">Lưu</button>
                </div>
            </form>
        </div>
    </div>
</section>
</layout:admin>
