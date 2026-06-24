package pe.edu.fisi.hospital.model;

import java.io.Serializable;

public class DiagnosticoMedico implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String diagnosticoProbable;
    private final String resumenClinico;
    private final String indicacion;
    private final boolean requiereEmergencia;

    public DiagnosticoMedico(String diagnosticoProbable, String resumenClinico,
                             String indicacion, boolean requiereEmergencia) {
        this.diagnosticoProbable = diagnosticoProbable;
        this.resumenClinico = resumenClinico;
        this.indicacion = indicacion;
        this.requiereEmergencia = requiereEmergencia;
    }

    public String getDiagnosticoProbable() {
        return diagnosticoProbable;
    }

    public String getResumenClinico() {
        return resumenClinico;
    }

    public String getIndicacion() {
        return indicacion;
    }

    public boolean isRequiereEmergencia() {
        return requiereEmergencia;
    }
}
