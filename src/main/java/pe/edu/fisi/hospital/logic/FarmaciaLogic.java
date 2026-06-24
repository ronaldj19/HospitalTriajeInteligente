package pe.edu.fisi.hospital.logic;

import java.util.ArrayList;
import java.util.List;
import pe.edu.fisi.hospital.model.CasoPaciente;
import pe.edu.fisi.hospital.model.DiagnosticoMedico;
import pe.edu.fisi.hospital.model.RecomendacionFarmacia;
import pe.edu.fisi.hospital.model.SolicitudMedica;

public class FarmaciaLogic {
    public RecomendacionFarmacia recomendar(SolicitudMedica solicitud) {
        CasoPaciente caso = solicitud.getCasoPaciente();
        DiagnosticoMedico diagnostico = solicitud.getDiagnosticoMedico();
        List<String> medicamentos = new ArrayList<>();
        List<String> advertencias = new ArrayList<>();

        if (diagnostico.isRequiereEmergencia()) {
            medicamentos.add("oxigenoterapia bajo supervision");
            medicamentos.add("antipiretico hospitalario si fiebre persiste");
            advertencias.add("no automedicarse; requiere evaluacion presencial inmediata");
        } else {
            medicamentos.add("paracetamol si temperatura mayor a 38 C");
            medicamentos.add("suero oral para hidratacion");
        }

        if (caso.tieneAlergia("penicilina")) {
            advertencias.add("evitar penicilinas y derivados beta-lactamicos sin evaluacion medica");
        }

        if (diagnostico.getDiagnosticoProbable().contains("respiratoria")) {
            advertencias.add("vigilar saturacion de oxigeno y dificultad respiratoria");
        }

        boolean ambulatorio = !diagnostico.isRequiereEmergencia();
        return new RecomendacionFarmacia(medicamentos, advertencias, ambulatorio);
    }
}
