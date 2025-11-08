package org.veiculos.service;


import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.veiculos.entity.Veiculo;
import org.veiculos.repository.VeiculoRepository;
import org.veiculos.service.VeiculoService;


import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class VeiculoServiceTest {


    @Inject
    VeiculoService veiculoService;

    @Inject
    VeiculoRepository veiculoRepository;

    private static Long veiculoIdCriado;


    @Test
    @Order(1)
    @Transactional

    void save() {
        Veiculo v = new Veiculo();
        v.setMarca("Toyota");
        v.setCor("Preto");
        v.setAno(2022);
        v.setPreco(120000);
        v.setAtivo(true);

        Veiculo salvo = veiculoService.save(v);
        assertNotNull(salvo.getId());
        veiculoIdCriado = salvo.getId();

    }

    @Test
    @Order(2)
    @Transactional
    void update() {
        Veiculo v = new Veiculo();
        v.setMarca("Honda");
        v.setCor("Branco");
        v.setAno(2023);
        v.setPreco(135000);
        v.setAtivo(true);

        Veiculo atualizado = veiculoService.update(veiculoIdCriado, v);
        assertEquals("Honda", atualizado.getMarca());
        assertEquals("Branco", atualizado.getCor());
    }


    @Test
    @Order(3)
    @Transactional
    void testFindByMarcaAnoCor() {
        List<Veiculo> lista = veiculoService.findByMarcaAnoCor("Honda", 2023, "Branco");
        assertFalse(lista.isEmpty());
        assertEquals("Honda", lista.get(0).getMarca());
    }

    @Test
    @Order(4)
    @Transactional
    void testFindByFaixaDePreco() {
        List<Veiculo> lista = veiculoService.findByFaixaDePreco(100000.0, 150000.0);
        assertFalse(lista.isEmpty());
    }

    @Test
    @Order(5)
    @Transactional
    void testDelete() {
        veiculoService.delete(veiculoIdCriado);
        Optional<Veiculo> opt = veiculoService.findById(veiculoIdCriado);
        assertTrue(opt.isEmpty(), "O veículo deveria estar inativo (soft delete)");
    }

    @Test
    @Order(2)
    @Transactional
    void testDuplicidadePlacaDeveFalhar() {
        Veiculo duplicado = new Veiculo();
        duplicado.setMarca("Toyota");
        duplicado.setCor("Preto");
        duplicado.setAno(2022);
        duplicado.setPreco(110000);
        duplicado.setAtivo(true);
        duplicado.setPlaca("ABC1234"); // mesma placa

        assertThrows(RuntimeException.class, () -> veiculoService.save(duplicado),
                "Deveria lançar exceção por placa duplicada");
    }

    @Test
    @Transactional
    void testConstraintPlacaUnica() {
        Veiculo v1 = new Veiculo();
        v1.setPlaca("XXX0001");
        v1.setMarca("Chevrolet");
        v1.setAno(2023);
        v1.setPreco(95000);
        veiculoRepository.persist(v1);

        Veiculo v2 = new Veiculo();
        v2.setPlaca("XXX0001"); // mesma placa

        assertThrows(Exception.class, () -> veiculoRepository.persist(v2),
                "Deveria lançar exceção de constraint UNIQUE");
    }
}