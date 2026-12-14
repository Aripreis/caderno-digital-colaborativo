package br.edu.ifsp.cadernodigital.publicacao.application.usecase;

import br.edu.ifsp.cadernodigital.publicacao.application.command.AnexarArquivoCommand;
import br.edu.ifsp.cadernodigital.publicacao.domain.exception.PublicacaoNaoEncontradaException;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.Anexo;
import br.edu.ifsp.cadernodigital.publicacao.domain.model.Publicacao;
import br.edu.ifsp.cadernodigital.publicacao.domain.repository.PublicacaoRepository;

import java.time.Clock;
import java.time.LocalDateTime;

/** Caso de uso: anexar arquivo complementar a uma publicação (US-ALU-02). */
public class AnexarArquivoUseCase {

    private final PublicacaoRepository repository;
    private final Clock clock;

    public AnexarArquivoUseCase(PublicacaoRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public Anexo executar(AnexarArquivoCommand comando) {
        Publicacao publicacao = repository.buscarPorId(comando.publicacaoId())
                .orElseThrow(() -> new PublicacaoNaoEncontradaException(comando.publicacaoId()));
        Anexo anexo = publicacao.anexarArquivo(comando.autorId(), comando.nomeArquivo(),
                comando.tamanhoMb(), LocalDateTime.now(clock));
        repository.salvar(publicacao);
        return anexo;
    }
}
