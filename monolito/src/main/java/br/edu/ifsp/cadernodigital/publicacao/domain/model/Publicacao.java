package br.edu.ifsp.cadernodigital.publicacao.domain.model;

import br.edu.ifsp.cadernodigital.publicacao.domain.exception.DadosPublicacaoInvalidosException;
import br.edu.ifsp.cadernodigital.publicacao.domain.exception.PublicacaoProibidaException;
import br.edu.ifsp.cadernodigital.publicacao.domain.exception.RegraPublicacaoException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Raiz de agregado do contexto "Publicação e Acervo Pedagógico".
 *
 * <p>Entidade de domínio PURA: não conhece JPA, Spring nem HTTP. Todas as invariantes
 * de negócio (formato 4:5, limite de 60s, limite de 50 MB, política docente, fluxo de
 * aprovação e Nota do Professor) são garantidas aqui e podem ser testadas sem banco.</p>
 */
public class Publicacao {

    public static final String PROPORCAO_EXIGIDA = "4:5";
    public static final int DURACAO_MAXIMA_VIDEO_SEGUNDOS = 60;
    public static final double TAMANHO_MAXIMO_MB = 50.0;

    private final UUID id;
    private final UUID autorId;
    private final UUID disciplinaId;
    private final UUID professorId;
    private final UUID turmaId;
    private final java.time.LocalDate dataAula;
    private final java.time.LocalTime horarioAula;
    private final TipoMidia tipoMidia;
    private final String proporcao;
    private final double tamanhoMb;
    private final Integer duracaoSegundos;
    private String legenda;
    private final String textoAlternativo;
    private final String urlMidia;
    private StatusPublicacao status;
    private String justificativaRecusa;
    private String notaProfessor;
    private LocalDateTime dataRevisaoLegenda;
    private final LocalDateTime criadoEm;
    private final List<Anexo> anexos;

    private Publicacao(UUID id, DadosPublicacao d, StatusPublicacao status, String justificativaRecusa,
                       String notaProfessor, LocalDateTime dataRevisaoLegenda, LocalDateTime criadoEm,
                       List<Anexo> anexos) {
        this.id = Objects.requireNonNull(id);
        this.autorId = d.autorId();
        this.disciplinaId = d.disciplinaId();
        this.professorId = d.professorId();
        this.turmaId = d.turmaId();
        this.dataAula = d.dataAula();
        this.horarioAula = d.horarioAula();
        this.tipoMidia = d.tipoMidia();
        this.proporcao = d.proporcao();
        this.tamanhoMb = d.tamanhoMb();
        this.duracaoSegundos = d.duracaoSegundos();
        this.legenda = d.legenda();
        this.textoAlternativo = d.textoAlternativo();
        this.urlMidia = d.urlMidia();
        this.status = Objects.requireNonNull(status);
        this.justificativaRecusa = justificativaRecusa;
        this.notaProfessor = notaProfessor;
        this.dataRevisaoLegenda = dataRevisaoLegenda;
        this.criadoEm = criadoEm;
        this.anexos = new ArrayList<>(anexos == null ? List.of() : anexos);
    }

    // ------------------------------------------------------------------ fábricas

    /**
     * Cria uma nova publicação aplicando todas as regras de envio (US-ALU-01, US-PRO-01, US-PRO-02, HS12).
     *
     * @param permitidaPeloProfessor política docente de privacidade (false = proibido fotografar/filmar)
     * @param exigeAprovacaoPrevia   se o professor exige aprovação prévia para vídeos
     */
    public static Publicacao criar(DadosPublicacao dados, boolean permitidaPeloProfessor,
                                   boolean exigeAprovacaoPrevia, LocalDateTime agora) {
        validarCamposObrigatorios(dados);

        if (!permitidaPeloProfessor) {
            throw new PublicacaoProibidaException(
                    "O professor responsável não permite fotos/vídeos desta aula. "
                            + "Envio bloqueado pela política de privacidade docente.");
        }
        validarProporcao(dados.proporcao());
        validarTamanho(dados.tamanhoMb());
        Integer duracao = validarDuracao(dados.tipoMidia(), dados.duracaoSegundos());

        StatusPublicacao statusInicial = (dados.tipoMidia() == TipoMidia.VIDEO && exigeAprovacaoPrevia)
                ? StatusPublicacao.PENDENTE_APROVACAO
                : StatusPublicacao.APROVADA;

        return new Publicacao(UUID.randomUUID(), dados.normalizados(duracao), statusInicial,
                null, null, null, agora, List.of());
    }

