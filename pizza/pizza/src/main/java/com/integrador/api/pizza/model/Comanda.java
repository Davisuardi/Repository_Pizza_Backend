package com.integrador.api.pizza.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "comandas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Comanda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_comanda", nullable = false, unique = true)
    private Integer numero;

    @Column(name = "data_hora_abertura", nullable = false)
    private LocalDateTime dataHoraAbertura;

    @Column(name = "data_hora_fechamento")
    private LocalDateTime dataHoraFechamento;

    @Column(name = "status_comanda", nullable = false, length = 50)
    private String status;

    @Column(name = "total_comanda", nullable = false)
    private Double total;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
    @JsonIgnore
    @OneToMany(mappedBy = "comanda", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemComanda> itens;

    // Construtor sem ID, se preferir usar no service ao invés de setters
    public Comanda(Integer numero, LocalDateTime dataHoraAbertura, String status, Double total, Usuario usuario) {
        this.numero = numero;
        this.dataHoraAbertura = dataHoraAbertura;
        this.status = status;
        this.total = total;
        this.usuario = usuario;
    }
}