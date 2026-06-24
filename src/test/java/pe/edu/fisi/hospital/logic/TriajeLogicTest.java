package pe.edu.fisi.hospital.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import pe.edu.fisi.hospital.model.CasoPaciente;
import pe.edu.fisi.hospital.model.ResultadoTriaje;
import org.junit.jupiter.api.Test;

class TriajeLogicTest {
    private final TriajeLogic triajeLogic = new TriajeLogic();

    @Test
    void clasificaCasoRespiratorioSeveroComoRojo() {
        ResultadoTriaje resultado = triajeLogic.evaluar(CasoPaciente.demoRespiratorioSevero());

        assertEquals("ROJO", resultado.getPrioridad());
        assertTrue(resultado.getPuntajeRiesgo() >= 8);
        assertTrue(resultado.getMotivos().contains("saturacion critica"));
        assertTrue(resultado.getMotivos().contains("dificultad respiratoria"));
    }

    @Test
    void clasificaCasoSinSignosDeAlarmaComoVerde() {
        CasoPaciente caso = new CasoPaciente(
                "CASO-VERDE",
                "Mario Diaz",
                30,
                Collections.singletonList("cefalea leve"),
                Collections.emptyList(),
                36.7,
                98,
                78,
                118,
                2
        );

        ResultadoTriaje resultado = triajeLogic.evaluar(caso);

        assertEquals("VERDE", resultado.getPrioridad());
        assertEquals(0, resultado.getPuntajeRiesgo());
        assertTrue(resultado.getMotivos().contains("sin signos de alarma detectados"));
    }
}
