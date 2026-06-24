package pe.edu.fisi.hospital.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import pe.edu.fisi.hospital.model.CasoPaciente;
import pe.edu.fisi.hospital.model.DiagnosticoMedico;
import pe.edu.fisi.hospital.model.InformeFinal;
import pe.edu.fisi.hospital.model.RecomendacionFarmacia;
import pe.edu.fisi.hospital.model.ResultadoLaboratorio;
import pe.edu.fisi.hospital.model.ResultadoTriaje;
import pe.edu.fisi.hospital.model.SolicitudMedica;
import org.junit.jupiter.api.Test;

class FlujoHospitalLogicTest {
    private final TriajeLogic triajeLogic = new TriajeLogic();
    private final LaboratorioLogic laboratorioLogic = new LaboratorioLogic();
    private final MedicoLogic medicoLogic = new MedicoLogic();
    private final FarmaciaLogic farmaciaLogic = new FarmaciaLogic();

    @Test
    void integraResultadosDeTodosLosAgentesParaDerivacionUrgente() {
        SolicitudMedica solicitud = new SolicitudMedica(
                CasoPaciente.demoRespiratorioSevero(),
                "test"
        );

        ResultadoTriaje triaje = triajeLogic.evaluar(solicitud.getCasoPaciente());
        solicitud.setResultadoTriaje(triaje);

        ResultadoLaboratorio laboratorio = laboratorioLogic.analizar(solicitud);
        solicitud.setResultadoLaboratorio(laboratorio);

        DiagnosticoMedico diagnostico = medicoLogic.diagnosticar(solicitud);
        solicitud.setDiagnosticoMedico(diagnostico);

        RecomendacionFarmacia farmacia = farmaciaLogic.recomendar(solicitud);
        solicitud.setRecomendacionFarmacia(farmacia);

        InformeFinal informe = InformeFinal.desdeSolicitud(solicitud);

        assertEquals("ROJO", triaje.getPrioridad());
        assertTrue(laboratorio.isRiesgoRespiratorio());
        assertTrue(diagnostico.isRequiereEmergencia());
        assertFalse(farmacia.isTratamientoAmbulatorio());
        assertTrue(farmacia.advertenciasTexto().contains("penicilinas"));
        assertEquals("DERIVACION URGENTE", informe.getEstadoFinal());
    }
}
