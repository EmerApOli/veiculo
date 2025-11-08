package org.veiculos.resource;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.veiculos.entity.Veiculo;
import org.veiculos.service.VeiculoService;

import java.util.List;
import java.util.Optional;

@Path("/veiculos")

public class VeiculoResource {

    @Inject
    VeiculoService veiculoService;

    // 🔹 Buscar todos os veículos ativos
    @GET
    @Path("/todos")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public List<Veiculo> listarTodos() {
        return veiculoService.findAll();
    }

    // 🔹 Buscar veículo por ID
    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response buscarPorId(@PathParam("id") Long id) {
        Optional<Veiculo> veiculoOpt = veiculoService.findById(id);
        if (veiculoOpt.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Veículo não encontrado ou inativo")
                    .build();
        }
        return Response.ok(veiculoOpt.get()).build();
    }

    // 🔹 Criar novo veículo
    @POST
    @Transactional
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response criar(@Valid Veiculo veiculo) {
        try {
            Veiculo novo = veiculoService.save(veiculo);
            return Response.status(Response.Status.CREATED).entity(novo).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(e.getMessage())
                    .build();
        }
    }

    // 🔹 Atualizar veículo
    @PUT
    @Path("/{id}")
    @Transactional
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response atualizar(@PathParam("id") Long id, @Valid Veiculo veiculo) {
        Optional<Veiculo> existente = veiculoService.findById(id);
        if (existente.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).entity("Veículo não encontrado").build();
        }

        Veiculo atualizado = veiculoService.update(id, veiculo);
        return Response.ok(atualizado).build();
    }

    // 🔹 Deletar (inativar) veículo
    @DELETE
    @Path("/{id}")
    @Transactional
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response deletar(@PathParam("id") Long id) {
        Optional<Veiculo> existente = veiculoService.findById(id);
        if (existente.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Veículo não encontrado")
                    .build();
        }

        veiculoService.delete(id);
        return Response.noContent().build();
    }

    // 🔹 Buscar por marca, ano e cor
    @GET
    @Path("/filtromarca")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Veiculo> buscarPorMarcaAnoCor(
            @QueryParam("marca") String marca,
            @QueryParam("ano") Integer ano,
            @QueryParam("cor") String cor) {
        return veiculoService.findByMarcaAnoCor(marca, ano, cor);
    }

    // 🔹 Buscar por faixa de preço
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/preco")
    public List<Veiculo> buscarPorFaixaDePreco(
            @QueryParam("min") Double min,
            @QueryParam("max") Double max) {
        return veiculoService.findByFaixaDePreco(min, max);
    }
}
