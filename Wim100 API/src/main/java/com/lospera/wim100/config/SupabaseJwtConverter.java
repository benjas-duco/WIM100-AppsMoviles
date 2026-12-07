package com.lospera.wim100.config;

import com.lospera.wim100.repository.UsuarioRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Convierte el JWT de Supabase en una autenticación de Spring.
 * El rol (ADMIN / NORMAL) NO viene en el token: se busca en nuestra tabla "usuarios"
 * usando el claim "sub" (= UUID del usuario en Supabase Auth).
 * Si el usuario existe en Auth pero no en "usuarios", queda sin roles -> 403.
 */
@Component
public class SupabaseJwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UsuarioRepository usuarioRepo;

    public SupabaseJwtConverter(UsuarioRepository usuarioRepo) {
        this.usuarioRepo = usuarioRepo;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        try {
            UUID id = UUID.fromString(jwt.getSubject());
            usuarioRepo.findById(id).ifPresent(u ->
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + u.getRol().name())));
        } catch (IllegalArgumentException ignored) {
            // sub no es un UUID: se queda sin roles
        }
        return new JwtAuthenticationToken(jwt, authorities, jwt.getSubject());
    }
}
