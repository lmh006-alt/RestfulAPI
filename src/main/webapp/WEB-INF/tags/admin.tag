<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="title" required="true" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${title} | RestfulAPI</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/webjars/bootstrap/5.0.2/css/bootstrap.min.css">
    <script>const contextPath = "${pageContext.request.contextPath}";</script>
    <script src="${pageContext.request.contextPath}/webjars/jquery/3.6.4/jquery.min.js"></script>
</head>
<body class="d-flex flex-column min-vh-100">
<header class="bg-dark">
    <nav class="container d-flex flex-wrap gap-3 py-3 align-items-center" aria-label="Quản lý">
        <a href="${pageContext.request.contextPath}/admin/categories" class="text-white text-decoration-none fw-bold">RestfulAPI</a>
        <a href="${pageContext.request.contextPath}/admin/categories" class="text-white">Category</a>
        <a href="${pageContext.request.contextPath}/admin/products" class="text-white">Product</a>
    </nav>
</header>
<main class="container py-4 flex-grow-1">
    <jsp:doBody/>
</main>
<footer class="bg-light py-3 text-center text-muted">Spring Boot 3 · REST API</footer>
<script src="${pageContext.request.contextPath}/webjars/bootstrap/5.0.2/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/js/admin-crud.js"></script>
</body>
</html>
