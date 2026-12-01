package com.trokr.model;

import com.trokr.model.state.Proposta.*;
import com.trokr.exception.TransicaoInvalidaException;
import com.trokr.model.state.ContraProposta.*;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "propostas")
@Getter
@Setter
public class Proposta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // parte do banco de dados

    @ManyToOne(fetch = FetchType.LAZY) // se nao tiver uma contraproposta, o campo propostaAnterior será nulo.
    @JoinColumn(name = "proposta_anterior_id") // proposta_anterior_id é o id da proposta original, quando é feito uma
                                               // contraproposta.
    private Proposta propostaAnterior;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @OneToMany(mappedBy = "propostaAnterior", cascade = CascadeType.ALL) // é um array que armazena toda as
    private List<Proposta> contrapropostas = new ArrayList<>(); // contrapropostas que foram feitas para a proposta
                                                                // original.

    @OneToMany(mappedBy = "proposta", cascade = CascadeType.ALL) // aqui guarda em um array o historico da proposta
    private List<Historico> historico = new ArrayList<>();// cada vez que ela muda de estado, é criado um novo
                                                          // historico.

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @Enumerated(EnumType.STRING) // responsavel por armazenar o status da proposta no BD
    @Column(nullable = false)
    private StatusProposta status;

    @Version
    @Setter(AccessLevel.NONE)
    @Column(nullable = false, columnDefinition = "bigint default 0")
    private Long versao;

    @Transient
    private EstadoProposta estadoAtual;

    @Transient
    private EstadoContraProposta estadoContra;

    public Proposta() {
        this.status = StatusProposta.RASCUNHO;
        this.estadoAtual = new EstadoRascunho();
    }

    public boolean isContraproposta() {
        return this.propostaAnterior != null;
    }

    @PostLoad
    public void carregarEstado() {
        if (this.status == null)
            return;

        if (isContraproposta()) {
            this.estadoContra = carregarEstadoContra();
            this.estadoAtual = null;
        } else {
            this.estadoAtual = carregarEstadoProposta();
            this.estadoContra = null;
        }
    }

    private EstadoProposta carregarEstadoProposta() {
        return switch (this.status) {
            case RASCUNHO -> new EstadoRascunho();
            case HOMOLOGACAO -> new EstadoHomologacao();
            case ATIVA -> new EstadoAtiva();
            case NEGOCIADO -> new EstadoNegociado();
            case FINALIZADO -> new EstadoFinalizado();
            case CANCELADO -> new EstadoCancelado();
            default -> throw new IllegalStateException(
                    "Status inválido para proposta original: " + status);
        };
    }

    private EstadoContraProposta carregarEstadoContra() {
        return switch (this.status) {
            case RASCUNHO_CONTRA -> new EstadoRascunhoContra();
            case EM_ANALISE -> new EstadoEmAnalise();
            case NEGOCIADO_CONTRA -> new EstadoNegociadoContra();
            case RECUSADO -> new EstadoRecusado();
            case FINALIZADO_CONTRA -> new EstadoFinalizadoContra();
            case CANCELADO_CONTRA -> new EstadoCanceladoContra();
            default -> throw new IllegalStateException(
                    "Status inválido para contraproposta: " + status);
        };
    }

    public void mudarEstadoPara(EstadoProposta novoEstado, StatusProposta novoStatus) {
        registrarHistorico(novoStatus);
        this.estadoAtual = novoEstado;
        this.status = novoStatus;
    }

    public void mudarEstadoPara(EstadoContraProposta novoEstado, StatusProposta novoStatus) {
        registrarHistorico(novoStatus);
        this.estadoContra = novoEstado;
        this.status = novoStatus;
    }

    private void registrarHistorico(StatusProposta novoStatus) {
        Historico registro = new Historico();
        registro.setProposta(this);
        registro.setStatusAnterior(this.status);
        registro.setStatusNovo(novoStatus);
        registro.registrar();
        this.historico.add(registro);
    }

    public void irParaRascunho() {
        if (isContraproposta())
            this.estadoContra.irParaRascunho(this);
        else
            this.estadoAtual.irParaRascunho(this);
    }

    public void irParaNegociado() {
        if (isContraproposta())
            this.estadoContra.irParaNegociado(this);
        else
            this.estadoAtual.irParaNegociado(this);
    }

    public void irParaFinalizado() {
        if (isContraproposta())
            this.estadoContra.irParaFinalizado(this);
        else
            this.estadoAtual.irParaFinalizado(this);
    }

    public void irParaCancelado() {
        if (isContraproposta())
            this.estadoContra.irParaCancelado(this);
        else
            this.estadoAtual.irParaCancelado(this);
    }

    public void irParaHomologacao() {
        if (isContraproposta())
            throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA",
                    "Contraproposta não passa por homologação");
        this.estadoAtual.irParaHomologacao(this);
    }

    public void irParaAtiva() {
        if (isContraproposta())
            throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA",
                    "Contraproposta não passa por ativa");
        this.estadoAtual.irParaAtiva(this);
    }

    public void irParaEmAnalise() {
        if (!isContraproposta())
            throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA",
                    "Proposta original não passa por análise");
        this.estadoContra.irParaEmAnalise(this);
    }

    public void irParaRecusado() {
        if (!isContraproposta())
            throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA",
                    "Proposta original não pode ser recusada");
        this.estadoContra.irParaRecusado(this);
    }

}
