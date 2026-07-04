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

import com.example.booksyspa.assemblers.ClienteAssembler;
import com.example.booksyspa.model.Categoria;
import com.example.booksyspa.model.Cliente;
import com.example.booksyspa.service.ClienteService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;


@Tag(name = "Clientes", description = "Gestión de clientes")
@Slf4j
@RestController
@RequestMapping("/api/v2/clientes")
@CrossOrigin("*")
public class ClienteController {

    private final ClienteService clienteService;
    private final ClienteAssembler clienteAssembler;

    public ClienteController(ClienteService clienteService, ClienteAssembler clienteAssembler) {
        this.clienteService = clienteService;
        this.clienteAssembler = clienteAssembler;
    }

    @Operation(
        summary = "Obtener todos los clientes",
        description = "Retorna la lista completa de clientes registrados en el sistema"
    )
    @ApiResponse(responseCode = "200", description = "Lista de clientes obtenida exitosamente")
    @GetMapping
    public CollectionModel<EntityModel<Cliente>> getAllClientes() {
        log.info("GET /api/v2/clientes");
        List<EntityModel<Cliente>> clientes = clienteService.getClientes().stream()
                .map(clienteAssembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(clientes);
    }

    @Operation(
        summary = "Obtener cliente por ID",
        description = "Retorna un cliente específico según su ID. Incluye links HATEOAS a sus pedidos."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cliente encontrado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado", content = @Content)
    })
    @GetMapping(value = "/{id}")
    public EntityModel<Cliente> getClienteById(@PathVariable int id) {
        log.info("GET /api/v2/clientes/{}", id);
        return clienteAssembler.toModelWithUpdateAndDeleteLinks(clienteService.getClienteId(id));
    }

    @Operation(
        summary = "Obtener cliente por RUT",
        description = "Retorna un cliente específico según su RUT. Incluye links HATEOAS a sus pedidos."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cliente encontrado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado", content = @Content)
    })
    @GetMapping(value = "/rut/{rut}")
    public EntityModel<Cliente> getClienteByRut(@PathVariable String rut) {
        log.info("GET /api/v2/clientes/rut/{}", rut);
        return clienteAssembler.toModel(clienteService.getClientePorRut(rut));
    }

    @Operation(
        summary = "Crear nuevo cliente",
        description = "Registra un nuevo cliente en el sistema. El nombre y apellido son obligatorios."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Cliente creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o campos obligatorios vacíos", content = @Content)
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
                "idCliente": 1,
                "rut": "18932345-6",
                "nombre": "Juan",
                "apellido": "Pérez",
                "email": "j.perez@example.com",
                "telefono": "+56912345678"
                }
                """
            )
        )
    )
    @PostMapping
    public ResponseEntity<EntityModel<Cliente>> createCliente(@Valid @RequestBody Cliente cliente) {
        log.info("POST /api/v2/clientes");
        return new ResponseEntity<>(clienteAssembler.toModel(clienteService.saveCliente(cliente)), HttpStatus.CREATED);
    }

    @Operation(
        summary = "Actualizar cliente",
        description = "Actualiza los datos de un cliente existente según su ID. El nombre y apellido son obligatorios."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cliente actualizado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado", content = @Content),
        @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Cliente>> updateCliente(@PathVariable int id, @Valid @RequestBody Cliente cliente) {
        log.info("PUT /api/v2/clientes/{}", id);
        return ResponseEntity.ok(clienteAssembler.toModel(clienteService.updateCliente(id, cliente)));
    }

    @Operation(
        summary = "Eliminar cliente",
        description = "Elimina un cliente existente según su ID. No se puede eliminar si tiene pedidos asociados."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Cliente eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado", content = @Content),
        @ApiResponse(responseCode = "400", description = "No se puede eliminar el cliente debido a pedidos asociados", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCliente(@PathVariable int id) {
        log.info("DELETE /api/v2/clientes/{}", id);
        clienteService.deleteCliente(id);
        return ResponseEntity.noContent().build();
    }
}
