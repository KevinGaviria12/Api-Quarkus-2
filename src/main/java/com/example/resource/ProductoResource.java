package com.example.resource;

import com.example.model.Producto;
import io.smallrye.mutiny.Uni;
import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/productos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductoResource {

    @GET
    public Uni<List<Producto>> listar() {
        return Producto.listAll();
    }

    @POST
    @WithTransaction
    public Uni<Producto> crear(Producto producto) {
        return producto.persist().replaceWith(producto);
    }

    @GET
    @Path("/{id}")
    public Uni<Response> buscar(@PathParam("id") Long id) {
        return Producto.findById(id)
                .onItem().ifNotNull().transform(prod -> Response.ok(prod).build())
                .onItem().ifNull().continueWith(Response.status(Response.Status.NOT_FOUND).build());
    }

    @PUT
    @Path("/{id}")
    @WithTransaction
    public Uni<Response> actualizar(@PathParam("id") Long id, Producto producto) {
        return Producto.findById(id)
                .onItem().ifNotNull().transformToUni(existente -> {
                    Producto p = (Producto) existente;
                    p.nombre = producto.nombre;
                    p.descripcion = producto.descripcion;
                    p.precio = producto.precio;
                    return p.persist().replaceWith(Response.ok(p).build());
                })
                .onItem().ifNull().continueWith(Response.status(Response.Status.NOT_FOUND).build());
    }

    @DELETE
    @Path("/{id}")
    @WithTransaction
    public Uni<Response> eliminar(@PathParam("id") Long id) {
        return Producto.deleteById(id)
                .map(deleted -> deleted
                        ? Response.noContent().build()
                        : Response.status(Response.Status.NOT_FOUND).build());
    }
}
