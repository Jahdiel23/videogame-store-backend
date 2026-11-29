package com.tecnm.merida.videogame_store_backend.security;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
public final class SecurityResponse {
    private SecurityResponse() {}
    // Only fixed server messages are used, never request values or exception details.
    public static void unauthorized(HttpServletResponse response) throws IOException {
        response.setHeader("WWW-Authenticate", "Bearer");
        write(response, 401, "Autenticacion requerida o token invalido/expirado.");
    }
    public static void forbidden(HttpServletResponse response) throws IOException {
        write(response, 403, "No tienes permiso para realizar esta operacion.");
    }
    private static void write(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json");
        response.getWriter().write("{\"status\":" + status + ",\"message\":\"" + message + "\"}");
    }
}
