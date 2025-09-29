package com.example.resource;

import com.example.model.Person;
import io.smallrye.mutiny.Uni;
import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/persons")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PersonResource {

    @POST
    @WithTransaction
    public Uni<Person> crear(Person person) {
        return Person.persist(person).replaceWith(person);
    }

    @GET
    public Uni<List<Person>> listar() {
        return Person.listAll();
    }

    @GET
    @Path("/{id}") // 👉 buscar por id
    public Uni<Response> buscar(@PathParam("id") Long id) {
        return Person.findById(id)
                .onItem().ifNotNull().transform(p -> Response.ok(p).build())
                .onItem().ifNull().continueWith(Response.status(Response.Status.NOT_FOUND).build());
    }

    @PUT
    @Path("/{id}")
    @WithTransaction
    public Uni<Response> actualizar(@PathParam("id") Long id, Person datos) {
        return Person.findById(id)
                .onItem().ifNotNull().transformToUni(p -> {
                    Person persona = (Person) p;
                    persona.name = datos.name;
                    persona.email = datos.email;
                    return persona.persist().replaceWith(Response.ok(persona).build());
                })
                .onItem().ifNull().continueWith(Response.status(Response.Status.NOT_FOUND).build());
    }

    @DELETE
    @Path("/{id}")
    @WithTransaction
    public Uni<Response> eliminar(@PathParam("id") Long id) {
        return Person.deleteById(id)
                .map(deleted -> deleted
                        ? Response.noContent().build()
                        : Response.status(Response.Status.NOT_FOUND).build());
    }
}
