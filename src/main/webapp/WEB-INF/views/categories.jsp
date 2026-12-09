<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="layout" tagdir="/WEB-INF/tags" %>
<layout:admin title="Quản lý Category">
<section id="crud" data-resource="category">
    <div class="d-flex justify-content-between align-items-center gap-2 mb-3">
        <h1 class="h3 mb-0">Quản lý Category</h1>
        <button type="button" id="add-record" class="btn btn-primary">Thêm Category</button>
    </div>
    <div id="page-message" class="alert d-none" role="status"></div>
    <div class="table-responsive">
        <table class="table table-striped table-bordered align-middle">
            <thead class="table-dark">
                <tr>
                    <th scope="col">ID</th>
                    <th scope="col">Icon</th>
                    <th scope="col">Tên</th>
                    <th scope="col">Thao tác</th>
                </tr>
            </thead>
            <tbody id="records"></tbody>
        </table>
    </div>
    <div class="modal" id="record-modal" tabindex="-1" aria-labelledby="modal-title" aria-hidden="true">
        <div class="modal-dialog">
            <form id="record-form" class="modal-content" enctype="multipart/form-data" method="post">
                <div class="modal-header">
                    <h2 class="modal-title h5" id="modal-title">Thêm Category</h2>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                </div>
                <div class="modal-body">
                    <div id="form-error" class="alert alert-danger d-none" role="alert"></div>
                    <label class="form-label" for="categoryName">Tên Category</label>
                    <input class="form-control mb-3" id="categoryName" name="categoryName" maxlength="255" required>
                    <label class="form-label" for="imageInput">Icon</label>
                    <input class="form-control" id="imageInput" name="icon" type="file" accept="image/jpeg,image/png,image/gif,image/webp">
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
