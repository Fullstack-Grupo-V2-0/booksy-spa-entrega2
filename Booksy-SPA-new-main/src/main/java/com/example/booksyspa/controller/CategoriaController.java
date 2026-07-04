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

import com.example.booksyspa.assemblers.CategoriaAssembler;
import com.example.booksyspa.model.Categoria;
import com.example.booksyspa.service.CategoriaService;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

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

@Tag(name = "Categorías", description = "Gestión de categorías de libros")
@Slf4j
@RestController
@RequestMapping("/api/v2/categorias")
@CrossOrigin("*")
public class CategoriaController {

    private final CategoriaService categoriaService;
    private final CategoriaAssembler categoriaAssembler;

    public CategoriaController(CategoriaService categoriaService, CategoriaAssembler categoriaAssembler) {
        this.categoriaService = categoriaService;
        this.categoriaAssembler = categoriaAssembler;
    }

    @Operation(
        summary = "Obtener todas las categorías",
        description = "Retorna la lista completa de categorías de libros registradas en el sistema"
    )
    @ApiResponse(responseCode = "200", description = "Lista de categorías obtenida exitosamente")
    @GetMapping
    public CollectionModel<EntityModel<Categoria>> getAllCategorias() {
        log.info("GET /api/v2/categorias");
        List<EntityModel<Categoria>> categorias = categoriaService.getCategorias().stream()
                .map(categoriaAssembler::toModel)
                .collect(Collectors.toList());

            return CollectionModel.of(categorias, linkTo(methodOn(CategoriaController.class).getAllCategorias()).withSelfRel());

    }

    @Operation(
        summary = "Obtener categoría por ID",
        description = "Retorna una categoría específica según su ID. Incluye links HATEOAS a los libros de esa categoría."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Categoría encontrada exitosamente"),
        @ApiResponse(responseCode = "404", description = "Categoría no encontrada", content = @Content)
    })
    @GetMapping("/{id}")
    public EntityModel<Categoria> getCategoriaById(
            @Parameter(description = "ID de la categoría a buscar", required = true, example = "1")
            @PathVariable int id) {
        log.info("GET /api/v2/categorias/{}", id);
        return categoriaAssembler.toModelWithUpdateAndDeleteLinks(categoriaService.getCategoriaId(id));
    }

    @Operation(
        summary = "Crear nueva categoría",
        description = "Registra una nueva categoría en el sistema. El nombre es obligatorio."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Categoría creada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o nombre vacío", content = @Content)
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Datos de la categoría a registrar",
        required = true,
        content = @Content(
            schema = @Schema(implementation = Categoria.class),
            examples = @ExampleObject(
                name = "Ejemplo de categoría",
                value = """
                {
                    "nombre": "Ciencia Ficción",
                    "descripcion": "Libros ambientados en futuros posibles, tecnología avanzada o mundos alternativos"
                }
                """
            )
        )
    )
    @PostMapping
    public ResponseEntity<EntityModel<Categoria>> createCategoria(@Valid @RequestBody Categoria categoria) {
        log.info("POST /api/v2/categorias");
        return new ResponseEntity<>(categoriaAssembler.toModel(categoriaService.saveCategoria(categoria)), HttpStatus.CREATED);
    }

    @Operation(
        summary = "Actualizar categoría",
        description = "Actualiza los datos de una categoría existente según su ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Categoría actualizada exitosamente"),
        @ApiResponse(responseCode = "404", description = "Categoría no encontrada", content = @Content),
        @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Categoria>> updateCategoria(
            @Parameter(description = "ID de la categoría a actualizar", required = true, example = "1")
            @PathVariable int id,
            @Valid @RequestBody Categoria categoria) {
        log.info("PUT /api/v2/categorias/{}", id);
        return ResponseEntity.ok(categoriaAssembler.toModel(categoriaService.updateCategoria(id, categoria)));
    }

    @Operation(
        summary = "Eliminar categoría",
        description = "Elimina una categoría del sistema según su ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Categoría eliminada exitosamente"),
        @ApiResponse(responseCode = "404", description = "Categoría no encontrada", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategoria(
            @Parameter(description = "ID de la categoría a eliminar", required = true, example = "1")
            @PathVariable int id) {
        log.info("DELETE /api/v2/categorias/{}", id);
        categoriaService.deleteCategoria(id);
        return ResponseEntity.noContent().build();
    }
}