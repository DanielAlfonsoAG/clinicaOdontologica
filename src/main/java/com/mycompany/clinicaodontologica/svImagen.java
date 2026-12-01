package com.mycompany.clinicaodontologica;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/svImagen")
public class svImagen extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String ruta = request.getParameter("path");
        String root = System.getenv("RAILWAY_VOLUME_MOUNT_PATH");

        if (ruta == null || root == null || root.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Path base = Paths.get(root).toAbsolutePath().normalize();
        Path relativa = Paths.get(ruta.replace('\\', '/')).normalize();

        if (relativa.isAbsolute() || relativa.startsWith("..")
                || !relativa.toString().replace('\\', '/').startsWith("img/")) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        Path imagen = base.resolve(relativa).normalize();

        if (!imagen.startsWith(base) || !Files.isRegularFile(imagen)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String tipo = getServletContext().getMimeType(imagen.getFileName().toString());
        response.setContentType(tipo != null ? tipo : "application/octet-stream");
        Files.copy(imagen, response.getOutputStream());
    }
}