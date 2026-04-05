package br.com.dimdim.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "TB_TRANSACAO")
public class Transacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_TRANSACAO")
    private Long id;

    @NotNull
    @Positive
    @Column(name = "VL_TRANSACAO", nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    @NotBlank
    @Column(name = "DS_DESCRICAO", nullable = false, length = 200)
    private String descricao;

    @NotBlank
    @Column(name = "TP_TRANSACAO", nullable = false, length = 20)
    private String tipo; // PIX, TED, DOC, BOLETO

    @Column(name = "ST_TRANSACAO", length = 20)
    private String status; // PENDENTE, CONCLUIDA, CANCELADA

    @Column(name = "DT_TRANSACAO")
    private LocalDateTime dataTransacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_CLIENTE", nullable = false)
    private Cliente cliente;

    @PrePersist
    public void prePersist() {
        this.dataTransacao = LocalDateTime.now();
        if (this.status == null) this.status = "PENDENTE";
    }

    public Transacao() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getDataTransacao() { return dataTransacao; }
    public void setDataTransacao(LocalDateTime dataTransacao) { this.dataTransacao = dataTransacao; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
}
