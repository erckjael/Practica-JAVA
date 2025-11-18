package controladores;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import util.ConexionDB;

public class RecibeDatos extends HttpServlet {
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        
        // Recibir los datos del formulario (AHORA CON ROL_ID)
        String nombres = request.getParameter("nombres");
        String apellidos = request.getParameter("apellidos");
        String correo = request.getParameter("correo");
        String contrasena = request.getParameter("contrasena");
        String rolIdStr = request.getParameter("rol_id");
        
        System.out.println("=== DATOS RECIBIDOS ===");
        System.out.println("Nombres: " + nombres);
        System.out.println("Apellidos: " + apellidos);
        System.out.println("Correo: " + correo);
        System.out.println("Rol ID: " + rolIdStr);
        System.out.println("=======================");
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Resultado del Registro</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; max-width: 600px; margin: 50px auto; padding: 20px; }");
            out.println(".success { background: #d4edda; color: #155724; padding: 20px; border-radius: 5px; border: 1px solid #c3e6cb; }");
            out.println(".error { background: #f8d7da; color: #721c24; padding: 20px; border-radius: 5px; border: 1px solid #f5c6cb; }");
            out.println("a { display: inline-block; margin-top: 20px; color: #007bff; text-decoration: none; }");
            out.println("a:hover { text-decoration: underline; }");
            out.println("</style>");
            out.println("</head>");
            out.println("<body>");
            
            // Validar que no estén vacíos (INCLUYENDO ROL_ID)
            if(nombres == null || nombres.trim().isEmpty() || 
               apellidos == null || apellidos.trim().isEmpty() ||
               correo == null || correo.trim().isEmpty() ||
               contrasena == null || contrasena.trim().isEmpty() ||
               rolIdStr == null || rolIdStr.trim().isEmpty()) {
                
                out.println("<div class='error'>");
                out.println("<h2>✗ Error de Validación</h2>");
                out.println("<p>Todos los campos son obligatorios</p>");
                out.println("<a href='index.jsp'>← Volver al formulario</a>");
                out.println("</div>");
                out.println("</body></html>");
                return;
            }
            
            // Convertir rol_id a entero
            int rolId = 0;
            try {
                rolId = Integer.parseInt(rolIdStr);
            } catch(NumberFormatException e) {
                out.println("<div class='error'>");
                out.println("<h2>✗ Error</h2>");
                out.println("<p>Rol inválido</p>");
                out.println("<a href='index.jsp'>← Volver</a>");
                out.println("</div>");
                out.println("</body></html>");
                return;
            }
            
            try {
                conn = ConexionDB.getConexion();
                
                if(conn != null) {
                    // SQL CON ROL_ID
                    String sql = "INSERT INTO usuarios (nombres, apellidos, correo_electronico, contrasena, rol_id) VALUES (?, ?, ?, ?, ?)";
                    pstmt = conn.prepareStatement(sql);
                    pstmt.setString(1, nombres);
                    pstmt.setString(2, apellidos);
                    pstmt.setString(3, correo);
                    pstmt.setString(4, contrasena);
                    pstmt.setInt(5, rolId);
                    
                    int filasAfectadas = pstmt.executeUpdate();
                    
                    if(filasAfectadas > 0) {
                        System.out.println("Usuario registrado exitosamente: " + nombres + " " + apellidos);
                        
                        // Obtener el nombre del rol para mostrarlo
                        String nombreRol = "";
                        PreparedStatement pstmtRol = conn.prepareStatement("SELECT nombre_rol FROM roles WHERE id = ?");
                        pstmtRol.setInt(1, rolId);
                        ResultSet rsRol = pstmtRol.executeQuery();
                        if(rsRol.next()) {
                            nombreRol = rsRol.getString("nombre_rol");
                        }
                        rsRol.close();
                        pstmtRol.close();
                        
                        out.println("<div class='success'>");
                        out.println("<h2>✓ Registro Exitoso</h2>");
                        out.println("<p><strong>Nombres:</strong> " + nombres + "</p>");
                        out.println("<p><strong>Apellidos:</strong> " + apellidos + "</p>");
                        out.println("<p><strong>Correo:</strong> " + correo + "</p>");
                        out.println("<p><strong>Rol:</strong> " + nombreRol + "</p>");
                        out.println("<a href='index.jsp'>← Registrar otro usuario</a>");
                        out.println("</div>");
                    } else {
                        out.println("<div class='error'>");
                        out.println("<h2>✗ Error al Registrar</h2>");
                        out.println("<p>No se pudo completar el registro</p>");
                        out.println("<a href='index.jsp'>← Volver</a>");
                        out.println("</div>");
                    }
                } else {
                    out.println("<div class='error'>");
                    out.println("<h2>✗ Error de Conexión</h2>");
                    out.println("<p>No se pudo conectar a la base de datos</p>");
                    out.println("<a href='index.jsp'>← Volver</a>");
                    out.println("</div>");
                }
                
            } catch(SQLException e) {
                System.out.println("Error SQL: " + e.getMessage());
                e.printStackTrace();
                
                out.println("<div class='error'>");
                out.println("<h2>✗ Error SQL</h2>");
                
                if(e.getMessage().contains("Duplicate entry")) {
                    out.println("<p>El correo electrónico ya está registrado</p>");
                } else {
                    out.println("<p>" + e.getMessage() + "</p>");
                }
                
                out.println("<a href='index.jsp'>← Volver</a>");
                out.println("</div>");
            } finally {
                try {
                    if(pstmt != null) pstmt.close();
                    if(conn != null) conn.close();
                } catch(SQLException e) {
                    e.printStackTrace();
                }
            }
            
            out.println("</body>");
            out.println("</html>");
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
    
    @Override
    public String getServletInfo() {
        return "Servlet para registro de usuarios InvenSys";
    }
}