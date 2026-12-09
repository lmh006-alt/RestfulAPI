$(function () {
    const isProduct = $('#crud').data('resource') === 'product';
    const resource = isProduct ? 'Product' : 'Category';
    const idField = isProduct ? 'productId' : 'categoryId';
    const imageField = isProduct ? 'images' : 'icon';
    const endpoint = contextPath + (isProduct ? '/api/product' : '/api/category');
    const imageRoot = contextPath + (isProduct ? '/admin/products/images/' : '/admin/categories/images/');
    const fields = isProduct
        ? ['productName', 'categoryId', 'unitPrice', 'discount', 'quantity', 'status', 'description']
        : ['categoryName'];
    const columns = isProduct
        ? ['productName', 'categoryName', 'unitPrice', 'discount', 'quantity', 'status', 'description']
        : ['categoryName'];
    const rows = $('#records');
    const form = $('#record-form');
    const modalElement = document.getElementById('record-modal');
    const modal = new bootstrap.Modal(modalElement);
    const pageMessage = $('#page-message');
    const formError = $('#form-error');
    const saveButton = form.find('[type=submit]');
    let editingId = null;

    function message(xhr) {
        return xhr.responseJSON?.message ||
            (xhr.getResponseHeader('Content-Type')?.startsWith('text/plain') && xhr.responseText) ||
            'Không thể hoàn thành thao tác. Vui lòng thử lại.';
    }

    function showMessage(text, type) {
        pageMessage.removeClass('d-none alert-danger alert-success').addClass('alert-' + type).text(text);
    }

    function image(filename) {
        return $('<img>').attr({src: imageRoot + encodeURIComponent(filename), alt: 'Ảnh ' + resource,
            width: 70, height: 70}).css('object-fit', 'contain');
    }

    function refresh() {
        $.getJSON(endpoint).done(function (response) {
            const records = isProduct ? response.body : response;
            rows.empty();
            for (const record of records) {
                const row = $('<tr>');
                const id = record[idField];
                row.append($('<td>').text(id));
                row.append($('<td>').append(record[imageField] ? image(record[imageField]) : '—'));
                for (const column of columns) {
                    row.append($('<td>').text(record[column] ?? '—'));
                }
                const edit = $('<button type="button" class="btn btn-outline-warning btn-sm me-2">Sửa</button>');
                const remove = $('<button type="button" class="btn btn-outline-danger btn-sm">Xóa</button>');
                edit.on('click', function () { openEditor(id); });
                remove.on('click', function () { deleteRecord(id, remove); });
                rows.append(row.append($('<td class="text-nowrap">').append(edit, remove)));
            }
            if (records.length === 0) {
                rows.append($('<tr>').append($('<td>').attr('colspan', columns.length + 3)
                    .text('Chưa có dữ liệu.')));
            }
        }).fail(function (xhr) { showMessage(message(xhr), 'danger'); });
    }

    function loadCategories() {
        return $.getJSON(contextPath + '/api/category').done(function (categories) {
            const select = $('#categoryId').empty();
            select.append($('<option>').val('').text('Chọn Category'));
            for (const category of categories) {
                select.append($('<option>').val(category.categoryId).text(category.categoryName));
            }
        });
    }

    function openEditor(id) {
        const choices = isProduct ? loadCategories() : $.Deferred().resolve().promise();
        const details = id === null ? $.Deferred().resolve(null).promise()
            : $.post(endpoint + '/get' + resource, {id: id}, null, 'json');

        choices.done(function () {
            details.done(function (response) {
                editingId = id;
                form[0].reset();
                formError.addClass('d-none').empty();
                $('#modal-title').text((id === null ? 'Thêm ' : 'Cập nhật ') + resource);
                const preview = $('#current-image').empty();
                if (response) {
                    const record = response.body;
                    for (const field of fields) {
                        form.find('[name="' + field + '"]').val(record[field] ?? '');
                    }
                    if (record[imageField]) {
                        preview.append(image(record[imageField]));
                    }
                }
                modal.show();
            });
        });
        choices.fail(function (xhr) { showMessage(message(xhr), 'danger'); });
        details.fail(function (xhr) { showMessage(message(xhr), 'danger'); });
    }

    function deleteRecord(id, button) {
        if (!window.confirm('Bạn có chắc muốn xóa bản ghi này?')) {
            return;
        }
        button.prop('disabled', true);
        $.ajax({
            url: endpoint + '/delete' + resource + '?' + idField + '=' + encodeURIComponent(id),
            type: 'DELETE',
            dataType: 'json'
        }).done(function () {
            showMessage('Đã xóa ' + resource + '.', 'success');
            refresh();
        }).fail(function (xhr) {
            showMessage(message(xhr), 'danger');
        }).always(function () { button.prop('disabled', false); });
    }

    $('#add-record').on('click', function () { openEditor(null); });
    form.on('submit', function (event) {
        event.preventDefault();
        formError.addClass('d-none').empty();
        const updating = editingId !== null;
        const data = new FormData(this);
        if (updating) {
            data.set(idField, editingId);
        }
        saveButton.prop('disabled', true);
        $.ajax({
            url: endpoint + (updating ? '/update' : '/add') + resource,
            type: updating ? 'PUT' : 'POST',
            data: data,
            dataType: 'json',
            contentType: false,
            processData: false
        }).done(function () {
            modal.hide();
            showMessage(updating ? 'Đã cập nhật ' + resource + '.' : 'Đã thêm ' + resource + '.', 'success');
            refresh();
        }).fail(function (xhr) {
            formError.removeClass('d-none').text(message(xhr));
        }).always(function () { saveButton.prop('disabled', false); });
    });

    refresh();
});
