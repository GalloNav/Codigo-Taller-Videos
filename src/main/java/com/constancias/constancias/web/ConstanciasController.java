package com.constancias.constancias.web;
import com.constancias.alumnos.api.*;
import com.constancias.constancias.application.EmisionService;
import com.constancias.constancias.infrastructure.persistence.Constancia;
import java.util.*;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api")
public class ConstanciasController {
 private final ConsultaAlumnos alumnos; private final EmisionService emision;
 public ConstanciasController(ConsultaAlumnos alumnos,EmisionService emision){this.alumnos=alumnos;this.emision=emision;}
 @GetMapping("/alumnos") public List<AlumnoResumen> buscar(@RequestParam String id){return alumnos.buscar(id);}
 @GetMapping("/alumnos/{id}/confirmacion") public InscripcionConfirmada confirmar(@PathVariable UUID id){return alumnos.confirmar(id);}
 @PostMapping("/alumnos/{id}/constancias") public Constancia generar(@PathVariable UUID id){return emision.generar(id);}
 @ResponseStatus(org.springframework.http.HttpStatus.NOT_FOUND)
 @ExceptionHandler(NoSuchElementException.class) public Map<String,String> ausente(NoSuchElementException e){return Map.of("error",e.getMessage());}
 @ResponseStatus(org.springframework.http.HttpStatus.CONFLICT)
 @ExceptionHandler(IllegalStateException.class) public Map<String,String> invalida(IllegalStateException e){return Map.of("error",e.getMessage());}
}
