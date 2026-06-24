package pe.edu.fisi.hospital.logic;

import java.util.ArrayList;
import java.util.List;
import pe.edu.fisi.hospital.model.CasoPaciente;
import pe.edu.fisi.hospital.model.ResultadoLaboratorio;
import pe.edu.fisi.hospital.model.SolicitudMedica;

public class LaboratorioLogic {
    public ResultadoLaboratorio analizar(SolicitudMedica solicitud) {
        CasoPaciente caso = solicitud.getCasoPaciente();
        List<String> marcadores = new ArrayList<>();
        boolean riesgoRespiratorio = false;
        String sospecha = "cuadro no especifico";

        if (caso.getTemperatura() >= 38.0) {
            marcadores.add("leucocitos elevados");
            marcadores.add("PCR elevada");
            sospecha = "proceso infeccioso probable";
        }

        if (caso.tieneSintoma("tos") || caso.tieneSintoma("dificultad respiratoria")) {
            marcadores.add("panel respiratorio recomendado");
            sospecha = "infeccion respiratoria probable";
        }

        if (caso.getSaturacionOxigeno() < 92) {
            marcadores.add("gasometria alterada");
            marcadores.add("hipoxemia");
            riesgoRespiratorio = true;
        }

        if (caso.getFrecuenciaCardiaca() >= 120) {
            marcadores.add("lactato en vigilancia");
        }

        if (marcadores.isEmpty()) {
            marcadores.add("hemograma sin alteraciones criticas simuladas");
        }

        String observacion = "Resultados simulados segun signos vitales y sintomas recibidos.";
        return new ResultadoLaboratorio(sospecha, riesgoRespiratorio, marcadores, observacion);
    }
}
