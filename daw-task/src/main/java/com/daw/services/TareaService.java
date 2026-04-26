package com.daw.services;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.daw.persistence.entities.Estado;
import com.daw.persistence.entities.Tarea;
import com.daw.persistence.entities.Usuario;
import com.daw.persistence.repositories.TareaRepository;
import com.daw.persistence.repositories.UsuarioRepository;
import com.daw.services.exceptions.TareaException;
import com.daw.services.exceptions.TareaNotFoundException;
import com.daw.services.exceptions.TareaSecurityException;

@Service
public class TareaService {

	@Autowired
	private TareaRepository tareaRepository;
	
	@Autowired
	private UsuarioRepository usuarioRepository;

	private boolean isAdmin() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return auth.getAuthorities().stream()
				.anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
	}

	private String getCurrentUsername() {
		return SecurityContextHolder.getContext().getAuthentication().getName();
	}

	// --- Buscar por ID ---

	public Tarea findById(int idTarea) {
		return this.tareaRepository.findById(idTarea)
				.orElseThrow(() -> new TareaNotFoundException("La tarea con id " + idTarea + " no existe. "));
	}

	// Listar tareas: ADMIN ve todas, USER solo las suyas
	public List<Tarea> findByUser() {
		if (isAdmin()) {
			return this.tareaRepository.findAll();
		}
		return this.tareaRepository.findByUsuarioUsername(getCurrentUsername());
	}

	// Buscar por ID securizado
	public Tarea findByIdAndUser(int idTarea) {
		Tarea t = this.findById(idTarea);
		if (!isAdmin() && !t.getUsuario().getUsername().equals(getCurrentUsername())) {
			throw new TareaSecurityException("La tarea no pertenece al usuario. Acceso denegado.");
		}
		return t;
	}

	// --- Crear tarea ---

	public Tarea create(Tarea tarea) {
		if (tarea.getFechaVencimiento().isBefore(LocalDate.now())) {
			throw new TareaException("La fecha de vencimiento debe ser posterior.");
		}
		if (tarea.getEstado() != null) {
			throw new TareaException("No se puede enviar un estado inicial.");
		}
		if (tarea.getFechaCreacion() != null) {
			throw new TareaException("No se puede enviar una fecha de creación.");
		}
        
		String username = getCurrentUsername(); 
	    Usuario usuarioLogueado = usuarioRepository.findByUsername(username)
	            .orElseThrow(() -> new TareaException("Usuario no encontrado en el sistema"));

		tarea.setId(0);
		tarea.setEstado(Estado.PENDIENTE);
		tarea.setFechaCreacion(LocalDate.now());
		tarea.setUsuario(usuarioLogueado);
		tarea.setIdUsuario(usuarioLogueado.getId());
		
		return this.tareaRepository.save(tarea);
	}
	public Tarea update(Tarea tarea, int idTarea) {
		if (tarea.getId() != idTarea) {
			throw new TareaException(String.format("El id del body (%d) y el id del path (%d) no coinciden", tarea.getId(), idTarea));
		}
		
		Tarea tareaBD = this.findByIdAndUser(idTarea);
		
		if (tarea.getEstado() != null) {
			throw new TareaException("No se puede modificar el estado por este método.");
		}
		if (tarea.getFechaCreacion() != null) {
			throw new TareaException("No se puede modificar la fecha de creación.");
		}

		tareaBD.setDescripcion(tarea.getDescripcion());
		tareaBD.setTitulo(tarea.getTitulo());
		tareaBD.setFechaVencimiento(tarea.getFechaVencimiento());

		return this.tareaRepository.save(tareaBD);
	}

	public void delete(int idTarea) {
		Tarea t = this.findByIdAndUser(idTarea);
		this.tareaRepository.delete(t);
	}

	public Tarea marcarEnProgreso(int idTarea) {
		Tarea tarea = this.findByIdAndUser(idTarea);

		if (!tarea.getEstado().equals(Estado.PENDIENTE)) {
			throw new TareaException("La tarea ya está completada o ya está en progreso");
		}

		tarea.setEstado(Estado.EN_PROGRESO);
		return this.tareaRepository.save(tarea);
	}

    public Tarea marcarCompletada(int idTarea) {
        Tarea tarea = this.findByIdAndUser(idTarea);
        
        if (tarea.getEstado().equals(Estado.COMPLETADA)) {
            throw new TareaException("La tarea ya está completada");
        }
        
        tarea.setEstado(Estado.COMPLETADA);
        return this.tareaRepository.save(tarea);
    }
	
	// Filtros por estado
	public List<Tarea> pendientes() {
		return isAdmin() ? this.tareaRepository.findByEstado(Estado.PENDIENTE) 
				         : this.tareaRepository.findByEstadoAndUsuarioUsername(Estado.PENDIENTE, getCurrentUsername());
	}
	
	public List<Tarea> enProgreso() {
		return isAdmin() ? this.tareaRepository.findByEstado(Estado.EN_PROGRESO) 
				         : this.tareaRepository.findByEstadoAndUsuarioUsername(Estado.EN_PROGRESO, getCurrentUsername());
	}

	public List<Tarea> completadas() {
		return isAdmin() ? this.tareaRepository.findByEstado(Estado.COMPLETADA) 
				         : this.tareaRepository.findByEstadoAndUsuarioUsername(Estado.COMPLETADA, getCurrentUsername());
	}
}