package com.cinebox.sesion;

import com.cinebox.directores.DirectorController;
import com.cinebox.peliculas.PeliculaController;
import com.cinebox.usuarios.UsuarioController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AccesoWeb implements WebMvcConfigurer, HandlerInterceptor {
    private final Sesion sesion;

    public AccesoWeb(Sesion sesion) {
        this.sesion = sesion;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).addPathPatterns("/sesion", "/sesion/**", "/mi", "/mi/**",
                "/usuarios", "/usuarios/**", "/directores", "/directores/**",
                "/peliculas", "/peliculas/**", "/listas", "/listas/**", "/reviews", "/reviews/**");
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String method = request.getMethod();
        boolean lectura = "GET".equals(method) || "HEAD".equals(method);
        response.setHeader("Cache-Control", "no-store");

        if (handler instanceof HandlerMethod route && (route.getBeanType() == UsuarioController.class
                || !lectura && (route.getBeanType() == DirectorController.class
                || route.getBeanType() == PeliculaController.class))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Esta operación requiere acceso administrativo.");
        }
        if (!lectura && !sesion.tokenValido(request)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La sesión del formulario venció. Recarga la página.");
        }
        return true;
    }
}
