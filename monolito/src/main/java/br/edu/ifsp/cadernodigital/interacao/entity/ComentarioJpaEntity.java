package br.edu.ifsp.cadernodigital.interacao.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade JPA de comentário público vinculado a uma publicação pedagógica (HS11 — sem chat privado).
 *
 * <p>Referencia {@code publicacaoId} e {@code autorId} EXCLUSIVAMENTE por UUID —
 * sem nenhum relacionamento JPA com entidades de outros módulos.</p>
 */
@Entity
@Table(
        name = "comentarios",
        indexes = @Index(name = "idx_comentarios_publicacao", columnList = "publicacao_id")
)
public class ComentarioJpaEntity {

    @Id
    private UUID id;

    @Column(name = "publicacao_id", nullable = false)
    private UUID publicacaoId;

    @Column(name = "autor_id", nullable = false)
    private UUID autorId;

    @Column(name = "comentario_pai_id")
    private UUID comentarioPaiId;

    @Column(name = "conteudo", nullable = false, length = 2000)
    private String conteudo;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    protected ComentarioJpaEntity() {
        // exigido pelo JPA
    }

    public ComentarioJpaEntity(UUID id, UUID publicacaoId, UUID autorId,
                               UUID comentarioPaiId, String conteudo, LocalDateTime criadoEm) {
        this.id = id;
        this.publicacaoId = publicacaoId;
        this.autorId = autorId;
        this.comentarioPaiId = comentarioPaiId;
        this.conteudo = conteudo;
        this.criadoEm = criadoEm;
    }

    public UUID getId() { return id; }
    public UUID getPublicacaoId() { return publicacaoId; }
    public UUID getAutorId() { return autorId; }
    public UUID getComentarioPaiId() { return comentarioPaiId; }
    public String getConteudo() { return conteudo; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
