package com.elcoxie.backend_tienda;

import com.elcoxie.backend_tienda.model.Rol;
import com.elcoxie.backend_tienda.model.Usuario;
import com.elcoxie.backend_tienda.repository.RolRepository;
import com.elcoxie.backend_tienda.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(
            RolRepository rolRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            // Crear roles si no existen
            Rol roleAdmin = rolRepository.findByNombre("ROLE_ADMIN")
                    .orElseGet(() -> {
                        Rol rol = new Rol();
                        rol.setNombre("ROLE_ADMIN");
                        return rolRepository.save(rol);
                    });

            Rol roleUser = rolRepository.findByNombre("ROLE_USER")
                    .orElseGet(() -> {
                        Rol rol = new Rol();
                        rol.setNombre("ROLE_USER");
                        return rolRepository.save(rol);
                    });

            // Crear usuario admin si no existe
            if (usuarioRepository.findByUsername("admin").isEmpty()) {
                Usuario admin = Usuario.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin123"))
                        .email("admin@tienda.com")
                        .roles(Set.of(roleAdmin))
                        .build();
                usuarioRepository.save(admin);
                System.out.println("✅ Usuario ADMIN creado: admin / admin123");
            }

            // Crear usuario normal si no existe
            if (usuarioRepository.findByUsername("user").isEmpty()) {
                Usuario user = Usuario.builder()
                        .username("user")
                        .password(passwordEncoder.encode("user123"))
                        .email("user@tienda.com")
                        .roles(Set.of(roleUser))
                        .build();
                usuarioRepository.save(user);
                System.out.println("✅ Usuario USER creado: user / user123");
            }
        };
    }
}
