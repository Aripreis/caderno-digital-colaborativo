package br.edu.ifsp.publicacao;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microsserviço autônomo do contexto "Publicação e Acervo Pedagógico" (extraído na Fase 5).
 *
 * <p>Mantém a Clean Architecture interna e o contrato REST {@code /api/publicacoes...}
 * definidos nas Fases 2 e 4, agora com processo e banco de dados independentes (porta 8081).</p>
 */
@SpringBootApplication
public class PublicacaoServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PublicacaoServiceApplication.class, args);
    }
}
