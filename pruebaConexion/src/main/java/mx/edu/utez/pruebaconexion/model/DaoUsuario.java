package mx.edu.utez.pruebaconexion.model;

import mx.edu.utez.pruebaconexion.utils.ConexionOracle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DaoUsuario {

    public List<BeanUsuario> getAllUsuarios() throws SQLException {
        String sql = "select id, usuario, email, isEnabled from usuarios";
        List<BeanUsuario> usuarios = new ArrayList<>();

        try (Connection con = ConexionOracle.getInstancia().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                usuarios.add(mapearFila(rs));
            }
        }
        return usuarios;
    }

    public ResultadoPaginado getUsuariosPaginados(String busqueda, int pagina, int limite)
            throws SQLException {

        String filtro = "%" + (busqueda == null ? "" : busqueda.trim()) + "%";
        int offset = (pagina - 1) * limite;

        String sqlConteo =
                "select count(*) as total from usuarios " +
                        "where lower(usuario) like lower(?) or lower(email) like lower(?)";

        String sqlDatos =
                "select id, usuario, email, isEnabled from usuarios " +
                        "where lower(usuario) like lower(?) or lower(email) like lower(?) " +
                        "order by id " +
                        "offset ? rows fetch next ? rows only";

        long total = 0;
        List<BeanUsuario> usuarios = new ArrayList<>();

        try (Connection con = ConexionOracle.getInstancia().getConnection()) {

            try (PreparedStatement psConteo = con.prepareStatement(sqlConteo)) {
                psConteo.setString(1, filtro);
                psConteo.setString(2, filtro);
                try (ResultSet rsConteo = psConteo.executeQuery()) {
                    if (rsConteo.next()) {
                        total = rsConteo.getLong("total");
                    }
                }
            }

            try (PreparedStatement psDatos = con.prepareStatement(sqlDatos)) {
                psDatos.setString(1, filtro);
                psDatos.setString(2, filtro);
                psDatos.setInt(3, offset);
                psDatos.setInt(4, limite);

                try (ResultSet rs = psDatos.executeQuery()) {
                    while (rs.next()) {
                        usuarios.add(mapearFila(rs));
                    }
                }
            }
        }

        int totalPaginas = (int) Math.ceil((double) total / limite);
        if (totalPaginas == 0) totalPaginas = 1;

        return new ResultadoPaginado(usuarios, pagina, totalPaginas, total);
    }

    public boolean saveUser(BeanUsuario usuario) throws SQLException {
        String sql = "insert into USUARIOS (usuario, password, email, isEnabled) values (?, ?, ?, ?)";

        try (Connection conn = ConexionOracle.getInstancia().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usuario.getUsername());
            ps.setString(2, usuario.getPassword());
            ps.setString(3, usuario.getEmail());
            // CORRECCIÓN: Se envía "1" o "0" para coincidir con CHAR(1)
            ps.setString(4, usuario.isEnabled() ? "1" : "0");

            return ps.executeUpdate() > 0;
        }
    }

    // CORRECCIÓN AQUÍ: Lee el CHAR(1) de Oracle como String y evalúa si es "1" o "Y"
    private BeanUsuario mapearFila(ResultSet rs) throws SQLException {
        BeanUsuario usuario = new BeanUsuario();
        usuario.setId(rs.getInt("id"));
        usuario.setUsername(rs.getString("usuario"));
        usuario.setEmail(rs.getString("email"));

        String enabledChar = rs.getString("isEnabled");
        boolean activo = "1".equals(enabledChar) || "Y".equalsIgnoreCase(enabledChar) || "true".equalsIgnoreCase(enabledChar);
        usuario.setEnabled(activo);

        return usuario;
    }
}