package pe.edu.fisi.hospital.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RecomendacionFarmacia implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<String> medicamentos;
    private final List<String> advertencias;
    private final boolean tratamientoAmbulatorio;

    public RecomendacionFarmacia(List<String> medicamentos, List<String> advertencias,
                                 boolean tratamientoAmbulatorio) {
        this.medicamentos = new ArrayList<>(medicamentos);
        this.advertencias = new ArrayList<>(advertencias);
        this.tratamientoAmbulatorio = tratamientoAmbulatorio;
    }

    public List<String> getMedicamentos() {
        return Collections.unmodifiableList(medicamentos);
    }

    public List<String> getAdvertencias() {
        return Collections.unmodifiableList(advertencias);
    }

    public boolean isTratamientoAmbulatorio() {
        return tratamientoAmbulatorio;
    }

    public String medicamentosTexto() {
        return medicamentos.isEmpty() ? "sin medicacion sugerida" : String.join("; ", medicamentos);
    }

    public String advertenciasTexto() {
        return advertencias.isEmpty() ? "sin advertencias" : String.join("; ", advertencias);
    }
}
