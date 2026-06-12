package com.veterinaria.aweno.controller;

import com.veterinaria.aweno.dto.LoginRequestDTO;
import com.veterinaria.aweno.dto.LoginResponseDTO;
import com.veterinaria.aweno.model.Persona;
import com.veterinaria.aweno.security.jwt.JwtUtil;
import com.veterinaria.aweno.service.PersonaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/home")
public class HomeController {
    @Autowired
    private PersonaService personaService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/public")
    public String mensajePublico() {
        return "Bienvenido a la API pública de la veterinaria";
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO loginRequest) {
        Optional<Persona> personaOpt = personaService.autenticar(
                loginRequest.getCorreo(),
                loginRequest.getPassword()
        );
        if (personaOpt.isPresent()) {
            Persona persona = personaOpt.get();
            String token = jwtUtil.generarToken(persona.getCorreo());
            LoginResponseDTO response = new LoginResponseDTO(
                    token,
                    persona.getCorreo(),
                    persona.getRol()
            );
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(401).body("Correo o contraseña incorrectos");
        }
    }
}