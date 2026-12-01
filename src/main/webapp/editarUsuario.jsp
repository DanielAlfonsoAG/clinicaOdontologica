
<%@page import="java.util.List"%>
<%@page import="logica.Usuario"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
    <jsp:include page="layout/header.jsp"/>
    <body class="sb-nav-fixed">

        <%@include file="layout/validarSesion.jsp"%>
        <jsp:include page="layout/NavegacionHorizontal.jsp"/>   
        <div id="layoutSidenav">
            <div id="layoutSidenav_nav">
                <jsp:include page="layout/NavegacionVertical.jsp"/>  
            </div>
            <div id="layoutSidenav_content">
                <main>
                    <div class="container-fluid px-4">
                        <h1 class="mt-4">Odontologia Saenz</h1>
                        <div class="card mb-4">
                            <div class="card-header">
                                Dientes cuidados vida arreglada
                            </div>
                            <div class="card-body">
                                <p>
                                    Seccion para modificar los datos de un usuario en el sistema
                                </p>
                                <% Usuario usu = (Usuario) request.getSession().getAttribute("usuEditar");
                                %>
                                <%
                                    String rutaImagen = usu.getImage();

                                    boolean sinImagen = rutaImagen == null
                                            || rutaImagen.trim().isEmpty()
                                            || "img/".equals(rutaImagen);

                                    String srcImagen;
                                    if (sinImagen) {
                                        srcImagen = request.getContextPath() + "/img/perfil.png";
                                    } else {
                                        srcImagen = request.getContextPath()
                                                + "/svImagen?path="
                                                + java.net.URLEncoder.encode(rutaImagen, "UTF-8");
                                    }
                                %>

                                <center>
                                    <div class="profile-container">
                                        <img src="<%= srcImagen %>"
                                             width="30%"
                                             height="30%"
                                             alt="Imagen de <%= usu.getNombreusuario() %>">
                                    </div>
                                    <br>
                                    <%= usu.getNombreusuario() %>
                                    <br>
                                </center>
                                <form action="svEditusu" method="POST" enctype="multipart/form-data">
                                    <div class="row mb-3">
                                        <center>
                                            <div class="col-md-3">
                                                <div class="form-floating">
                                                    <input class="form-control" name = "image" id="image" type="file" placeholder="Ingrese la imagen" required/>
                                                    <label for="inputUser">Imagen de perfil</label>
                                                </div>
                                            </div>
                                        </center>
                                    </div>
                                    <br>
                                    <div class="row mb-3">
                                        <div class="col-md-6">
                                            <div class="form-floating mb-3 mb-md-0">
                                                <input class="form-control" name = "nombreusuario" id="nombreusuario" type="text" placeholder="Ingrese el nombre del usuario" required value="<%=usu.getNombreusuario()%>"/>
                                                <label for="inputUser">Nombre Usuario</label>
                                            </div>
                                        </div>
                                        <div class="col-md-6">
                                            <div class="form-floating">
                                                <input class="form-control" name = "contrasenia" id="contrasenia" type="password" placeholder="Ingrese la contraseña" value="<%=usu.getContrasenia()%>" required/>
                                                <label for="inputPassword">Contraseña</label>
                                            </div>
                                        </div>
                                    </div>
                                    <% String rol = (String) request.getSession().getAttribute("rol");
                                        if ("Admin".equals(rol)) {
                                    %>   
                                    <div class="row mb-3">
                                        <div class="col-md-3">
                                            <div class="form-floating mb-3 mb-md-0">
                                                <select class="form-control" id="rol" name="rol" value="<%=usu.getRol()%>" required >
                                                    <option value="">--- Selecciona ---</option>
                                                    <option value="Admin">Admin</option>
                                                    <option value="Odontologo">Odontologo</option>
                                                    <option value="Secretario">Secretario</option>
                                                    <option value="Usuario">Usuario</option>
                                                    <option value="Responsable">Responsable</option>
                                                </select>
                                            </div>
                                        </div>
                                    </div>
                                    <% } else {%>
                                    <input class="form-control" type="text" name="rol" id="rol" value="<%=usu.getRol()%>" placeholder="" readonly>
                                    <label for="floatingPassword">Rol</label>
                                    <% }%> 
                                    <div class="row mb-3">
                                        <div class="col-md-3">
                                            <div class="mt-4 md-0">
                                                <div class="d-grid">
                                                    <button class="btn btn-primary btn-block" type="submit">Editar Usuario</button>
                                                </div>
                                            </div>
                                        </div>
                                        <div class="col-md-3">
                                            <div class="mt-4 md-0">
                                                <div class="d-grid">
                                                    <a class="btn btn-danger btn-block" href="svUsuario">Cancelar</a>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </form>
                            </div>
                        </div>
                    </div>
                </main>
                <jsp:include page="layout/footer.jsp"/>
            </div>
        </div>
        <jsp:include page="layout/scripts.jsp"/>
    </body>
</html>

