package br.edu.ifsp.publicacao;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RestController;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Garante que o microsserviço {@code publicacao-service} preserva estritamente
 * a Regra de Dependência da Clean Architecture após a extração física.
 */
class PublicacaoCleanArchitectureTest {

    private static final String BASE = "br.edu.ifsp.publicacao";
    private static JavaClasses classes;

    @BeforeAll
    static void importar() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(BASE);
    }

    @Test
    @DisplayName("1. Domain é 100% puro: não depende de application, infrastructure, Spring nem JPA")
    void domainDeveSerPuro() {
        noClasses()
                .that().resideInAPackage(BASE + ".domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        BASE + ".application..",
                        BASE + ".infrastructure..",
                        "org.springframework..",
                        "jakarta.persistence.."
                )
                .check(classes);
    }

    @Test
    @DisplayName("2. Application depende apenas do Domain: livre de infrastructure, Spring e JPA")
    void applicationNaoDependeDeInfraNemFrameworks() {
        noClasses()
                .that().resideInAPackage(BASE + ".application..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        BASE + ".infrastructure..",
                        "org.springframework..",
                        "jakarta.persistence.."
                )
                .check(classes);
    }

    @Test
    @DisplayName("3. Controllers REST nunca expõem Entidades JPA diretamente")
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
}
