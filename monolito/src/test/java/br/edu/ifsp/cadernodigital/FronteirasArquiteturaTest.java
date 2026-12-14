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
 * Testes automatizados de arquitetura (ArchUnit) garantindo:
 * 1) Fronteiras estritas entre os Bounded Contexts do Monólito Modular;
 * 2) Regra de Dependência da Clean Architecture dentro do módulo {@code publicacao};
 * 3) Ausência de relacionamentos JPA entre módulos distintos;
 * 4) Não exposição de entidades JPA diretamente nos Controllers REST.
 */
class FronteirasArquiteturaTest {

    private static final String BASE = "br.edu.ifsp.cadernodigital";
    private static final List<String> MODULOS = List.of(
            "acesso", "privacidade", "publicacao", "interacao", "moderacao", "gamificacao"
    );

    private static JavaClasses classes;

    @BeforeAll
    static void importarClasses() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(BASE);
    }

    @Test
    @DisplayName("1. Nenhum módulo pode importar pacotes internos de outro módulo (apenas ..api.. é visível)")
    void nenhumModuloPodeAcessarInternosDeOutroModulo() {
        for (String origem : MODULOS) {
            for (String destino : MODULOS) {
                if (origem.equals(destino)) {
                    continue;
                }
                noClasses()
                        .that().resideInAPackage(BASE + "." + origem + "..")
                        .should().dependOnClassesThat()
                        .resideInAnyPackage(
                                BASE + "." + destino + ".domain..",
                                BASE + "." + destino + ".application..",
                                BASE + "." + destino + ".infrastructure..",
                                BASE + "." + destino + ".controller..",
                                BASE + "." + destino + ".service..",
                                BASE + "." + destino + ".repository..",
                                BASE + "." + destino + ".entity..",
                                BASE + "." + destino + ".dto..",
                                BASE + "." + destino + ".exception.."
                        )
                        .allowEmptyShould(true)
                        .because("O módulo '" + origem + "' só pode conversar com '" + destino
                                + "' por sua interface pública (.." + destino + ".api..)")
                        .check(classes);
            }
        }
    }

    @Test
    @DisplayName("2. O pacote shared não pode depender de nenhum módulo de negócio")
    void sharedNaoPodeDependerDeModulos() {
        String[] pacotesModulos = MODULOS.stream()
                .map(m -> BASE + "." + m + "..")
                .toArray(String[]::new);

        noClasses()
                .that().resideInAPackage(BASE + ".shared..")
                .should().dependOnClassesThat().resideInAnyPackage(pacotesModulos)
                .because("O kernel técnico shared não deve acoplar módulos de domínio entre si")
                .check(classes);
    }

    @Test
    @DisplayName("3. Clean Architecture em publicacao: domain é puro (sem Spring, sem JPA, sem camadas externas)")
    void publicacaoDomainDeveSerPuro() {
        noClasses()
                .that().resideInAPackage(BASE + ".publicacao.domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        BASE + ".publicacao.application..",
                        BASE + ".publicacao.infrastructure..",
                        BASE + ".publicacao.api..",
                        "org.springframework..",
                        "jakarta.persistence.."
                )
                .because("O domínio de publicacao deve ser Java puro, livre de frameworks e camadas externas")
                .check(classes);
    }

    @Test
    @DisplayName("4. Clean Architecture em publicacao: application depende apenas de domain (sem Spring/JPA/infrastructure)")
    void publicacaoApplicationNaoDependeDeInfraNemFrameworks() {
        noClasses()
                .that().resideInAPackage(BASE + ".publicacao.application..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        BASE + ".publicacao.infrastructure..",
                        "org.springframework..",
                        "jakarta.persistence.."
                )
                .because("Use cases de publicacao devem orquestrar o domínio sem acoplamento a frameworks ou adaptadores")
                .check(classes);
    }

    @Test
    @DisplayName("5. A porta pública publicacao.api não vaza tipos internos nem anotações de persistência")
    void publicacaoApiNaoVazaTiposInternos() {
        noClasses()
                .that().resideInAPackage(BASE + ".publicacao.api..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        BASE + ".publicacao.domain..",
                        BASE + ".publicacao.application..",
                        BASE + ".publicacao.infrastructure..",
                        "jakarta.persistence.."
                )
                .because("O contrato público (PublicacaoPort + DTOs) precisa permanecer estável após a extração para HTTP")
                .check(classes);
    }

    @Test
    @DisplayName("6. Proibido relacionamento JPA entre entidades de módulos diferentes")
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
                        assertThat(moduloDestino.get())
                                .as("Entidade JPA %s não pode referenciar tipos do módulo %s (%s)",
                                        clazz.getSimpleName(), moduloDestino.get(), tipoReferenciado.getName())
                                .isEqualTo(moduloOrigem.get());
                    }
                }
            }
        }
    }

    @Test
    @DisplayName("7. Controllers REST nunca expõem Entidades JPA diretamente na assinatura")
    void controllersNaoExpoemEntidadesJpa() {
        for (JavaClass clazz : classes) {
            if (!clazz.isAnnotatedWith(RestController.class)) {
                continue;
            }
            for (JavaMethod metodo : clazz.getMethods()) {
                for (JavaClass tipoRetorno : metodo.getReturnType().getAllInvolvedRawTypes()) {
                    assertThat(tipoRetorno.isAnnotatedWith(Entity.class))
                            .as("Controller %s.%s não pode retornar @Entity (%s)",
                                    clazz.getSimpleName(), metodo.getName(), tipoRetorno.getSimpleName())
                            .isFalse();
                }
                metodo.getParameterTypes().forEach(param -> {
                    for (JavaClass tipoParam : param.getAllInvolvedRawTypes()) {
                        assertThat(tipoParam.isAnnotatedWith(Entity.class))
                                .as("Controller %s.%s não pode receber @Entity (%s)",
                                        clazz.getSimpleName(), metodo.getName(), tipoParam.getSimpleName())
                                .isFalse();
                    }
                });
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
        return MODULOS.contains(primeiroNivel) ? Optional.of(primeiroNivel) : Optional.empty();
    }
}
