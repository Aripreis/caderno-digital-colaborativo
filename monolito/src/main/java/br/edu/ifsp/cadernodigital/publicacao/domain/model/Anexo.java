package br.edu.ifsp.cadernodigital.publicacao.domain.model;

import br.edu.ifsp.cadernodigital.publicacao.domain.exception.DadosPublicacaoInvalidosException;
import br.edu.ifsp.cadernodigital.publicacao.domain.exception.RegraPublicacaoException;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Arquivo complementar vinculado a uma publicação (US-ALU-02).
 * Entidade de domínio pura: sem JPA, sem Spring.
 */
public final class Anexo {

    public static final Set<String> EXTENSOES_PERMITIDAS = Set.of("pdf", "docx", "txt", "png", "jpg");
    public static final Set<String> EXTENSOES_EXECUTAVEIS =
            Set.of("exe", "bat", "sh", "cmd", "com", "msi", "ps1", "vbs", "jar", "apk", "bin");

    private final UUID id;
    private final UUID autorId;
    private final String nomeArquivo;
    private final String extensao;
    private final double tamanhoMb;
    private final LocalDateTime anexadoEm;

    private Anexo(UUID id, UUID autorId, String nomeArquivo, String extensao, double tamanhoMb, LocalDateTime anexadoEm) {
        this.id = Objects.requireNonNull(id);
        this.autorId = autorId;
        this.nomeArquivo = nomeArquivo;
        this.extensao = extensao;
        this.tamanhoMb = tamanhoMb;
        this.anexadoEm = anexadoEm;
    }

    /** Cria um novo anexo aplicando as regras de formato e tamanho. */
    static Anexo novo(UUID autorId, String nomeArquivo, double tamanhoMb, LocalDateTime agora) {
        if (autorId == null) {
            throw new DadosPublicacaoInvalidosException("autorId do anexo é obrigatório.");
        }
        if (nomeArquivo == null || nomeArquivo.isBlank()) {
            throw new DadosPublicacaoInvalidosException("nomeArquivo é obrigatório.");
        }
        String nome = nomeArquivo.trim();
        if (nome.contains("/") || nome.contains("\\") || nome.contains("..")) {
            throw new RegraPublicacaoException("Nome de arquivo inválido: não pode conter caminhos ('/', '\\' ou '..').");
        }
        String extensao = extrairExtensao(nome);
        if (EXTENSOES_EXECUTAVEIS.contains(extensao)) {
            throw new RegraPublicacaoException("Arquivos executáveis não são permitidos (." + extensao
                    + "). Formatos aceitos: .pdf, .docx, .txt, .png, .jpg.");
        }
        if (!EXTENSOES_PERMITIDAS.contains(extensao)) {
            throw new RegraPublicacaoException("Extensão ." + extensao
                    + " não permitida. Formatos aceitos: .pdf, .docx, .txt, .png, .jpg.");
        }
        if (tamanhoMb <= 0) {
            throw new RegraPublicacaoException("tamanhoMb do anexo deve ser maior que zero.");
        }
        if (tamanhoMb > Publicacao.TAMANHO_MAXIMO_MB) {
            throw new RegraPublicacaoException("Anexo de " + tamanhoMb + " MB excede o limite de "
                    + Publicacao.TAMANHO_MAXIMO_MB + " MB.");
        }
        return new Anexo(UUID.randomUUID(), autorId, nome, extensao, tamanhoMb, agora);
    }

    /** Reconstrói um anexo já persistido (sem revalidar regras de criação). */
    public static Anexo restaurar(UUID id, UUID autorId, String nomeArquivo, String extensao,
                                  double tamanhoMb, LocalDateTime anexadoEm) {
        return new Anexo(id, autorId, nomeArquivo, extensao, tamanhoMb, anexadoEm);
    }

    private static String extrairExtensao(String nome) {
        int ponto = nome.lastIndexOf('.');
        if (ponto <= 0 || ponto == nome.length() - 1) {
            throw new RegraPublicacaoException("Arquivo sem extensão. Formatos aceitos: .pdf, .docx, .txt, .png, .jpg.");
        }
        return nome.substring(ponto + 1).toLowerCase(Locale.ROOT);
    }

    public UUID getId() { return id; }
    public UUID getAutorId() { return autorId; }
    public String getNomeArquivo() { return nomeArquivo; }
    public String getExtensao() { return extensao; }
    public double getTamanhoMb() { return tamanhoMb; }
    public LocalDateTime getAnexadoEm() { return anexadoEm; }
}
