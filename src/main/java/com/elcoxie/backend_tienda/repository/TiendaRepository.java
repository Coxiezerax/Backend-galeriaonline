package com.elcoxie.backend_tienda.repository;

import com.elcoxie.backend_tienda.model.Tienda;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TiendaRepository extends JpaRepository<Tienda, Long> {
}
