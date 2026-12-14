package br.edu.ifsp.cadernodigital.publicacao.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

/** Entidade JPA de anexo. Relacionamento JPA permitido: ambas as entidades pertencem ao módulo publicacao. */
@Entity
@Table(name = "publicacao_anexos")
public class AnexoJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "publicacao_id", nullable = false)
    private PublicacaoJpaEntity publicacao;

    @Column(name = "autor_id", nullable = false)
    private UUID autorId;

    @Column(name = "nome_arquivo", nullable = false, length = 255)
    private String nomeArquivo;

    @Column(name = "extensao", nullable = false, length = 10)
    private String extensao;

    @Column(name = "tamanho_mb", nullable = false)
    private double tamanhoMb;

    @Column(name = "anexado_em", nullable = false)
    private LocalDateTime anexadoEm;

    protected AnexoJpaEntity() {
        // exigido pelo JPA
    }

    public AnexoJpaEntity(UUID id, UUID autorId, String nomeArquivo, String extensao,
                          double tamanhoMb, LocalDateTime anexadoEm) {
        this.id = id;
        this.autorId = autorId;
        this.nomeArquivo = nomeArquivo;
        this.extensao = extensao;
        this.tamanhoMb = tamanhoMb;
        this.anexadoEm = anexadoEm;
    }

    void setPublicacao(PublicacaoJpaEntity publicacao) { this.publicacao = publicacao; }

    public UUID getId() { return id; }
    public PublicacaoJpaEntity getPublicacao() { return publicacao; }
    public UUID getAutorId() { return autorId; }
    public String getNomeArquivo() { return nomeArquivo; }
    public String getExtensao() { return extensao; }
    public double getTamanhoMb() { return tamanhoMb; }
    public LocalDateTime getAnexadoEm() { return anexadoEm; }
}
