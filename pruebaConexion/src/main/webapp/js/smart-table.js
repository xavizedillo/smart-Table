document.addEventListener("DOMContentLoaded", () => {

    const inputBusqueda   = document.getElementById("inputBusqueda");
    const selectLimite    = document.getElementById("selectLimite");
    const cuerpoTabla     = document.getElementById("cuerpoTabla");
    const paginacion      = document.getElementById("paginacion");
    const infoRegistros   = document.getElementById("infoRegistros");
    const spinnerOverlay  = document.getElementById("spinnerOverlay");

    const URL_ENDPOINT = "usuarios-json"; // mapeo del nuevo Servlet AJAX

    let estado = {
        busqueda: "",
        pagina: 1,
        limite: parseInt(selectLimite.value, 10)
    };

    let timeoutBusqueda = null;

    function cargarDatos() {
        spinnerOverlay.style.display = "flex";

        const params = new URLSearchParams({
            busqueda: estado.busqueda,
            pagina:   estado.pagina,
            limite:   estado.limite
        });

        fetch(`${URL_ENDPOINT}?${params.toString()}`)
            .then(resp => {
                if (!resp.ok) throw new Error("Error HTTP " + resp.status);
                return resp.json();
            })
            .then(data => {
                renderizarFilas(data.usuarios);
                renderizarPaginacion(data.paginaActual, data.totalPaginas);
                renderizarInfo(data);
            })
            .catch(err => {
                cuerpoTabla.innerHTML =
                    `<tr><td colspan="4" class="text-danger text-center">
                        Error al cargar los datos: ${err.message}
                     </td></tr>`;
            })
            .finally(() => {
                spinnerOverlay.style.display = "none";
            });
    }

    function renderizarFilas(usuarios) {
        cuerpoTabla.innerHTML = "";

        if (!usuarios || usuarios.length === 0) {
            cuerpoTabla.innerHTML =
                `<tr><td colspan="4" class="text-center text-muted">
                    No se encontraron registros
                 </td></tr>`;
            return;
        }

        usuarios.forEach(u => {
            const badge = u.enabled
                ? `<span class="badge badge-activo">Activo</span>`
                : `<span class="badge badge-inactivo">Inactivo</span>`;

            const fila = document.createElement("tr");
            fila.innerHTML = `
                <td>${u.id}</td>
                <td>${escaparHtml(u.username)}</td>
                <td>${escaparHtml(u.email)}</td>
                <td>${badge}</td>
            `;
            cuerpoTabla.appendChild(fila);
        });
    }

    function renderizarPaginacion(paginaActual, totalPaginas) {
        paginacion.innerHTML = "";

        if (totalPaginas <= 1) return;

        const crearItem = (etiqueta, pagina, deshabilitado, activo = false) => {
            const li = document.createElement("li");
            li.className = `page-item ${deshabilitado ? "disabled" : ""} ${activo ? "active" : ""}`;
            const a = document.createElement("a");
            a.className = "page-link";
            a.href = "#";
            a.textContent = etiqueta;
            if (!deshabilitado) {
                a.addEventListener("click", (e) => {
                    e.preventDefault();
                    estado.pagina = pagina;
                    cargarDatos();
                });
            }
            li.appendChild(a);
            return li;
        };

        paginacion.appendChild(crearItem("«", paginaActual - 1, paginaActual === 1));

        for (let i = 1; i <= totalPaginas; i++) {
            paginacion.appendChild(crearItem(i, i, false, i === paginaActual));
        }

        paginacion.appendChild(crearItem("»", paginaActual + 1, paginaActual === totalPaginas));
    }

    function renderizarInfo(data) {
        infoRegistros.textContent =
            `Mostrando página ${data.paginaActual} de ${data.totalPaginas} ` +
            `(${data.totalRegistros} registros en total)`;
    }

    function escaparHtml(texto) {
        const div = document.createElement("div");
        div.textContent = texto ?? "";
        return div.innerHTML;
    }

    // --- Eventos ---
    inputBusqueda.addEventListener("input", () => {
        clearTimeout(timeoutBusqueda);
        timeoutBusqueda = setTimeout(() => {
            estado.busqueda = inputBusqueda.value.trim();
            estado.pagina = 1; // toda nueva búsqueda regresa a la página 1
            cargarDatos();
        }, 400); // debounce de 400ms
    });

    selectLimite.addEventListener("change", () => {
        estado.limite = parseInt(selectLimite.value, 10);
        estado.pagina = 1;
        cargarDatos();
    });

    // Carga inicial
    cargarDatos();
});