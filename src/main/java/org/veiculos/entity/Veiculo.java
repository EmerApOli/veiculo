package org.veiculos.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Entity
@Table(name = "veiculo", uniqueConstraints = {
        @UniqueConstraint(columnNames = "placa")
})
public class Veiculo {


        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        private String marca;
        private String cor;
         private int ano;
        private double preco;
        private boolean ativo = true; // Soft delete
        private  String placa;

    }




