package br.edu.ifsp.cadernodigital.publicacao.infrastructure.persistence;

import br.edu.ifsp.cadernodigital.publicacao.domain.model.StatusPublicacao;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.TipoMidia;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entidade JPA (modelo de persistência), SEPARADA da entidade de domínio {@code Publicacao}.
 *
 * <p>Referências a outros contextos (autor, disciplina, professor, turma) são apenas colunas UUID:
 * não há relacionamento JPA com entidades de outros módulos. O único relacionamento JPA
 * ({@code anexos}) é interno ao próprio módulo.</p>
 */
@Entity
@Table(name = "publicacoes", indexes = {
        @Index(name = "idx_publicacoes_disciplina", columnList = "disciplina_id"),
        @Index(name = "idx_publicacoes_professor", columnList = "professor_id"),
        @Index(name = "idx_publicacoes_turma", columnList = "turma_id"),
        @Index(name = "idx_publicacoes_status", columnList = "status")
})
public class PublicacaoJpaEntity {

    @Id
    private UUID id;

    @Column(name = "autor_id", nullable = false)
    private UUID autorId;

    @Column(name = "disciplina_id", nullable = false)
    private UUID disciplinaId;

    @Column(name = "professor_id", nullable = false)
    private UUID professorId;

    @Column(name = "turma_id", nullable = false)
    private UUID turmaId;

    @Column(name = "data_aula", nullable = false)
    private LocalDate dataAula;

    @Column(name = "horario_aula", nullable = false)
    private LocalTime horarioAula;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_midia", nullable = false, length = 10)
    private TipoMidia tipoMidia;

    @Column(name = "proporcao", nullable = false, length = 10)
    private String proporcao;

    @Column(name = "tamanho_mb", nullable = false)
    private double tamanhoMb;

    @Column(name = "duracao_segundos")
    private Integer duracaoSegundos;

    @Column(name = "legenda", nullable = false, length = 2200)
    private String legenda;

    @Column(name = "texto_alternativo", nullable = false, length = 500)
    private String textoAlternativo;

    @Column(name = "url_midia", length = 500)
    private String urlMidia;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusPublicacao status;

    @Column(name = "justificativa_recusa", length = 1000)
    private String justificativaRecusa;

    @Column(name = "nota_professor", length = 1000)
    private String notaProfessor;

    @Column(name = "data_revisao_legenda")
    private LocalDateTime dataRevisaoLegenda;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @OneToMany(mappedBy = "publicacao", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("anexadoEm ASC")
    private List<AnexoJpaEntity> anexos = new ArrayList<>();

    protected PublicacaoJpaEntity() {
        // exigido pelo JPA
    }

    public PublicacaoJpaEntity(UUID id) {
        this.id = id;
    }

    public void adicionarAnexo(AnexoJpaEntity anexo) {
        anexo.setPublicacao(this);
        anexos.add(anexo);
    }

    public UUID getId() { return id; }
    public UUID getAutorId() { return autorId; }
    public void setAutorId(UUID autorId) { this.autorId = autorId; }
    public UUID getDisciplinaId() { return disciplinaId; }
    public void setDisciplinaId(UUID disciplinaId) { this.disciplinaId = disciplinaId; }
    public UUID getProfessorId() { return professorId; }
    public void setProfessorId(UUID professorId) { this.professorId = professorId; }
    public UUID getTurmaId() { return turmaId; }
    public void setTurmaId(UUID turmaId) { this.turmaId = turmaId; }
    public LocalDate getDataAula() { return dataAula; }
    public void setDataAula(LocalDate dataAula) { this.dataAula = dataAula; }
    public LocalTime getHorarioAula() { return horarioAula; }
    public void setHorarioAula(LocalTime horarioAula) { this.horarioAula = horarioAula; }
    public TipoMidia getTipoMidia() { return tipoMidia; }
    public void setTipoMidia(TipoMidia tipoMidia) { this.tipoMidia = tipoMidia; }
    public String getProporcao() { return proporcao; }
    public void setProporcao(String proporcao) { this.proporcao = proporcao; }
    public double getTamanhoMb() { return tamanhoMb; }
    public void setTamanhoMb(double tamanhoMb) { this.tamanhoMb = tamanhoMb; }
    public Integer getDuracaoSegundos() { return duracaoSegundos; }
    public void setDuracaoSegundos(Integer duracaoSegundos) { this.duracaoSegundos = duracaoSegundos; }
    public String getLegenda() { return legenda; }
    public void setLegenda(String legenda) { this.legenda = legenda; }
    public String getTextoAlternativo() { return textoAlternativo; }
    public void setTextoAlternativo(String textoAlternativo) { this.textoAlternativo = textoAlternativo; }
    public String getUrlMidia() { return urlMidia; }
    public void setUrlMidia(String urlMidia) { this.urlMidia = urlMidia; }
    public StatusPublicacao getStatus() { return status; }
    public void setStatus(StatusPublicacao status) { this.status = status; }
    public String getJustificativaRecusa() { return justificativaRecusa; }
    public void setJustificativaRecusa(String justificativaRecusa) { this.justificativaRecusa = justificativaRecusa; }
    public String getNotaProfessor() { return notaProfessor; }
    public void setNotaProfessor(String notaProfessor) { this.notaProfessor = notaProfessor; }
    public LocalDateTime getDataRevisaoLegenda() { return dataRevisaoLegenda; }
    public void setDataRevisaoLegenda(LocalDateTime dataRevisaoLegenda) { this.dataRevisaoLegenda = dataRevisaoLegenda; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
    public List<AnexoJpaEntity> getAnexos() { return anexos; }
}
