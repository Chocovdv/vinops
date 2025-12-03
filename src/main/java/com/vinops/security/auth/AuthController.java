package com.vinops.security.auth;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.vinops.security.auth.dto.LoginRequest;
import com.vinops.security.auth.dto.LoginResponse;
import com.vinops.security.jwt.JwtService;
import com.vinops.usuarios.dto.UsuarioActualDto;
import com.vinops.usuarios.services.UsuarioService;

@RestController
@RequestMapping(path = "/api/auth", produces = MediaType.APPLICATION_JSON_VALUE)
public class AuthController {

    private final UsuarioService usuarioService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthController(
            UsuarioService usuarioService,
            JwtService jwtService,
            AuthenticationManager authenticationManager
    ) {
        this.usuarioService = usuarioService;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    /**
     * LOGIN: recibe username/password, valida credenciales con Spring Security
     * y genera un token JWT + datos del usuario actual.
     */
    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public LoginResponse login(@RequestBody LoginRequest request) {
        try {
            // 1) Crear el token de autenticación con las credenciales
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    );

            // 2) Delegar en Spring Security (usa tu UserDetailsService + PasswordEncoder)
            Authentication authentication = authenticationManager.authenticate(authToken);

            // 3) Guardar en el contexto (por si hace falta en esta request)
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 4) Username "oficial" devuelto por Spring
            String username = authentication.getName();

            // 5) Cargar datos del usuario actual (DTO que ya usas en /me)
            UsuarioActualDto usuarioActual = usuarioService.obtenerUsuarioActualPorUsername(username);

            // 6) Sacar rol para meterlo en el JWT
            String rol = usuarioActual.getRol().name(); // ADMIN / OPERARIO
            List<String> roles = List.of(rol);

            // 7) Generar token JWT
            String token = jwtService.generateToken(username, roles);

            // 8) Devolver token + usuario
            return new LoginResponse(token, usuarioActual);

        } catch (BadCredentialsException ex) {
            throw new BadCredentialsException("Credenciales incorrectas");
        }
    }

    /**
     * Devuelve información del usuario actualmente autenticado.
     * Con JWT seguirá funcionando: se usará el username del SecurityContext.
     */
    @GetMapping("/me")
    public UsuarioActualDto me(Authentication authentication) {
        String username = authentication.getName(); // el username del login
        return usuarioService.obtenerUsuarioActualPorUsername(username);
    }
}
