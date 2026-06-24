package pe.edu.fisi.hospital.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ResultadoTriaje implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String prioridad;
    private final int puntajeRiesgo;
    private final List<String> motivos;
    private final String recomendacion;

    public ResultadoTriaje(String prioridad, int puntajeRiesgo, List<String> motivos, String recomendacion) {
        this.prioridad = prioridad;
        this.puntajeRiesgo = puntajeRiesgo;
        this.motivos = new ArrayList<>(motivos);
        this.recomendacion = recomendacion;
    }

    public String getPrioridad() {
        return prioridad;
    }

    public int getPuntajeRiesgo() {
        return puntajeRiesgo;
    }

    public List<String> getMotivos() {
        return Collections.unmodifiableList(motivos);
    }

    public String getRecomendacion() {
        return recomendacion;
    }

    public String motivosTexto() {
        return String.join("; ", motivos);
    }
}
