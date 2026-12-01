/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.mycompany.clinicaodontologica;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;
import logica.Controladora;
import logica.Datos;
import logica.Usuario;
import java.util.UUID;
/**
 *
 * @author agude
 */
@WebServlet(name = "svEditusu", urlPatterns = {"/svEditusu"})
@MultipartConfig
public class svEditusu extends HttpServlet {
    
    private String[] extens = {".jpg",".png"};
    Controladora control = new Controladora();
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
    }
    
    private String saveFile(Part part, File pathUploads){
    String pathAbsolute="";
        try {
            Path path = Paths.get(part.getSubmittedFileName());
            String filename = path.getFileName().toString();
            InputStream input = part.getInputStream();
            if (input != null) {
                File file = new File(pathUploads,filename);
                pathAbsolute = file.getPath();
                
                Files.copy(input, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return pathAbsolute;
    }
    private boolean isExtension(String fileName, String[] extensions){
        for (String et: extensions) {
            if (fileName.toLowerCase().endsWith(et)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
    int id = Integer.parseInt(request.getParameter("id"));
        Usuario usu = control.traerUsuario(id);
        HttpSession misession = request.getSession();
        misession.setAttribute("usuEditar", usu);
    response.sendRedirect("editarUsuario.jsp");
    }


    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario usu = (Usuario) request.getSession().getAttribute("usuEditar");
        if (usu == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Usuario no encontrado");
            return;
        }

        usu.setNombreusuario(request.getParameter("nombreusuario"));
        usu.setContrasenia(request.getParameter("contrasenia"));
        usu.setRol(request.getParameter("rol"));

        Part part = request.getPart("image");

        // Si no eligió una imagen nueva, se conserva la ruta actual.
        if (part != null && part.getSize() > 0) {
            Datos datos = control.traerDatos(1);
            if (datos == null || datos.getRuta() == null) {
                throw new ServletException("No está configurada la ruta de imágenes en datos (ID 1)");
            }

            String nombreOriginal = part.getSubmittedFileName();
            if (nombreOriginal == null || nombreOriginal.trim().isEmpty()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Archivo inválido");
                return;
            }

            nombreOriginal = nombreOriginal.replace('\\', '/');
            String extension = nombreOriginal.substring(nombreOriginal.lastIndexOf('.') + 1)
                    .toLowerCase(java.util.Locale.ROOT);

            if (!extension.equals("jpg") && !extension.equals("jpeg") && !extension.equals("png")) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Solo se permiten imágenes JPG o PNG");
                return;
            }

            String nombreArchivo = UUID.randomUUID().toString() + "." + extension;
            File carpeta = new File(datos.getRuta());
            Files.createDirectories(carpeta.toPath());

            Path destino = carpeta.toPath().resolve(nombreArchivo);
            try (InputStream entrada = part.getInputStream()) {
                Files.copy(entrada, destino);
            }

            // Ruta relativa que svImagen usa para encontrar el archivo bajo /data.
            usu.setImage("img/" + nombreArchivo);
        }

        control.editarUsuario(usu);
        response.sendRedirect("svUsuario");
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
