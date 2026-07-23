package mx.edu.utez.pruebaconexion.controllers;

import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.pruebaconexion.model.DaoUsuario;
import mx.edu.utez.pruebaconexion.model.ResultadoPaginado;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(value = "/usuarios-json")
public class ConsultarUsuariosJsonServlet extends HttpServlet {

    private static final Logger LOGGER =
            Logger.getLogger(ConsultarUsuariosJsonServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");

        String busqueda = request.getParameter("busqueda");
        int pagina = parsearEnteroSeguro(request.getParameter("pagina"), 1);
        int limite = parsearEnteroSeguro(request.getParameter("limite"), 10);

        if (busqueda == null) busqueda = "";
        if (pagina < 1) pagina = 1;
        if (limite < 1) limite = 10;

        DaoUsuario dao = new DaoUsuario();
        Gson gson = new Gson();

        try {
            ResultadoPaginado resultado = dao.getUsuariosPaginados(busqueda, pagina, limite);

            try (PrintWriter out = response.getWriter()) {
                out.print(gson.toJson(resultado));
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error consultando usuarios paginados", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            try (PrintWriter out = response.getWriter()) {
                out.print("{\"error\":\"Ocurrió un error al consultar los usuarios\"}");
            }
        }
    }

    private int parsearEnteroSeguro(String valor, int porDefecto) {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException | NullPointerException e) {
            return porDefecto;
        }
    }
} 