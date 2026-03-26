package com.example.login_api.controller;

import com.example.login_api.domain.usuario.Usuario;
import com.example.login_api.dto.LoginRequestDTO;
import com.example.login_api.dto.RegistrarRequestDTO;
import com.example.login_api.dto.ResponseDTO;
import com.example.login_api.infra.security.TokenService;
import com.example.login_api.repositorio.UsuarioRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    @PostMapping("/login")
    public ResponseEntity login(@RequestBody LoginRequestDTO body){
        Usuario usuario = this.usuarioRepository.findByEmail(body.email()).orElseThrow(() -> new RuntimeException("Nao achei"));
        if(passwordEncoder.matches(body.senha(), usuario.getSenha())){
            String token = tokenService.generateToken(usuario);
            return ResponseEntity.ok(new ResponseDTO(usuario.getNome(), token));
        }
        return ResponseEntity.badRequest().build();
    }


    @PostMapping("/registrar")
    public ResponseEntity registrar(@RequestBody RegistrarRequestDTO body){
        Optional<Usuario> usuario = this.usuarioRepository.findByEmail(body.email());

        if(usuario.isEmpty()) {
            Usuario novoUsuario = new Usuario();
            novoUsuario.setSenha(passwordEncoder.encode(body.senha()));
            novoUsuario.setNome(body.nome());
            novoUsuario.setEmail(body.email());
            this.usuarioRepository.save(novoUsuario);
            String token = tokenService.generateToken(novoUsuario);
            return ResponseEntity.ok(new ResponseDTO(novoUsuario.getNome(), token));

        }
        return ResponseEntity.badRequest().build();
    }
}
