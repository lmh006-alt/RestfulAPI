# RestfulAPI

Spring Boot 3.1.5 / Java 17 category REST API, using MySQL database `restful_api` on port `8093`.

## Database

Create the dedicated database and tables in MySQL:

```sql
CREATE DATABASE restful_api CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE restful_api;

CREATE TABLE Categories (
    category_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(255),
    icon VARCHAR(255)
);

CREATE TABLE Products (
    product_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(500) NOT NULL,
    quantity INT NOT NULL,
    unit_price DOUBLE NOT NULL,
    images VARCHAR(200),
    description VARCHAR(500) NOT NULL,
    discount DOUBLE NOT NULL,
    create_date TIMESTAMP NULL,
    status SMALLINT NOT NULL,
    category_id BIGINT,
    CONSTRAINT fk_products_category
        FOREIGN KEY (category_id) REFERENCES Categories(category_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
);
```

These are MySQL-compatible mappings for the Category and Product entities in the Spring Boot 3.1.5 section of the instructor guide. The foreign key prevents deleting a Category referenced by a Product. Hibernate schema changes are disabled.

Set `DB_USERNAME` and `DB_PASSWORD` for a MySQL account with access to `restful_api`, then run:

```powershell
mvn clean test
mvn spring-boot:run
```

Uploads are stored under `uploads/` using names in the instructor format (`p` + UUID + original image extension). The upload implementation restricts file paths and accepts JPEG, PNG, GIF, and WEBP image signatures.

## Postman

Base URL: `http://localhost:8093`. For add/update, use **Body → form-data**.

1. **GET** `/api/category` — get all categories.
2. **POST** `/api/category/getCategory` — form-data `id=1`.
3. **POST** `/api/category/addCategory` — form-data `categoryName=Đồ uống`; optionally attach image field `icon`.
4. **PUT** `/api/category/updateCategory` — form-data `categoryId=1`, `categoryName=Đồ uống mới`; optionally attach `icon`. Omitting the new file keeps the current icon.
5. **DELETE** `/api/category/deleteCategory?categoryId=1` — delete a category not referenced by products.

Responses use `{"status":true,"message":"Thành công","body":...}`; missing IDs and duplicate category names return failure responses with the HTTP statuses documented by the controller.
