package org.veiculos.resource;

import Client.DollarService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.veiculos.entity.Veiculo;
import org.veiculos.service.VeiculoService;

import java.util.List;
import java.util.Optional;

@Path("/veiculos")
@Tag(name = "Veículos", description = "Gerencia os veículos do sistema")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VeiculoResource {

    @Inject
    VeiculoService veiculoService;
    @Inject
    DollarService currencyService;
    @Produces(MediaType.APPLICATION_JSON)


    // 🔹 Buscar todos os veículos
    @Operation(summary = "Lista todos os veículos", description = "Retorna todos os veículos cadastrados no sistema.")
    @APIResponse(responseCode = "200", description = "Lista retornada com sucesso",
            content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Veiculo.class)))

    @GET
    @RolesAllowed({"user", "admin"})
    public List<Veiculo> listarTodos() {
        return veiculoService.findAll();
    }

    // 🔹 Buscar veículo por ID
    @Operation(summary = "Busca veículo por ID")
    @APIResponse(responseCode = "200", description = "Veículo encontrado")
    @APIResponse(responseCode = "404", description = "Veículo não encontrado")
    @GET
    @Path("/{id}")
    public Response buscarPorId(
            @Parameter(description = "ID do veículo a ser buscado", required = true)
            @PathParam("id") Long id) {
        Optional<Veiculo> veiculoOpt = veiculoService.findById(id);
        if (veiculoOpt.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Veículo não encontrado ou inativo")
                    .build();
        }
        return Response.ok(veiculoOpt.get()).build();
    }

    // 🔹 Criar novo veículo
    @Operation(summary = "Cria um novo veículo")
    @APIResponse(responseCode = "201", description = "Veículo criado com sucesso")
    @APIResponse(responseCode = "409", description = "Conflito ao criar veículo (duplicado ou inválido)")
     @Transactional
    @POST
    @RolesAllowed("admin")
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
    @Operation(summary = "Atualiza um veículo existente")
    @APIResponse(responseCode = "200", description = "Veículo atualizado com sucesso")
    @APIResponse(responseCode = "404", description = "Veículo não encontrado")
    @PUT
    @Path("/{id}")
    @Transactional
    public Response atualizar(
            @Parameter(description = "ID do veículo", required = true)
            @PathParam("id") Long id,
            @Valid Veiculo veiculo) {

        Optional<Veiculo> existente = veiculoService.findById(id);
        if (existente.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).entity("Veículo não encontrado").build();
        }

        Veiculo atualizado = veiculoService.update(id, veiculo);
        return Response.ok(atualizado).build();
    }

    // 🔹 Deletar veículo
    @Operation(summary = "Deleta (inativa) um veículo")
    @APIResponse(responseCode = "204", description = "Veículo removido com sucesso")
    @APIResponse(responseCode = "404", description = "Veículo não encontrado")
    @DELETE
    @Path("/{id}")
    @Transactional
    public Response deletar(
            @Parameter(description = "ID do veículo", required = true)
            @PathParam("id") Long id) {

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
    @Operation(summary = "Busca veículos por marca, ano e cor")
    @GET
    @Path("/filtromarca")
    public List<Veiculo> buscarPorMarcaAnoCor(
            @Parameter(description = "Marca do veículo") @QueryParam("marca") String marca,
            @Parameter(description = "Ano de fabricação") @QueryParam("ano") Integer ano,
            @Parameter(description = "Cor do veículo") @QueryParam("cor") String cor) {
        return veiculoService.findByMarcaAnoCor(marca, ano, cor);
    }

    // 🔹 Buscar por faixa de preço
    @Operation(summary = "Busca veículos por faixa de preço")
    @GET
    @Path("/preco")
    public List<Veiculo> buscarPorFaixaDePreco(
            @Parameter(description = "Preço mínimo") @QueryParam("min") Double min,
            @Parameter(description = "Preço máximo") @QueryParam("max") Double max) {
        return veiculoService.findByFaixaDePreco(min, max);
    }
}
