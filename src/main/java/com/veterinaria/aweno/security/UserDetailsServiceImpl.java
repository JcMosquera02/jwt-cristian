package com.veterinaria.aweno.security;

import com.veterinaria.aweno.model.Persona;
import com.veterinaria.aweno.repository.PersonaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    private PersonaRepository personaRepository;

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Optional<Persona> personaOptional = personaRepository.findByCorreo(correo);
        if (personaOptional.isEmpty()) {
            throw new UsernameNotFoundException("No se encontró un usuario con el correo: " + correo);
        }
        Persona persona = personaOptional.get();
        return new SecurityUser(persona);
    }
}