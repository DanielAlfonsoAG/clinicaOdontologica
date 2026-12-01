package com.mycompany.clinicaodontologica;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import logica.Controladora;
import logica.Turno;

@WebServlet(name = "svDescarga", urlPatterns = {"/svDescarga"})
public class svDescarga extends HttpServlet {

    private final Controladora control = new Controladora();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int id;
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID inválido");
            return;
        }

        Turno turno = control.traerTurno(id);
        if (turno == null || turno.getArchivo() == null
                || turno.getArchivo().trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Archivo no encontrado");
            return;
        }

        // En Railway esta variable apunta al volumen, por ejemplo: /data.
        String root = System.getenv("RAILWAY_VOLUME_MOUNT_PATH");

        // Permite probar localmente en un Tomcat desplegado desde el IDE.
        if (root == null || root.trim().isEmpty()) {
            root = getServletContext().getRealPath("/");
        }

        if (root == null || root.trim().isEmpty()) {
            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "No se encontró la ruta de almacenamiento"
            );
            return;
        }

        Path base = Paths.get(root).toAbsolutePath().normalize();

        // La base de datos debería guardar algo como "archivos/Reporte.pdf".
        String rutaRelativa = turno.getArchivo().replace('\\', '/');
        Path archivo = base.resolve(rutaRelativa).normalize();

        // Evita que una ruta manipulada permita acceder a archivos fuera del volumen.
        if (!archivo.startsWith(base) || !Files.isRegularFile(archivo)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Archivo no encontrado");
            return;
        }

        String tipo = getServletContext().getMimeType(archivo.getFileName().toString());
        response.setContentType(
                tipo != null ? tipo : "application/octet-stream"
        );
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=\"" + archivo.getFileName().toString() + "\""
        );

        try (InputStream entrada = Files.newInputStream(archivo);
             OutputStream salida = response.getOutputStream()) {

            byte[] buffer = new byte[4096];
            int bytesLeidos;

            while ((bytesLeidos = entrada.read(buffer)) != -1) {
                salida.write(buffer, 0, bytesLeidos);
            }
        }
    }
}