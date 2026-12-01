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
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;
import logica.Usuario;
import logica.Controladora;
import logica.Datos;

/**
 *
 * @author agude
 */
@WebServlet(name = "svUsuario", urlPatterns = {"/svUsuario"})
@MultipartConfig
public class svUsuario extends HttpServlet {
    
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
        List<Usuario>listaUsuarios = new ArrayList<Usuario>();
        listaUsuarios= control.getUsuario();
        HttpSession misession = request.getSession();
        misession.setAttribute("listaUsuarios", listaUsuarios);
        response.sendRedirect("verUsuarios.jsp");
    }


    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String nombreusuario = request.getParameter("nombreusuario");
        String contrasenia = request.getParameter("contrasenia");
        String rol = request.getParameter("rol");
        String image = request.getParameter("image");
        Part part = request.getPart("image");
        
        if (part == null) {
                System.out.println("No ha seleccionado un archivo");
                return;
            }
            
            if (isExtension(part.getSubmittedFileName(), extens)) {
                Datos datos = new Datos();
                datos= control.traerDatos(1);
                String pathFiles= datos.getRuta();
                File uploads = new File(pathFiles);
                Files.createDirectories(uploads.toPath());
                String archivo = saveFile(part, uploads);
            }

        control.crearUsuario(nombreusuario, contrasenia, rol, part);
        response.sendRedirect("svUsuario");
        
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }

}
