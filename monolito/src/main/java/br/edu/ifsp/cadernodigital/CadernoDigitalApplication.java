package br.edu.ifsp.cadernodigital;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Caderno Digital Colaborativo - Monólito Modular.
 *
 * <p>Cada pacote de primeiro nível corresponde a um Bounded Context:
 * acesso, privacidade, publicacao, interacao, moderacao e gamificacao.
 * O pacote {@code shared} contém apenas infraestrutura técnica transversal
 * (tratamento de erros, configuração) e NÃO depende de nenhum módulo.</p>
 */
@SpringBootApplication
public class CadernoDigitalApplication {

    public static void main(String[] args) {
        SpringApplication.run(CadernoDigitalApplication.class, args);
    }
}
