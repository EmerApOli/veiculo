package org.veiculos.service;

import Client.DollarService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import org.jboss.logging.Logger;
import org.veiculos.entity.Veiculo;
import org.veiculos.repository.VeiculoRepository;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class VeiculoService {

    private static final Logger LOG = Logger.getLogger(VeiculoService.class);

    @Inject
    VeiculoRepository veiculoRepository;
    @Inject
    DollarService currencyService;

    public List<Veiculo> findAll() {
        try {
            return veiculoRepository.findByAtivoTrue();
        } catch (Exception e) {
            LOG.error("Erro ao buscar todos os veículos: " + e.getMessage(), e);
            throw new RuntimeException("Erro ao buscar veículos. Tente novamente mais tarde.");
        }
    }

    public Optional<Veiculo> findById(Long id) {
        try {
            return veiculoRepository.findByIdOptional(id)
                    .filter(Veiculo::isAtivo);
        } catch (Exception e) {
            LOG.error("Erro ao buscar veículo por ID: " + id, e);
            throw new RuntimeException("Erro ao buscar veículo com ID " + id);
        }
    }

    public Veiculo save(Veiculo veiculo) {
        try {
            if (veiculoRepository.find("placa", veiculo.getPlaca()).firstResultOptional().isPresent()) {
                throw new IllegalArgumentException("Já existe um veículo cadastrado com esta placa: " + veiculo.getPlaca());
            }

            // 🔹 Busca a cotação do dólar (com cache)
            double usdRate = currencyService.getUsdBrlRate();

            // 🔹 Calcula e define o preço em dólar
            double precoEmDolar = veiculo.getPreco() / usdRate;
            veiculo.setPrecoDolar(precoEmDolar);

            veiculoRepository.persist(veiculo);
            return veiculo;

        } catch (IllegalArgumentException e) {
            LOG.warn("Tentativa de cadastrar veículo duplicado: " + e.getMessage());
            throw e;
        } catch (PersistenceException e) {
            LOG.error("Erro de persistência ao salvar veículo: " + e.getMessage(), e);
            throw new RuntimeException("Erro ao salvar veículo. Verifique os dados informados.");
        } catch (Exception e) {
            LOG.error("Erro inesperado ao salvar veículo", e);
            throw new RuntimeException("Erro inesperado ao salvar veículo.");
        }
    }

    public Veiculo update(Long id, Veiculo veiculo) {
        try {
            Optional<Veiculo> existente = veiculoRepository.findByIdOptional(id);
            if (existente.isEmpty() || !existente.get().isAtivo()) {
                throw new IllegalArgumentException("Veículo não encontrado ou inativo para o ID: " + id);
            }

            veiculo.setId(id);
            veiculoRepository.getEntityManager().merge(veiculo);
            return veiculo;
        } catch (IllegalArgumentException e) {
            LOG.warn("Erro de atualização: " + e.getMessage());
            throw e;
        } catch (PersistenceException e) {
            LOG.error("Erro de persistência ao atualizar veículo: " + e.getMessage(), e);
            throw new RuntimeException("Erro ao atualizar veículo. Verifique os dados informados.");
        } catch (Exception e) {
            LOG.error("Erro inesperado ao atualizar veículo", e);
            throw new RuntimeException("Erro inesperado ao atualizar veículo.");
        }
    }

    public void delete(Long id) {
        try {
            Veiculo vehicle = veiculoRepository.findById(id);
            if (vehicle == null || !vehicle.isAtivo()) {
                throw new IllegalArgumentException("Veículo não encontrado ou já inativo para o ID: " + id);
            }

            vehicle.setAtivo(false);
            veiculoRepository.getEntityManager().merge(vehicle);
        } catch (IllegalArgumentException e) {
            LOG.warn("Erro ao excluir veículo: " + e.getMessage());
            throw e;
        } catch (PersistenceException e) {
            LOG.error("Erro de persistência ao excluir veículo: " + e.getMessage(), e);
            throw new RuntimeException("Erro ao excluir veículo. Tente novamente mais tarde.");
        } catch (Exception e) {
            LOG.error("Erro inesperado ao excluir veículo", e);
            throw new RuntimeException("Erro inesperado ao excluir veículo.");
        }
    }

    public List<Veiculo> findByMarcaAnoCor(String marca, Integer ano, String cor) {
        try {
            return veiculoRepository.findByMarcaAnoCor(marca, ano, cor);
        } catch (Exception e) {
            LOG.error("Erro ao buscar veículos por marca/ano/cor", e);
            throw new RuntimeException("Erro ao buscar veículos. Tente novamente mais tarde.");
        }
    }

    public List<Veiculo> findByFaixaDePreco(Double minPreco, Double maxPreco) {
        try {
            return veiculoRepository.findByFaixaDePreco(minPreco, maxPreco);
        } catch (Exception e) {
            LOG.error("Erro ao buscar veículos por faixa de preço", e);
            throw new RuntimeException("Erro ao buscar veículos. Tente novamente mais tarde.");
        }
    }
}
