package se.connectly;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

/**
 * Kontrollerar att modulerna inte bryter mot reglerna (t.ex. använder en annan moduls interna klasser).
 * Skriver också ut moduldiagram till target/spring-modulith-docs – bra till rapporten.
 */
class ModularityTests {

    ApplicationModules modules = ApplicationModules.of(ConnectlyApplication.class);

    @Test
    void verifiesModularStructure() {
        modules.verify();
    }

    @Test
    void writesDocumentation() {
        new Documenter(modules).writeDocumentation();
    }
}
