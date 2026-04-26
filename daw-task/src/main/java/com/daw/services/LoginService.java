package com.daw.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.daw.persistence.entities.Usuario;
import com.daw.persistence.repositories.UsuarioRepository;
import com.daw.services.dto.LoginRequest;
import com.daw.services.dto.LoginResponse;
import com.daw.services.dto.RefreshDTO;
import com.daw.services.exceptions.TareaException;
import com.daw.web.config.JwtUtils;

@Service
public class LoginService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public String registrar(LoginRequest request) {
        if (usuarioRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new TareaException("El usuario ya existe");
        }

        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setUsername(request.getUsername());
        nuevoUsuario.setPassword(passwordEncoder.encode(request.getPassword()));
        nuevoUsuario.setRol("USER");
        usuarioRepository.save(nuevoUsuario);

        return jwtUtil.create(nuevoUsuario.getUsername());
    }

    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        
        // Obtenemos el username del objeto de autenticación de Spring
        String username = authentication.getName();
        String token = jwtUtil.create(username);

        // Devolvemos el token
        return new LoginResponse(token, token);
    }

    public LoginResponse refresh(RefreshDTO dto) {
        if (jwtUtil.isValid(dto.getRefresh())) {
            String username = jwtUtil.getUsername(dto.getRefresh());
            String newToken = jwtUtil.create(username);
            return new LoginResponse(newToken, newToken);
        }
        throw new TareaException("Token inválido");
    }
}