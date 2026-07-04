package com.example.booksyspa.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.booksyspa.assemblers.AutorAssembler;
import com.example.booksyspa.model.Autor;
import com.example.booksyspa.service.AutorService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Tag(name = "Autores", description = "Gestión de autores")
@Slf4j
@RestController
@RequestMapping("/api/v2/autores")
@CrossOrigin("*")
public class AutorController {

    private final AutorService autorService;
    private final AutorAssembler autorAssembler;

    public AutorController(AutorService autorService, AutorAssembler autorAssembler) {
        this.autorService = autorService;
        this.autorAssembler = autorAssembler;
    }

    @Operation(
        summary = "Obtener todos los autores",
        description = "Retorna la lista completa de autores registrados en el sistema"
    )
    @ApiResponse(responseCode = "200", description = "Lista de autores obtenida exitosamente")
    @GetMapping
    public CollectionModel<EntityModel<Autor>> getAllAutores() {
        log.info("GET /api/v2/autores");
        List<EntityModel<Autor>> autores = autorService.obtenerAutores().stream()
                .map(autorAssembler::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(autores, linkTo(methodOn(AutorController.class).getAllAutores()).withSelfRel());
    }

    @Operation(
        summary = "Obtener autor por ID",
        description = "Retorna un autor específico según su ID. Incluye links HATEOAS a sus libros."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Autor encontrado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Autor no encontrado", content = @Content)
    })
    @GetMapping("/{id}")
    public EntityModel<Autor> getAutorById(
            @Parameter(description = "ID del autor a buscar", required = true, example = "1")
            @PathVariable int id) {
        log.info("GET /api/v2/autores/{}", id);
        return autorAssembler.toModelWithUpdateAndDeleteLinks(autorService.buscarAutorPorId(id));
    }
    

    @Operation(
        summary = "Crear nuevo autor",
        description = "Registra un nuevo autor en el sistema. El nombre y apellido son obligatorios."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Autor creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o campos obligatorios vacíos", content = @Content)
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Datos del autor a registrar",
        required = true,
        content = @Content(
            schema = @Schema(implementation = Autor.class),
            examples = @ExampleObject(
                name = "Ejemplo de autor",
                value = """
                {
                    "nombre": "Gabriel",
                    "apellido": "García Márquez",
                    "nacionalidad": "Colombiana",
                    "fechaNacimiento": "1927-03-06",
                    "premios": "Premio Nobel de Literatura"
                }
                """
            )
        )
    )
    @PostMapping
    public ResponseEntity<EntityModel<Autor>> createAutor(@Valid @RequestBody Autor autor) {
        log.info("POST /api/v2/autores");
        return new ResponseEntity<>(autorAssembler.toModel(autorService.guardar(autor)), HttpStatus.CREATED);
    }

    @Operation(
        summary = "Actualizar autor",
        description = "Actualiza los datos de un autor existente según su ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Autor actualizado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Autor no encontrado", content = @Content),
        @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Autor>> updateAutor(
            @Parameter(description = "ID del autor a actualizar", required = true, example = "1")
            @PathVariable int id,
            @Valid @RequestBody Autor autor) {
        log.info("PUT /api/v2/autores/{}", id);
        return ResponseEntity.ok(autorAssembler.toModel(autorService.actualizar(id, autor)));
    }

    @Operation(
        summary = "Eliminar autor",
        description = "Elimina un autor del sistema según su ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Autor eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Autor no encontrado", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAutor(
            @Parameter(description = "ID del autor a eliminar", required = true, example = "1")
            @PathVariable int id) {
        log.info("DELETE /api/v2/autores/{}", id);
        autorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // 
}