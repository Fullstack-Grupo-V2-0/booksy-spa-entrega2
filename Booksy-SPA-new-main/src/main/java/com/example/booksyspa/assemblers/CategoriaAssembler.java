package com.example.booksyspa.assemblers;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;
import org.springframework.stereotype.Component;

import com.example.booksyspa.controller.AutorController;
import com.example.booksyspa.controller.CategoriaController;
import com.example.booksyspa.controller.LibroController;
import com.example.booksyspa.model.Autor;
import com.example.booksyspa.model.Categoria;

@Component
public class CategoriaAssembler implements RepresentationModelAssembler<Categoria, EntityModel<Categoria>> {

    @Override
    public EntityModel<Categoria> toModel(Categoria categoria) {
        Link selfLink = linkTo(methodOn(CategoriaController.class).getCategoriaById(categoria.getIdCategoria())).withSelfRel();
        Link librosLink = linkTo(methodOn(LibroController.class).getLibrosByCategoria(categoria.getIdCategoria())).withRel("libros-de-la-categoria");
        return EntityModel.of(categoria, selfLink, librosLink);
    }

    public EntityModel<Categoria> toModelWithUpdateAndDeleteLinks(Categoria categoria) {
        Link selfLink = linkTo(methodOn(CategoriaController.class).getCategoriaById(categoria.getIdCategoria())).withSelfRel();
        Link librosLink = linkTo(methodOn(LibroController.class).getLibrosByCategoria(categoria.getIdCategoria())).withRel("libros-de-la-categoria");
        Link updateLink = linkTo(methodOn(CategoriaController.class).updateCategoria(categoria.getIdCategoria(), categoria)).withRel("actualizar-categoria");
        Link deleteLink = linkTo(methodOn(CategoriaController.class).deleteCategoria(categoria.getIdCategoria())).withRel("eliminar-categoria");
        return EntityModel.of(categoria, selfLink, librosLink, updateLink, deleteLink);
    }

    public EntityModel<Categoria> toModelWithSelfLink(Categoria categoria) {
        Link selfLink = linkTo(methodOn(CategoriaController.class).getCategoriaById(categoria.getIdCategoria())).withSelfRel();
        return EntityModel.of(categoria, selfLink);
    }

}
