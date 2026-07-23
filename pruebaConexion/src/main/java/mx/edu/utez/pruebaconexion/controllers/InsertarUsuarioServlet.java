package mx.edu.utez.pruebaconexion.controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.pruebaconexion.model.BeanUsuario;
import mx.edu.utez.pruebaconexion.model.DaoUsuario;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(value = "/insertar-usuario")
public class InsertarUsuarioServlet extends HttpServlet {

    private static final Logger LOGGER =
            Logger.getLogger(InsertarUsuarioServlet.class.getName());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String email    = request.getParameter("email");

        // Validación básica de campos obligatorios antes de tocar la base de datos
        if (esNuloOVacio(username) || esNuloOVacio(password) || esNuloOVacio(email)) {
            request.setAttribute("error", "Todos los campos son obligatorios");
            request.getRequestDispatcher("/WEB-INF/Usuarios.jsp").forward(request, response);
            return;
        }

        BeanUsuario beanUsuario = new BeanUsuario();
        beanUsuario.setUsername(username);
        beanUsuario.setPassword(password);
        beanUsuario.setEmail(email);
        beanUsuario.setEnabled(true);

        DaoUsuario daoUsuario = new DaoUsuario();

        try {
            boolean registrado = daoUsuario.saveUser(beanUsuario);

            if (registrado) {
                response.sendRedirect(request.getContextPath() + "/usuarios");
            } else {
                request.setAttribute("error", "No se pudo registrar el usuario");
                request.getRequestDispatcher("/WEB-INF/Usuarios.jsp").forward(request, response);
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al insertar usuario", e);
            request.setAttribute("error", "Ocurrió un error al registrar el usuario");
            request.getRequestDispatcher("/WEB-INF/Usuarios.jsp").forward(request, response);
        }
    }

    private boolean esNuloOVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}