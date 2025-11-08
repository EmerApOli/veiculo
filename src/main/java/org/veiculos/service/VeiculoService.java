package org.veiculos.service;


import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.veiculos.entity.Veiculo;
import org.veiculos.repository.VeiculoRepository;


import java.util.List;
import java.util.Optional;
@ApplicationScoped
public class VeiculoService {


    @Inject
    VeiculoRepository veiculoRepository;

    public List<Veiculo> findAll() {
        return veiculoRepository.findByAtivoTrue();
    }

    public Optional<Veiculo> findById(Long id) {
        return veiculoRepository.findByIdOptional(id).filter(Veiculo::isAtivo);
    }
    public Veiculo save(Veiculo veiculo) {
        // 🔹 Verifica se já existe veículo com a mesma placa
        if (veiculoRepository.find("placa", veiculo.getPlaca()).firstResultOptional().isPresent()) {
            throw new RuntimeException("Já existe um veículo cadastrado com esta placa: " + veiculo.getPlaca());
        }

        veiculoRepository.persist(veiculo);
        return veiculo;
    }

    public Veiculo update(Long id, Veiculo veiculo) {
        veiculo.setId(id);
        veiculoRepository.getEntityManager().merge(veiculo);
        return veiculo;
    }

    public void delete(Long id) {
        Veiculo vehicle = veiculoRepository.findById(id);
        if (vehicle != null) {
            vehicle.setAtivo(false);
            veiculoRepository.getEntityManager().merge(vehicle);
        }


    }

    public List<Veiculo> findByMarcaAnoCor(String marca, Integer ano, String cor) {
        return veiculoRepository.findByMarcaAnoCor(marca, ano, cor);
    }

    public List<Veiculo> findByFaixaDePreco(Double minPreco, Double maxPreco) {
        return veiculoRepository.findByFaixaDePreco(minPreco, maxPreco);

    }

}
