package pe.edu.fisi.hospital.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Test;

class CasoPacienteTest {
    @Test
    void detectaSintomasYAlergiasSinDistinguirMayusculas() {
        CasoPaciente caso = new CasoPaciente(
                "CASO-TEST",
                "Elena Soto",
                45,
                Arrays.asList("Fiebre", "Dolor de Pecho"),
                Collections.singletonList("Penicilina"),
                38.1,
                96,
                90,
                120,
                4
        );

        assertTrue(caso.tieneSintoma("fiebre"));
        assertTrue(caso.tieneSintoma("dolor de pecho"));
        assertTrue(caso.tieneAlergia("penicilina"));
        assertFalse(caso.tieneAlergia("ibuprofeno"));
    }
}