    /** Reconstrói um agregado já persistido (usado pelos adaptadores de persistência). */
    public static Publicacao restaurar(UUID id, DadosPublicacao dados, StatusPublicacao status,
                                       String justificativaRecusa, String notaProfessor,
                                       LocalDateTime dataRevisaoLegenda, LocalDateTime criadoEm,
                                       List<Anexo> anexos) {
        return new Publicacao(id, dados, status, justificativaRecusa, notaProfessor,
                dataRevisaoLegenda, criadoEm, anexos);
    }

    // ------------------------------------------------------------------ comportamentos

    /** Anexa um arquivo complementar (US-ALU-02). */
    public Anexo anexarArquivo(UUID autorAnexoId, String nomeArquivo, double tamanhoArquivoMb, LocalDateTime agora) {
        if (status == StatusPublicacao.RECUSADA || status == StatusPublicacao.OCULTA) {
            throw new RegraPublicacaoException("Não é possível anexar arquivos a uma publicação com status " + status + ".");
        }
        Anexo anexo = Anexo.novo(autorAnexoId, nomeArquivo, tamanhoArquivoMb, agora);
        anexos.add(anexo);
        return anexo;
    }

    /** Professor responsável aprova vídeo pendente (US-PRO-02). */
    public void aprovar(UUID professorSolicitanteId) {
        verificarProfessorResponsavel(professorSolicitanteId, "aprovar");
        verificarPendente();
        this.status = StatusPublicacao.APROVADA;
        this.justificativaRecusa = null;
    }

    /** Professor responsável recusa vídeo pendente; justificativa obrigatória (US-PRO-02). */
    public void recusar(UUID professorSolicitanteId, String justificativa) {
        verificarProfessorResponsavel(professorSolicitanteId, "recusar");
        verificarPendente();
        if (justificativa == null || justificativa.isBlank()) {
            throw new RegraPublicacaoException("A justificativa é obrigatória para recusar uma publicação.");
        }
        this.status = StatusPublicacao.RECUSADA;
        this.justificativaRecusa = justificativa.trim();
    }

    /** Insere "Nota do Professor" e/ou revisa a legenda sem apagar a postagem (US-PRO-03). */
    public void registrarNotaProfessor(UUID professorSolicitanteId, String nota, String novaLegenda, LocalDateTime agora) {
        verificarProfessorResponsavel(professorSolicitanteId, "inserir Nota do Professor ou editar a legenda de");
        boolean temNota = nota != null && !nota.isBlank();
        boolean temLegenda = novaLegenda != null && !novaLegenda.isBlank();
        if (!temNota && !temLegenda) {
            throw new RegraPublicacaoException("Informe ao menos 'notaProfessor' ou 'legenda'.");
        }
        if (status == StatusPublicacao.RECUSADA) {
            throw new RegraPublicacaoException("Não é possível revisar uma publicação recusada.");
        }
        if (temNota) {
            this.notaProfessor = nota.trim();
        }
        if (temLegenda) {
            this.legenda = novaLegenda.trim();
            this.dataRevisaoLegenda = agora;
        }
    }

    public boolean estaAprovada() {
        return status == StatusPublicacao.APROVADA;
    }

    // ------------------------------------------------------------------ validações

    private static void validarCamposObrigatorios(DadosPublicacao d) {
        if (d == null) throw new DadosPublicacaoInvalidosException("Dados da publicação são obrigatórios.");
        exigir(d.autorId(), "autorId");
        exigir(d.disciplinaId(), "disciplinaId");
        exigir(d.professorId(), "professorId");
        exigir(d.turmaId(), "turmaId");
        exigir(d.dataAula(), "dataAula");
        exigir(d.horarioAula(), "horarioAula");
        exigir(d.tipoMidia(), "tipoMidia");
        exigirTexto(d.proporcao(), "proporcao");
        exigirTexto(d.legenda(), "legenda");
        exigirTexto(d.textoAlternativo(), "textoAlternativo");
    }

