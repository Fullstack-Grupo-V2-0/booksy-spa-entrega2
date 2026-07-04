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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.booksyspa.assemblers.PedidoAssembler;
import com.example.booksyspa.model.Pedido;
import com.example.booksyspa.service.PedidoService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;


@Tag(name = "Pedidos", description = "Gestión de pedidos")
@Slf4j
@RestController
@RequestMapping("/api/v2/pedidos")
@CrossOrigin("*")
public class PedidoController {

    private final PedidoService pedidoService;
    private final PedidoAssembler pedidoAssembler;

    public PedidoController(PedidoService pedidoService, PedidoAssembler pedidoAssembler) {
        this.pedidoService = pedidoService;
        this.pedidoAssembler = pedidoAssembler;
    }

    @Operation(
        summary = "Obtener todos los pedidos",
        description = "Retorna la lista completa de pedidos registrados en el sistema"
    )
    @ApiResponse(responseCode = "200", description = "Lista de pedidos obtenida exitosamente")
    @GetMapping
    public CollectionModel<EntityModel<Pedido>> getAllPedidos() {
        log.info("GET /api/v2/pedidos");
        List<EntityModel<Pedido>> pedidos = pedidoService.getPedidos().stream()
                .map(pedidoAssembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(pedidos);
    }

    @Operation(
        summary = "Obtener pedido por ID",
        description = "Retorna un pedido específico según su ID. Incluye links HATEOAS a su cliente y libro."
    )
    @GetMapping("/{id}")
    public EntityModel<Pedido> getPedidoById(@PathVariable int id) {
        log.info("GET /api/v2/pedidos/{}", id);
        return pedidoAssembler.toModel(pedidoService.getPedidoId(id));
    }

    @Operation(
        summary = "Obtener pedidos por cliente",
        description = "Retorna la lista de pedidos asociados a un cliente específico."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Pedidos encontrados exitosamente"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado", content = @Content)
    })
    @GetMapping(value = "/cliente/{idCliente}")
    public CollectionModel<EntityModel<Pedido>> getPedidosByCliente(@PathVariable int idCliente) {
        log.info("GET /api/v2/pedidos/cliente/{}", idCliente);
        List<EntityModel<Pedido>> pedidos = pedidoService.getPedidosPorCliente(idCliente).stream()
                .map(pedidoAssembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(pedidos);
    }

    @Operation(
        summary = "Obtener pedidos por libro",
        description = "Retorna la lista de pedidos asociados a un libro específico."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Pedidos encontrados exitosamente"),
        @ApiResponse(responseCode = "404", description = "Libro no encontrado", content = @Content)
    })
    @GetMapping(value = "/libro/{idLibro}")
    public CollectionModel<EntityModel<Pedido>> getPedidosByLibro(@PathVariable int idLibro) {
        log.info("GET /api/v2/pedidos/libro/{}", idLibro);
        List<EntityModel<Pedido>> pedidos = pedidoService.getPedidosPorLibro(idLibro).stream()
                .map(pedidoAssembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(pedidos);
    }

    @Operation(
        summary = "Obtener pedidos por estado",
        description = "Retorna la lista de pedidos según su estado."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Pedidos encontrados exitosamente"),
        @ApiResponse(responseCode = "404", description = "Pedidos no encontrados", content = @Content)
    })
    @GetMapping(value = "/estado")
    public CollectionModel<EntityModel<Pedido>> getPedidosByEstado(@RequestParam String estado) {
        log.info("GET /api/v2/pedidos/estado?estado={}", estado);
        List<EntityModel<Pedido>> pedidos = pedidoService.getPedidosPorEstado(estado).stream()
                .map(pedidoAssembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(pedidos);
    }

    @Operation(
        summary = "Crear nuevo pedido",
        description = "Registra un nuevo pedido en el sistema. El cliente y libro son obligatorios."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Pedido creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o campos obligatorios vacíos", content = @Content)
    })
    @PostMapping
    public ResponseEntity<EntityModel<Pedido>> createPedido(@Valid @RequestBody Pedido pedido) {
        log.info("POST /api/v2/pedidos");
        return new ResponseEntity<>(pedidoAssembler.toModel(pedidoService.savePedido(pedido)), HttpStatus.CREATED);
    }

    @Operation(
        summary = "Actualizar pedido",
        description = "Actualiza los datos de un pedido existente según su ID. El cliente y libro son obligatorios."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Pedido actualizado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Pedido no encontrado", content = @Content),
        @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Pedido>> updatePedido(@PathVariable int id, @Valid @RequestBody Pedido pedido) {
        log.info("PUT /api/v2/pedidos/{}", id);
        return ResponseEntity.ok(pedidoAssembler.toModel(pedidoService.updatePedido(id, pedido)));
    }

    @Operation(
        summary = "Eliminar pedido",
        description = "Elimina un pedido existente según su ID."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Pedido eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Pedido no encontrado", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePedido(@PathVariable int id) {
        log.info("DELETE /api/v2/pedidos/{}", id);
        pedidoService.deletePedido(id);
        return ResponseEntity.noContent().build();
    }
}
