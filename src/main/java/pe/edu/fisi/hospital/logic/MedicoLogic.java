package pe.edu.fisi.hospital.logic;

import pe.edu.fisi.hospital.model.CasoPaciente;
import pe.edu.fisi.hospital.model.DiagnosticoMedico;
import pe.edu.fisi.hospital.model.ResultadoLaboratorio;
import pe.edu.fisi.hospital.model.ResultadoTriaje;
import pe.edu.fisi.hospital.model.SolicitudMedica;

public class MedicoLogic {
    public DiagnosticoMedico diagnosticar(SolicitudMedica solicitud) {
        CasoPaciente caso = solicitud.getCasoPaciente();
        ResultadoTriaje triaje = solicitud.getResultadoTriaje();
        ResultadoLaboratorio laboratorio = solicitud.getResultadoLaboratorio();

        boolean emergencia = "ROJO".equalsIgnoreCase(triaje.getPrioridad())
                || laboratorio.isRiesgoRespiratorio()
                || caso.getSaturacionOxigeno() < 90;

        String diagnostico;
        String indicacion;
        if (laboratorio.isRiesgoRespiratorio() && caso.tieneSintoma("dificultad respiratoria")) {
            diagnostico = "insuficiencia respiratoria asociada a infeccion respiratoria probable";
            indicacion = "Derivar a emergencia, monitorizar oxigenacion y evaluar soporte ventilatorio.";
        } else if (caso.getTemperatura() >= 38.0 && caso.tieneSintoma("tos")) {
            diagnostico = "infeccion respiratoria aguda probable";
            indicacion = "Control medico prioritario, hidratacion y manejo de fiebre.";
        } else if (caso.getNivelDolor() >= 8) {
            diagnostico = "dolor intenso de causa no determinada";
            indicacion = "Evaluacion medica prioritaria y descarte de signos de alarma.";
        } else {
            diagnostico = "cuadro clinico leve sin criterios de emergencia simulados";
            indicacion = "Seguimiento ambulatorio y reevaluacion si aparecen signos de alarma.";
        }

        String resumen = "El medico leyo prioridad " + triaje.getPrioridad()
                + ", motivos de triaje y laboratorio: " + laboratorio.getSospechaClinica() + ".";

        return new DiagnosticoMedico(diagnostico, resumen, indicacion, emergencia);
    }
}
