package pe.edu.fisi.hospital.model;

import java.io.Serializable;

public class InformeFinal implements Serializable {
    private static final long serialVersionUID = 1L;

    private final SolicitudMedica solicitud;
    private final String estadoFinal;

    public InformeFinal(SolicitudMedica solicitud, String estadoFinal) {
        this.solicitud = solicitud;
        this.estadoFinal = estadoFinal;
    }

    public static InformeFinal desdeSolicitud(SolicitudMedica solicitud) {
        DiagnosticoMedico diagnostico = solicitud.getDiagnosticoMedico();
        String estado;
        if (diagnostico != null && diagnostico.isRequiereEmergencia()) {
            estado = "DERIVACION URGENTE";
        } else if (solicitud.getResultadoTriaje() != null
                && "AMARILLO".equalsIgnoreCase(solicitud.getResultadoTriaje().getPrioridad())) {
            estado = "OBSERVACION PRIORITARIA";
        } else {
            estado = "ATENCION AMBULATORIA";
        }
        return new InformeFinal(solicitud, estado);
    }

    public SolicitudMedica getSolicitud() {
        return solicitud;
    }

    public String getEstadoFinal() {
        return estadoFinal;
    }

    public String toConsoleBlock() {
        CasoPaciente caso = solicitud.getCasoPaciente();
        ResultadoTriaje triaje = solicitud.getResultadoTriaje();
        ResultadoLaboratorio laboratorio = solicitud.getResultadoLaboratorio();
        DiagnosticoMedico diagnostico = solicitud.getDiagnosticoMedico();
        RecomendacionFarmacia farmacia = solicitud.getRecomendacionFarmacia();

        StringBuilder builder = new StringBuilder();
        builder.append("\n=== INFORME FINAL DE TRIAJE ===\n");
        builder.append("Caso: ").append(caso.getId()).append('\n');
        builder.append("Paciente: ").append(caso.getNombre()).append(" | edad: ").append(caso.getEdad()).append('\n');
        builder.append("Sintomas: ").append(caso.sintomasTexto()).append('\n');
        builder.append("Alergias: ").append(caso.alergiasTexto()).append('\n');
        builder.append("Signos: T=").append(caso.getTemperatura())
                .append(" C, SpO2=").append(caso.getSaturacionOxigeno())
                .append("%, FC=").append(caso.getFrecuenciaCardiaca())
                .append(", PAS=").append(caso.getPresionSistolica())
                .append(", dolor=").append(caso.getNivelDolor()).append("/10\n");
        builder.append("Prioridad: ").append(triaje.getPrioridad())
                .append(" | puntaje: ").append(triaje.getPuntajeRiesgo()).append('\n');
        builder.append("Motivos triaje: ").append(triaje.motivosTexto()).append('\n');
        builder.append("Laboratorio: ").append(laboratorio.getSospechaClinica())
                .append(" | ").append(laboratorio.marcadoresTexto()).append('\n');
        builder.append("Medico: ").append(diagnostico.getDiagnosticoProbable()).append('\n');
        builder.append("Indicacion: ").append(diagnostico.getIndicacion()).append('\n');
        builder.append("Farmacia: ").append(farmacia.medicamentosTexto()).append('\n');
        builder.append("Advertencias: ").append(farmacia.advertenciasTexto()).append('\n');
        builder.append("Estado final: ").append(estadoFinal).append('\n');
        builder.append("================================\n");
        return builder.toString();
    }
}
