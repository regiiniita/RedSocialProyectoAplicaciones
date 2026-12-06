package com.aplicaciones_web.red_social_proyecto_final.controller;

import Dominio.Excepciones.AccesoDenegadoException;
import Dominio.Excepciones.CredencialesInvalidasException;
import Dominio.Excepciones.RecursoDuplicadoException;
import Dominio.Excepciones.RecursoNoEncontradoException;
import Dominio.Excepciones.ReglaNegocioException;
import com.aplicaciones_web.red_social_proyecto_final.dto.api.EditarResenaRequest;
import com.aplicaciones_web.red_social_proyecto_final.dto.api.FiltroCatalogo;
import com.aplicaciones_web.red_social_proyecto_final.dto.api.RegistroRequest;
import com.aplicaciones_web.red_social_proyecto_final.dto.api.SesionRequest;
import com.aplicaciones_web.red_social_proyecto_final.services.CategoriaService;
import com.aplicaciones_web.red_social_proyecto_final.services.LugarService;
import com.aplicaciones_web.red_social_proyecto_final.services.ResenaService;
import com.aplicaciones_web.red_social_proyecto_final.services.SesionService;
import com.aplicaciones_web.red_social_proyecto_final.services.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.aplicaciones_web.red_social_proyecto_final.dto.api.ActualizarPerfilRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

