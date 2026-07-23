package mx.edu.utez.pruebaconexion.model;

import java.util.List;

public class ResultadoPaginado {
    private List<BeanUsuario> usuarios;
    private int paginaActual;
    private int totalPaginas;
    private long totalRegistros;

    public ResultadoPaginado(List<BeanUsuario> usuarios, int paginaActual,
                             int totalPaginas, long totalRegistros) {
        this.usuarios = usuarios;
        this.paginaActual = paginaActual;
        this.totalPaginas = totalPaginas;
        this.totalRegistros = totalRegistros;
    }

    // Getters (requeridos por Gson para la serialización)
    public List<BeanUsuario> getUsuarios() { return usuarios; }
    public int getPaginaActual() { return paginaActual; }
    public int getTotalPaginas() { return totalPaginas; }
    public long getTotalRegistros() { return totalRegistros; }
}