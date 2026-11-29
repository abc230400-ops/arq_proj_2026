package com.trokr.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Map;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.CreationTimestamp;

/**
 * Um item ou habilidade oferecido por um usuário para troca.
 *
 * Mantido como uma entidade genérica de propósito: nesta fase do curso, um
 * Item ainda não distingue entre produto físico, serviço ou aula — essa
 * especialização (e o padrão de projeto que vai resolvê-la) chega em aula
 * futura. Também não existe ainda o conceito de "Proposta de Troca" ligando
 * dois itens: cada Item apenas existe e pertence a um usuário por enquanto.
 */

@Entity
@Table(name = "item")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "categoria", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public abstract class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String tipo;

    @Column(nullable = false)
    private String descricao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuarioProprietario;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    public abstract CategoriaItem getCategoria();

    public abstract Map<String, Object> getDetalhes();

    public void copiarDe(Item outro) {
        this.nome = outro.getNome();
        this.tipo = outro.getTipo();
        this.descricao = outro.getDescricao();
        this.usuarioProprietario = outro.getUsuarioProprietario();
    }
}