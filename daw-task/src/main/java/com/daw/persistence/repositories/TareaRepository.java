package com.daw.persistence.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.daw.persistence.entities.Estado;
import com.daw.persistence.entities.Tarea;

public interface TareaRepository extends JpaRepository<Tarea, Integer> {
    
    // Método para listar tareas de un usuario
    List<Tarea> findByUsuarioUsername(String username);

    // Método para filtrar por ESTADO y por USUARIO a la vez
    List<Tarea> findByEstadoAndUsuarioUsername(Estado estado, String username);
    
    // Método para filtrar solo por estado (ADMIN)
    List<Tarea> findByEstado(Estado estado);
}