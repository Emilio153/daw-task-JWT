package com.daw.web.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.daw.persistence.entities.Tarea;
import com.daw.services.TareaService;

@RestController
@RequestMapping("/tareas")
public class TareaController {

	@Autowired
	private TareaService tareaService;

	@GetMapping
	public ResponseEntity<List<Tarea>> list() {
		return ResponseEntity.ok(this.tareaService.findByUser());
	}

	@GetMapping("/{idTarea}")
	public ResponseEntity<Tarea> findById(@PathVariable int idTarea) {
		return ResponseEntity.ok(this.tareaService.findByIdAndUser(idTarea));
	}

	@PostMapping
	public ResponseEntity<Tarea> create(@RequestBody Tarea tarea) {
		return ResponseEntity.status(HttpStatus.CREATED).body(this.tareaService.create(tarea));
	}

	@PutMapping("/{idTarea}")
	public ResponseEntity<Tarea> update(@PathVariable int idTarea, @RequestBody Tarea tarea) {
		return ResponseEntity.ok(this.tareaService.update(tarea, idTarea));
	}

	@DeleteMapping("/{idTarea}")
	public ResponseEntity<Void> delete(@PathVariable int idTarea) {
		this.tareaService.delete(idTarea);
		return ResponseEntity.ok().build();
	}

	@PutMapping("/{idTarea}/iniciar")
	public ResponseEntity<Tarea> iniciarTarea(@PathVariable int idTarea){
		return ResponseEntity.ok(this.tareaService.marcarEnProgreso(idTarea));
	}

	@PutMapping("/{idTarea}/completar")
	public ResponseEntity<Tarea> completarTarea(@PathVariable int idTarea){
		return ResponseEntity.ok(this.tareaService.marcarCompletada(idTarea)); 
	}
	
	@GetMapping("/pendientes")
	public ResponseEntity<List<Tarea>> pendientes(){
		return ResponseEntity.ok(this.tareaService.pendientes());
	}

	@GetMapping("/en-progreso")
	public ResponseEntity<List<Tarea>> enProgreso(){
		return ResponseEntity.ok(this.tareaService.enProgreso());
	}

	@GetMapping("/completadas")
	public ResponseEntity<List<Tarea>> completadas(){
		return ResponseEntity.ok(this.tareaService.completadas());
	}
}