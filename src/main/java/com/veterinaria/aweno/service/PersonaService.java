package com.veterinaria.aweno.service;

import com.veterinaria.aweno.dto.PersonaDTO;
import com.veterinaria.aweno.model.Persona;
import com.veterinaria.aweno.repository.PersonaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PersonaService {
    @Autowired
    private PersonaRepository personaRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<PersonaDTO> listar() {
        List<Persona> personas = personaRepository.findAll();
        List<PersonaDTO> personasDTO = new ArrayList<>();
        for (Persona persona : personas) {
            personasDTO.add(convertirADTO(persona));
        }
        return personasDTO;
    }

    public PersonaDTO guardar(PersonaDTO dto) {
        Persona persona = convertirAEntidad(dto);
        persona.setPassword(passwordEncoder.encode(dto.getPassword()));
        Persona guardada = personaRepository.save(persona);
        return convertirADTO(guardada);
    }

    public Optional<PersonaDTO> obtener(Long id) {
        Optional<Persona> personaEncontrada = personaRepository.findById(id);
        return personaEncontrada.map(this::convertirADTO);
    }

    public PersonaDTO actualizar(Long id, PersonaDTO dto) {
        Persona persona = personaRepository.findById(id).orElseThrow();
        persona.setNombre(dto.getNombre());
        persona.setDireccion(dto.getDireccion());
        persona.setTelefono(dto.getTelefono());
        persona.setCorreo(dto.getCorreo());
        persona.setPassword(passwordEncoder.encode(dto.getPassword()));
        persona.setRol(dto.getRol());
        Persona actualizada = personaRepository.save(persona);
        return convertirADTO(actualizada);
    }

    public void eliminar(Long id) {
        personaRepository.deleteById(id);
    }

    public Optional<Persona> autenticar(String correo, String password) {
        Optional<Persona> personaOpt = personaRepository.findByCorreo(correo);
        if (personaOpt.isPresent()) {
            Persona persona = personaOpt.get();
            if (passwordEncoder.matches(password, persona.getPassword())) {
                return Optional.of(persona);
            }
        }
        return Optional.empty();
    }

    public PersonaDTO convertirADTO(Persona persona) {
        PersonaDTO dto = new PersonaDTO();
        dto.setId(persona.getId());
        dto.setNombre(persona.getNombre());
        dto.setDireccion(persona.getDireccion());
        dto.setTelefono(persona.getTelefono());
        dto.setCorreo(persona.getCorreo());
        dto.setPassword(persona.getPassword());
        dto.setRol(persona.getRol());
        return dto;
    }

    public Persona convertirAEntidad(PersonaDTO dto) {
        Persona persona = new Persona();
        persona.setId(dto.getId());
        persona.setNombre(dto.getNombre());
        persona.setDireccion(dto.getDireccion());
        persona.setTelefono(dto.getTelefono());
        persona.setCorreo(dto.getCorreo());
        persona.setPassword(dto.getPassword());
        persona.setRol(dto.getRol());
        return persona;
    }
}