package br.edu.ifsp.cadernodigital.interacao.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade JPA de avaliação de clareza/qualidade (1 a 5 estrelas).
 *
 * <p>Referencia {@code publicacaoId} e {@code avaliadorId} EXCLUSIVAMENTE por UUID —
 * sem nenhum relacionamento JPA (@ManyToOne) com entidades de outros módulos.</p>
 */
@Entity
@Table(
        name = "avaliacoes",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_avaliacoes_publicacao_avaliador",
                columnNames = {"publicacao_id", "avaliador_id"}
        ),
        indexes = @Index(name = "idx_avaliacoes_publicacao", columnList = "publicacao_id")
)
public class AvaliacaoJpaEntity {

    @Id
    private UUID id;

    @Column(name = "publicacao_id", nullable = false)
    private UUID publicacaoId;

    @Column(name = "avaliador_id", nullable = false)
    private UUID avaliadorId;

    @Column(name = "estrelas", nullable = false)
    private int estrelas;

    @Column(name = "observacao", length = 500)
    private String observacao;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    protected AvaliacaoJpaEntity() {
        // exigido pelo JPA
    }

    public AvaliacaoJpaEntity(UUID id, UUID publicacaoId, UUID avaliadorId,
                              int estrelas, String observacao, LocalDateTime criadoEm) {
        this.id = id;
        this.publicacaoId = publicacaoId;
        this.avaliadorId = avaliadorId;
        this.estrelas = estrelas;
        this.observacao = observacao;
        this.criadoEm = criadoEm;
    }

    public UUID getId() { return id; }
    public UUID getPublicacaoId() { return publicacaoId; }
    public UUID getAvaliadorId() { return avaliadorId; }
    public int getEstrelas() { return estrelas; }
    public String getObservacao() { return observacao; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
