package com.veterinaria.aweno.controller;

import com.veterinaria.aweno.dto.PersonaDTO;
import com.veterinaria.aweno.service.PersonaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/personas")
public class PersonaController {
    @Autowired
    private PersonaService personaService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<PersonaDTO> listar() {
        return personaService.listar();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PersonaDTO> crear(@RequestBody @Valid PersonaDTO dto) {
        PersonaDTO nueva = personaService.guardar(dto);
        return ResponseEntity.ok(nueva);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASESOR')")
    public ResponseEntity<PersonaDTO> obtener(@PathVariable Long id) {
        Optional<PersonaDTO> personaEncontrada = personaService.obtener(id);
        return personaEncontrada
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PersonaDTO> actualizar(@PathVariable Long id, @RequestBody @Valid PersonaDTO dto) {
        PersonaDTO actualizada = personaService.actualizar(id, dto);
        return ResponseEntity.ok(actualizada);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        personaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mensaje")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASESOR')")
    public String mensajePrivado() {
        return "Este es un mensaje privado que solo ven los roles ADMIN y ASESOR";
    }
}