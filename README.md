# RestfulAPI

Bài tập Lập trình Web, mục 4. Quản lý Category và Product trên JSP bằng jQuery AJAX, Bootstrap Modal và REST API. Dự án dùng Spring Boot 3.1.5, Java 17, Maven, MySQL và giữ Swagger 3 từ mục 3.

## Chạy dự án

Dùng database MySQL `restful_api` đã có và hai bảng `Categories`, `Products` từ mục 2. Hibernate giữ `spring.jpa.hibernate.ddl-auto=none`. Mặc định ứng dụng dùng MySQL tại `localhost:3306` với tài khoản `root` và mật khẩu rỗng. Có thể đặt các biến môi trường `DB_URL`, `DB_USERNAME` và `DB_PASSWORD` nếu cần.

```powershell
mvn clean test
mvn spring-boot:run
```

| Trang | URL |
| --- | --- |
| Quản lý Category | [http://localhost:8093/admin/categories](http://localhost:8093/admin/categories) |
| Quản lý Product | [http://localhost:8093/admin/products](http://localhost:8093/admin/products) |
| Swagger UI | [http://localhost:8093/swagger-ui/index.html](http://localhost:8093/swagger-ui/index.html) |

Có thể đóng gói bằng `mvn package` và chạy bằng `java -jar target/RestfulAPI-0.0.1-SNAPSHOT.war`. Ảnh được lưu dưới `uploads/` theo thư mục làm việc, có thể đổi bằng `STORAGE_LOCATION`. Khi sửa, bỏ trống file để giữ ảnh hiện tại. Hãy tạo Category trước khi thêm Product. Nếu Category đang được Product tham chiếu, API trả HTTP 409 khi xóa.

## REST API

| Thao tác | Category | Product |
| --- | --- | --- |
| Danh sách | `GET /api/category` | `GET /api/product` |
| Chi tiết theo `id` | `POST /api/category/getCategory` | `POST /api/product/getProduct` |
| Thêm | `POST /api/category/addCategory` | `POST /api/product/addProduct` |
| Sửa | `PUT /api/category/updateCategory` | `PUT /api/product/updateProduct` |
| Xóa | `DELETE /api/category/deleteCategory?categoryId=…` | `DELETE /api/product/deleteProduct?productId=…` |

Thêm và sửa dùng `multipart/form-data`. Category nhận `categoryName`, `icon` (tùy chọn) và `categoryId` khi sửa. Product nhận `productName`, `imageFile` (tùy chọn), `unitPrice`, `discount`, `description`, `categoryId`, `quantity`, `status` và `productId` khi sửa.

Theo PDF, danh sách Category là mảng JSON, xóa Category thành công trả trực tiếp Entity và thêm trùng tên trả HTTP 400 với nội dung văn bản. Chi tiết, thêm và sửa Category thành công, cùng các API Product, dùng cấu trúc `{status, message, body}`. Product trả thêm ID và tên Category để điền form sửa và hiển thị danh sách.

## Điều chỉnh so với mã mẫu

- Layout JSP dùng JSP tag và `contextPath` để chia sẻ phần đầu trang, điều hướng và chân trang. Jasper chạy với Tomcat nhúng và dự án đóng gói WAR để mang theo JSP. jQuery 3.6.4 và Bootstrap 5.0.2 được tải cục bộ qua WebJars.
- Modal dùng `bootstrap.Modal` và `data-bs-dismiss`. Sau mỗi thao tác, bảng nạp lại bằng `$.getJSON`; form thêm và sửa gửi `FormData` bằng AJAX. Dữ liệu API được đưa vào ô bảng dưới dạng văn bản.
- Product bind đầy đủ request vào `ProductModel`, tìm Category có thật và dùng đối tượng trả về từ `save`. `createDate` được gán lúc tạo và giữ khi sửa.
- Ảnh được phục vụ qua hai đường dẫn ảnh của trang quản lý và dùng lại Storage của mục 2. Tên ảnh lưu theo UUID. File mới được dọn nếu giao dịch rollback, còn ảnh bị thay hoặc xóa được dọn sau commit. Lỗi dọn file được ghi log.
