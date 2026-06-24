package pe.edu.fisi.hospital.model;

import java.io.Serializable;

public class SolicitudMedica implements Serializable {
    private static final long serialVersionUID = 1L;

    private final CasoPaciente casoPaciente;
    private final String origen;
    private ResultadoTriaje resultadoTriaje;
    private ResultadoLaboratorio resultadoLaboratorio;
    private DiagnosticoMedico diagnosticoMedico;
    private RecomendacionFarmacia recomendacionFarmacia;

    public SolicitudMedica(CasoPaciente casoPaciente, String origen) {
        this.casoPaciente = casoPaciente;
        this.origen = origen;
    }

    public String getCasoId() {
        return casoPaciente.getId();
    }

    public CasoPaciente getCasoPaciente() {
        return casoPaciente;
    }

    public String getOrigen() {
        return origen;
    }

    public ResultadoTriaje getResultadoTriaje() {
        return resultadoTriaje;
    }

    public void setResultadoTriaje(ResultadoTriaje resultadoTriaje) {
        this.resultadoTriaje = resultadoTriaje;
    }

    public ResultadoLaboratorio getResultadoLaboratorio() {
        return resultadoLaboratorio;
    }

    public void setResultadoLaboratorio(ResultadoLaboratorio resultadoLaboratorio) {
        this.resultadoLaboratorio = resultadoLaboratorio;
    }

    public DiagnosticoMedico getDiagnosticoMedico() {
        return diagnosticoMedico;
    }

    public void setDiagnosticoMedico(DiagnosticoMedico diagnosticoMedico) {
        this.diagnosticoMedico = diagnosticoMedico;
    }

    public RecomendacionFarmacia getRecomendacionFarmacia() {
        return recomendacionFarmacia;
    }

    public void setRecomendacionFarmacia(RecomendacionFarmacia recomendacionFarmacia) {
        this.recomendacionFarmacia = recomendacionFarmacia;
    }
}
