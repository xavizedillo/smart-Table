<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<c:set var="contextPath" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Usuarios - Tabla Inteligente</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background-color: #f4f6f9; }
        .card-tabla { border-radius: 12px; box-shadow: 0 2px 10px rgba(0,0,0,.08); }
        #tablaUsuarios tbody tr { transition: background-color .15s ease-in-out; }
        .badge-activo { background-color: #198754; }
        .badge-inactivo { background-color: #6c757d; }
        .spinner-overlay {
            display:none; position:absolute; inset:0; background:rgba(255,255,255,.6);
            align-items:center; justify-content:center;
        }
    </style>
</head>
<body class="p-4">

<div class="container">
    <div class="card card-tabla p-4 position-relative">
        <h3 class="mb-4">Gestión de Usuarios</h3>

        <div class="row mb-3 g-2 align-items-center">
            <div class="col-md-6">
                <input type="text" id="inputBusqueda" class="form-control"
                       placeholder="Buscar por usuario o email...">
            </div>
            <div class="col-md-3 offset-md-3 d-flex align-items-center justify-content-end gap-2">
                <label for="selectLimite" class="form-label mb-0">Registros por página:</label>
                <select id="selectLimite" class="form-select w-auto">
                    <option value="5">5</option>
                    <option value="10" selected>10</option>
                    <option value="25">25</option>
                    <option value="50">50</option>
                </select>
            </div>
        </div>

        <div class="table-responsive position-relative">
            <div id="spinnerOverlay" class="spinner-overlay">
                <div class="spinner-border text-primary" role="status"></div>
            </div>
            <table id="tablaUsuarios" class="table table-hover align-middle">
                <thead class="table-dark">
                <tr>
                    <th>ID</th>
                    <th>Usuario</th>
                    <th>Email</th>
                    <th>Estado</th>
                </tr>
                </thead>
                <tbody id="cuerpoTabla">
                <!-- Filas generadas dinámicamente por AJAX -->
                </tbody>
            </table>
        </div>

        <div class="d-flex justify-content-between align-items-center mt-3">
            <span id="infoRegistros" class="text-muted small"></span>
            <nav>
                <ul id="paginacion" class="pagination mb-0">
                    <!-- Controles generados dinámicamente por AJAX -->
                </ul>
            </nav>
        </div>
    </div>
</div>

<script src="${contextPath}/js/smart-table.js"></script>
</body>
</html>