package br.edu.ifsp.cadernodigital;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes automatizados de arquitetura do Monólito após a extração da Fase 5:
 * 1) Confirma que o módulo {@code publicacao} foi completamente removido do monólito;
 * 2) Mantém o isolamento estrito entre os módulos remanescentes;
 * 3) Garante que a Camada Anticorrupção ({@code interacao.infrastructure.acl}) não vaza
 *    tipos externos nem clientes HTTP para {@code InteracaoService} ou demais camadas;
 * 4) Proíbe relacionamentos JPA entre módulos e exposição de {@code @Entity} nos Controllers.
 */
class FronteirasArquiteturaTest {

    private static final String BASE = "br.edu.ifsp.cadernodigital";
    private static final List<String> MODULOS_REMANESCENTES = List.of(
            "acesso", "privacidade", "interacao", "moderacao", "gamificacao"
    );

    private static JavaClasses classes;

    @BeforeAll
    static void importarClasses() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(BASE);
    }

    @Test
    @DisplayName("1. O módulo publicacao foi completamente extraído e removido do monólito")
    void moduloPublicacaoNaoDeveExistirNoMonolito() {
        boolean existeClassePublicacao = classes.stream()
                .anyMatch(c -> c.getPackageName().startsWith(BASE + ".publicacao"));
        assertThat(existeClassePublicacao)
                .as("Nenhuma classe deve restar em %s.publicacao após a extração para publicacao-service", BASE)
                .isFalse();
    }

    @Test
    @DisplayName("2. Nenhum módulo remanescente pode importar pacotes internos de outro módulo")
    void nenhumModuloPodeAcessarInternosDeOutroModulo() {
        for (String origem : MODULOS_REMANESCENTES) {
            for (String destino : MODULOS_REMANESCENTES) {
                if (origem.equals(destino)) {
                    continue;
                }
                noClasses()
                        .that().resideInAPackage(BASE + "." + origem + "..")
                        .should().dependOnClassesThat()
                        .resideInAPackage(BASE + "." + destino + "..")
                        .allowEmptyShould(true)
                        .check(classes);
            }
        }
    }

    @Test
    @DisplayName("3. O pacote shared não pode depender de nenhum módulo de negócio")
    void sharedNaoPodeDependerDeModulos() {
        String[] pacotesModulos = MODULOS_REMANESCENTES.stream()
                .map(m -> BASE + "." + m + "..")
                .toArray(String[]::new);

        noClasses()
                .that().resideInAPackage(BASE + ".shared..")
                .should().dependOnClassesThat().resideInAnyPackage(pacotesModulos)
                .check(classes);
    }

    @Test
    @DisplayName("4. Isolamento da ACL: InteracaoService, Controller e Port não conhecem DTO externo nem RestClient")
    void aclDeveIsolarContratoExternoEClienteHttp() {
        noClasses()
                .that().resideInAnyPackage(
                        BASE + ".interacao.service..",
                        BASE + ".interacao.controller..",
                        BASE + ".interacao.port..",
                        BASE + ".interacao.entity..",
                        BASE + ".interacao.repository..",
                        BASE + ".interacao.dto.."
                )
                .should().dependOnClassesThat().resideInAnyPackage(
                        BASE + ".interacao.infrastructure.acl..",
                        "org.springframework.web.client.."
                )
                .because("A ACL deve proteger o domínio do monólito de detalhes HTTP e do contrato JSON do microsserviço")
                .check(classes);
    }

    @Test
    @DisplayName("5. Proibido relacionamento JPA entre entidades de módulos diferentes")
    void proibidoRelacionamentoJpaEntreModulosDiferentes() {
        for (JavaClass clazz : classes) {
            if (!clazz.isAnnotatedWith(Entity.class)) {
                continue;
            }
            Optional<String> moduloOrigem = descobrirModulo(clazz.getPackageName());
            assertThat(moduloOrigem).isPresent();

            for (JavaField field : clazz.getAllFields()) {
                for (JavaClass tipoReferenciado : field.getType().getAllInvolvedRawTypes()) {
                    Optional<String> moduloDestino = descobrirModulo(tipoReferenciado.getPackageName());
                    if (moduloDestino.isPresent()) {
                        assertThat(moduloDestino.get()).isEqualTo(moduloOrigem.get());
                    }
                }
            }
        }
    }

    @Test
    @DisplayName("6. Controllers REST nunca expõem Entidades JPA diretamente")
    void controllersNaoExpoemEntidadesJpa() {
        for (JavaClass clazz : classes) {
            if (!clazz.isAnnotatedWith(RestController.class)) {
                continue;
            }
            for (JavaMethod metodo : clazz.getMethods()) {
                for (JavaClass tipoRetorno : metodo.getReturnType().getAllInvolvedRawTypes()) {
                    assertThat(tipoRetorno.isAnnotatedWith(Entity.class)).isFalse();
                }
            }
        }
    }

    private static Optional<String> descobrirModulo(String packageName) {
        if (!packageName.startsWith(BASE + ".")) {
            return Optional.empty();
        }
        String resto = packageName.substring((BASE + ".").length());
        int ponto = resto.indexOf('.');
        String primeiroNivel = ponto < 0 ? resto : resto.substring(0, ponto);
        return MODULOS_REMANESCENTES.contains(primeiroNivel) ? Optional.of(primeiroNivel) : Optional.empty();
    }
}
