package org.veiculos.repository;


import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.veiculos.entity.Veiculo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@ApplicationScoped
public class  VeiculoRepository  implements PanacheRepository<Veiculo> {

    public List<Veiculo> findByAtivoTrue() {
        return find("ativo", true).list();
    }

    public List<Veiculo> findByMarcaAndAnoAndCor(String marca, int ano, String cor) {
        return find("marca = ?1 and ano = ?2 and cor = ?3", marca, ano, cor).list();
    }

    public List<Veiculo> findByPrecoBetween(double minPreco, double maxPreco) {
        return find("preco BETWEEN ?1 AND ?2", minPreco, maxPreco).list();
    }

    public List<Veiculo> findByMarcaAnoCor(String marca, Integer ano, String cor) {
        StringBuilder query = new StringBuilder("ativo = true");
        Map<String, Object> params = new HashMap<>();

        if (marca != null && !marca.isEmpty()) {
            query.append(" and marca = :marca");
            params.put("marca", marca);
        }
        if (ano != null) {
            query.append(" and ano = :ano");
            params.put("ano", ano);
        }
        if (cor != null && !cor.isEmpty()) {
            query.append(" and cor = :cor");
            params.put("cor", cor);
        }

        return list(query.toString(), params);
    }


    public List<Veiculo> findByFaixaDePreco(Double minPreco, Double maxPreco) {
        StringBuilder query = new StringBuilder("ativo = true");
        Map<String, Object> params = new HashMap<>();

        if (minPreco != null) {
            query.append(" and preco >= :minPreco");
            params.put("minPreco", minPreco);
        }
        if (maxPreco != null) {
            query.append(" and preco <= :maxPreco");
            params.put("maxPreco", maxPreco);
        }

        return list(query.toString(), params);
    }
}