package com.example.msusuarios.controller;


import java.util.List;
import java.util.stream.Collectors;


import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import com.example.msusuarios.assemblers.UsuarioAssemblers;
import com.example.msusuarios.model.Usuario;
import com.example.msusuarios.service.UsuarioService;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;


import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;


import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;


@Slf4j
@RestController
@RequestMapping("/api/v1/usuarios")
@CrossOrigin("*")


@Tag(
    name = "Usuarios",
    description = "Endpoints para la gestión de usuarios del sistema (CRUD y búsquedas)."
)
public class UsuarioController {


    private final UsuarioService usuarioService;
    private final UsuarioAssemblers assemblers;


    public UsuarioController(UsuarioService usuarioService, UsuarioAssemblers assemblers) {
        this.usuarioService = usuarioService;
        this.assemblers = assemblers;
    }


   
    @Operation(
        summary = "Obtener todos los usuarios",
        description = "Retorna la lista completa de usuarios registrados en el sistema."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Usuarios obtenidos correctamente"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })


    //NUEVO//
    @GetMapping
        public CollectionModel<EntityModel<Usuario>> getAllUsuarios() {
        log.info("GET /api/v1/usuarios");


        List<EntityModel<Usuario>> usuarios = usuarioService.getUsuarios().stream()
            .map(assemblers::toModel) //  
            .collect(Collectors.toList());


        return CollectionModel.of(
            usuarios,
            linkTo(methodOn(UsuarioController.class).getAllUsuarios()).withSelfRel()
        );
        }
    // NUEVO //




    @Operation(
        summary = "Obtener usuario por ID",
        description = "Retorna la información de un usuario específico utilizando su identificador."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Usuario encontrado correctamente"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    })
    @GetMapping("/{id}")
    public EntityModel<Usuario> getUsuarioById(@PathVariable int id) {
        log.info("GET /api/v1/usuarios/{}", id);
        return assemblers.toModel(usuarioService.getUsuarioById(id));
    }


   
    @Operation(
        summary = "Buscar usuario por email",
        description = "Obtiene la información de un usuario a partir de su correo electrónico."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Usuario encontrado correctamente"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    })
    @GetMapping("/email/{email}")
    public EntityModel<Usuario> getUsuarioByEmail(@PathVariable String email) {
        log.info("GET /api/v1/usuarios/email/{}", email);
        return assemblers.toModel(usuarioService.getUsuarioByEmail(email));
    }


   
    @Operation(
        summary = "Registrar usuario",
        description = "Crea un nuevo usuario en el sistema con la información proporcionada."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Usuario creado correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    })
    @PostMapping
    public ResponseEntity<EntityModel<Usuario>> createUsuario(@Valid @RequestBody Usuario usuario) {
        log.info("POST /api/v1/usuarios - email={}", usuario.getEmail());


        return new ResponseEntity<>(
                assemblers.toModel(usuarioService.saveUsuario(usuario)),
                HttpStatus.CREATED
        );
    }


   
    @Operation(
        summary = "Actualizar usuario",
        description = "Modifica la información de un usuario existente según su ID."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Usuario actualizado correctamente"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Usuario>> updateUsuario(
            @PathVariable int id,
            @Valid @RequestBody Usuario usuario) {


        log.info("PUT /api/v1/usuarios/{}", id);


        return ResponseEntity.ok(
                assemblers.toModel(usuarioService.updateUsuario(id, usuario))
        );
    }


   
    @Operation(
        summary = "Eliminar usuario",
        description = "Elimina un usuario del sistema utilizando su identificador."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Usuario eliminado correctamente"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUsuario(@PathVariable int id) {
        log.info("DELETE /api/v1/usuarios/{}", id);


        usuarioService.deleteUsuario(id);


        return ResponseEntity.noContent().build();
    }
}
