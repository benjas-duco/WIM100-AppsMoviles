package com.lospera.wim100.controller;

import com.lospera.wim100.model.Usuario;
import com.lospera.wim100.repository.UsuarioRepository;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Devuelve quién es el usuario del token. La app lo usa para saber nombre, rol y foto. */
@RestController
@RequestMapping("/api/v1/me")
public class MeController {

    private final UsuarioRepository usuarioRepo;

    public MeController(UsuarioRepository usuarioRepo) {
        this.usuarioRepo = usuarioRepo;
    }

    @GetMapping
    public Usuario me(@AuthenticationPrincipal Jwt jwt) {
        return usuarioRepo.findById(UUID.fromString(jwt.getSubject()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }
}
