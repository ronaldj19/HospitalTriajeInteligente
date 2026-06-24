package pe.edu.fisi.hospital.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ResultadoLaboratorio implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String sospechaClinica;
    private final boolean riesgoRespiratorio;
    private final List<String> marcadores;
    private final String observacion;

    public ResultadoLaboratorio(String sospechaClinica, boolean riesgoRespiratorio,
                                List<String> marcadores, String observacion) {
        this.sospechaClinica = sospechaClinica;
        this.riesgoRespiratorio = riesgoRespiratorio;
        this.marcadores = new ArrayList<>(marcadores);
        this.observacion = observacion;
    }

    public String getSospechaClinica() {
        return sospechaClinica;
    }

    public boolean isRiesgoRespiratorio() {
        return riesgoRespiratorio;
    }

    public List<String> getMarcadores() {
        return Collections.unmodifiableList(marcadores);
    }

    public String getObservacion() {
        return observacion;
    }

    public String marcadoresTexto() {
        return String.join("; ", marcadores);
    }
}