    private static void validarProporcao(String proporcao) {
        if (!PROPORCAO_EXIGIDA.equals(proporcao.trim())) {
            throw new RegraPublicacaoException("Proporção '" + proporcao + "' inválida. "
                    + "Somente fotos e vídeos no formato vertical 4:5 são aceitos.");
        }
    }

    private static void validarTamanho(double tamanhoMb) {
        if (tamanhoMb <= 0) {
            throw new RegraPublicacaoException("tamanhoMb deve ser maior que zero.");
        }
        if (tamanhoMb > TAMANHO_MAXIMO_MB) {
            throw new RegraPublicacaoException("Arquivo de " + tamanhoMb + " MB excede o limite máximo de "
                    + TAMANHO_MAXIMO_MB + " MB.");
        }
    }

    private static Integer validarDuracao(TipoMidia tipo, Integer duracaoSegundos) {
        if (tipo != TipoMidia.VIDEO) {
            return null; // duração não se aplica a fotos
        }
        if (duracaoSegundos == null) {
            throw new RegraPublicacaoException("duracaoSegundos é obrigatório para vídeos.");
        }
        if (duracaoSegundos <= 0) {
            throw new RegraPublicacaoException("duracaoSegundos deve ser maior que zero.");
        }
        if (duracaoSegundos > DURACAO_MAXIMA_VIDEO_SEGUNDOS) {
            throw new RegraPublicacaoException("Vídeo com " + duracaoSegundos + "s excede o limite de "
                    + DURACAO_MAXIMA_VIDEO_SEGUNDOS + " segundos.");
        }
        return duracaoSegundos;
    }

    private void verificarProfessorResponsavel(UUID professorSolicitanteId, String acao) {
        if (professorSolicitanteId == null || !professorSolicitanteId.equals(this.professorId)) {
            throw new PublicacaoProibidaException("Apenas o professor responsável pela aula pode " + acao + " esta publicação.");
        }
    }

    private void verificarPendente() {
        if (status != StatusPublicacao.PENDENTE_APROVACAO) {
            throw new RegraPublicacaoException("Somente publicações com status PENDENTE_APROVACAO podem ser aprovadas ou recusadas "
                    + "(status atual: " + status + ").");
        }
    }

    private static void exigir(Object valor, String campo) {
        if (valor == null) throw new DadosPublicacaoInvalidosException("Campo obrigatório ausente: " + campo + ".");
    }

    private static void exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) throw new DadosPublicacaoInvalidosException("Campo obrigatório ausente: " + campo + ".");
    }

    // ------------------------------------------------------------------ getters

    public UUID getId() { return id; }
    public UUID getAutorId() { return autorId; }
    public UUID getDisciplinaId() { return disciplinaId; }
    public UUID getProfessorId() { return professorId; }
    public UUID getTurmaId() { return turmaId; }
    public java.time.LocalDate getDataAula() { return dataAula; }
    public java.time.LocalTime getHorarioAula() { return horarioAula; }
    public TipoMidia getTipoMidia() { return tipoMidia; }
    public String getProporcao() { return proporcao; }
    public double getTamanhoMb() { return tamanhoMb; }
    public Integer getDuracaoSegundos() { return duracaoSegundos; }
    public String getLegenda() { return legenda; }
    public String getTextoAlternativo() { return textoAlternativo; }
    public String getUrlMidia() { return urlMidia; }
    public StatusPublicacao getStatus() { return status; }
    public String getJustificativaRecusa() { return justificativaRecusa; }
    public String getNotaProfessor() { return notaProfessor; }
    public LocalDateTime getDataRevisaoLegenda() { return dataRevisaoLegenda; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public List<Anexo> getAnexos() { return Collections.unmodifiableList(anexos); }
}