/** Atiende las pantallas y los formularios del sitio para clientes. */
@Controller
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;
    @Autowired
    private LugarService lugarService;

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private SesionService sesionService;

    @Autowired
    private ResenaService resenaService;

    @Autowired
    private JwtDecoder jwtDecoder;

    /** La raíz manda a Inicio si hay sesión de cliente, o al login si no la hay. */
    @GetMapping("/")
    public String raiz(HttpSession sesion) {
        return usernameDeSesion(sesion) != null ? "redirect:/inicio" : "redirect:/login";
    }

    /** Indica a la plantilla compartida que debe mostrar el acceso del cliente. */
    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("loginCliente", true);
        return "usuario/login";
    }

    @GetMapping("/registro")
    public String registro() {
        return "usuario/registro";
    }

    /** Inicio: tarjeta de resumen del perfil y feed de la comunidad. */
    @GetMapping("/inicio")
    public String inicio(HttpSession sesion, Model model) {
        String username = usernameDeSesion(sesion);
        if (username == null) return "redirect:/login";
        model.addAttribute("perfil", usuarioService.obtenerMiPerfil(username));
        return "usuario/index";
    }

    /** Abre el catálogo con la lista inicial de lugares. */
    @GetMapping("/catalogo")
    public String catalogo() {
        return "redirect:/api/lugares?vista=catalogo";
    }

    /** Carga los resultados del catálogo y las opciones del formulario. */
    @GetMapping(value = "/api/lugares", params = "vista=catalogo")
    public String catalogoConResultados(
            @Valid @ModelAttribute("filtro") FiltroCatalogo filtro,
            BindingResult resultado,
            Model model) {

        model.addAttribute("categorias", categoriaService.consultar(""));

        if (resultado.hasErrors()) {
            model.addAttribute("errorCatalogo", "Revisa los filtros del catálogo.");
            return "usuario/catalogo";
        }

        model.addAttribute("lugares", lugarService.consultarCatalogo(
                filtro.getQuery(), filtro.getCategoria(), filtro.getOrden()));
        return "usuario/catalogo";
    }

    /** Mi Perfil: encabezado con los datos del usuario con sesión iniciada. */
    @GetMapping("/perfil")
    public String miperfil(HttpSession sesion, Model model) {
        String username = usernameDeSesion(sesion);
        if (username == null) return "redirect:/login";
        model.addAttribute("perfil", usuarioService.obtenerMiPerfil(username));
        // Reseñas del usuario para la pestaña Reseñas (las mismas que da GET /api/resenas?autor=).
        model.addAttribute("resenas", resenaService.consultarPublicas(username, null));
        return "usuario/perfil";
    }

    /**
     * Botón Guardar de Editar reseña en Mi Perfil. Usa la misma lógica que PATCH /api/resenas/{id}:
     * solo el autor puede editarla. El formulario manda _method=PATCH porque HTML solo envía GET y POST.
     */
    @PatchMapping(value = "/perfil/resenas/{id}", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public String editarResena(@PathVariable long id,
                               @Valid @ModelAttribute EditarResenaRequest solicitud,
                               BindingResult resultado,
                               HttpSession sesion,
                               RedirectAttributes redirect) {
        String username = usernameDeSesion(sesion);
        if (username == null) return "redirect:/login";
        if (resultado.hasErrors()) {
            redirect.addFlashAttribute("errorResena", resultado.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/perfil";
        }
        try {
            resenaService.editar(username, id, solicitud);
            redirect.addFlashAttribute("mensajeResena", "Reseña actualizada correctamente.");
        } catch (RecursoNoEncontradoException | AccesoDenegadoException | ReglaNegocioException ex) {
            redirect.addFlashAttribute("errorResena", ex.getMessage());
        }
        return "redirect:/perfil";
    }

    /**
     * Botón Eliminar de la confirmación en Mi Perfil. Usa la misma lógica que DELETE /api/resenas/{id}:
     * solo el autor puede borrarla. El formulario manda _method=DELETE.
     */
    @DeleteMapping("/perfil/resenas/{id}")
    public String eliminarResena(@PathVariable long id, HttpSession sesion, RedirectAttributes redirect) {
        String username = usernameDeSesion(sesion);
        if (username == null) return "redirect:/login";
        try {
            resenaService.eliminar(username, id);
            redirect.addFlashAttribute("mensajeResena", "Reseña eliminada correctamente.");
        } catch (RecursoNoEncontradoException | AccesoDenegadoException ex) {
            redirect.addFlashAttribute("errorResena", ex.getMessage());
        }
        return "redirect:/perfil";
    }

    /** Perfil público: encabezado con los datos de otro usuario. */
    @GetMapping("/perfil/{username}")
    public String perfilPublico(@PathVariable("username") String username, HttpSession sesion, Model model) {
        String actual = usernameDeSesion(sesion);
        if (actual != null && actual.equalsIgnoreCase(username)) return "redirect:/perfil";
        try {
            model.addAttribute("perfil", usuarioService.obtenerPerfilPublico(username));
        } catch (RecursoNoEncontradoException ex) {
            return "redirect:/inicio";
        }
        return "usuario/perfil-publico";
    }

    /** Saca el username del JWT guardado en la sesión al iniciar sesión. */
    private String usernameDeSesion(HttpSession sesion) {
        Object token = sesion.getAttribute("jwtCliente");
        if (token == null) return null;
        try {
            return jwtDecoder.decode(token.toString()).getSubject();
        } catch (JwtException ex) {
            return null; // token vencido o inválido
        }
    }

    /** Muestra Configura tu cuenta con los datos actuales del usuario. */
    @GetMapping("/perfil/configuracion")
    public String mostrarConfiguracion(HttpSession sesion, Model model) {
        String username = usernameDeSesion(sesion);
        if (username == null) return "redirect:/login";
        model.addAttribute("perfil", usuarioService.obtenerMiPerfil(username));
        return "usuario/configuracion";
    }

    /** Recibe el botón Guardar Cambios y usa la misma lógica que PATCH /api/usuarios/me. */
    @PostMapping(value = "/perfil/configuracion", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public String guardarConfiguracion(
            @Valid @ModelAttribute ActualizarPerfilRequest solicitud,
            BindingResult resultado,
            HttpSession sesion,
            Model model) {

        String username = usernameDeSesion(sesion);
        if (username == null) return "redirect:/login";

        if (resultado.hasErrors()) {
            model.addAttribute("perfil", usuarioService.obtenerMiPerfil(username));
            model.addAttribute("errorConfiguracion", resultado.getFieldErrors().get(0).getDefaultMessage());
            return "usuario/configuracion";
        }

        usuarioService.actualizarPerfil(username, solicitud);
        return "redirect:/perfil/configuracion?guardado";
    }

    /** Procesa el registro desde el navegador y vuelve al formulario si hay errores. */
    @PostMapping(
            value = "/api/usuarios",
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE
    )
    public String registrarFormulario(
            @Valid @ModelAttribute RegistroRequest solicitud,
            BindingResult resultado,
            Model model) {

        if (resultado.hasErrors()) {
            model.addAttribute("errorRegistro", "Revisa los datos del registro.");
            return "usuario/registro";
        }

        try {
            usuarioService.registrar(solicitud);
            return "redirect:/login";
        } catch (RecursoDuplicadoException ex) {
            model.addAttribute("errorRegistro", ex.getMessage());
            return "usuario/registro";
        }
    }

    /** Procesa el acceso del cliente y lo lleva a Inicio cuando las credenciales son válidas. */
    @PostMapping(
            value = "/api/sesiones",
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE
    )
    public String iniciarSesionFormulario(
            @Valid @ModelAttribute SesionRequest solicitud,
            BindingResult resultado,
            Model model,
            HttpServletRequest peticion) {

        model.addAttribute("loginCliente", true);

        if (resultado.hasErrors()) {
            model.addAttribute("errorLogin", "Escribe tu usuario y contraseña.");
            return "usuario/login";
        }

        try {
            var respuesta = sesionService.iniciar(solicitud);
            var sesion = peticion.getSession();
            // Renueva el identificador al iniciar sesión y guarda el token del cliente.
            peticion.changeSessionId();
            sesion.setAttribute("jwtCliente", respuesta.getToken());

            return "redirect:/inicio";
        } catch (CredencialesInvalidasException ex) {
            model.addAttribute("errorLogin", "Usuario o contraseña incorrectos.");
            return "usuario/login";
        }
    }
}