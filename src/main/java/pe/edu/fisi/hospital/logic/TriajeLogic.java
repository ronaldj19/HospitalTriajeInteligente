package pe.edu.fisi.hospital.logic;

import java.util.ArrayList;
import java.util.List;
import pe.edu.fisi.hospital.model.CasoPaciente;
import pe.edu.fisi.hospital.model.ResultadoTriaje;

public class TriajeLogic {
    public ResultadoTriaje evaluar(CasoPaciente caso) {
        int puntaje = 0;
        List<String> motivos = new ArrayList<>();

        if (caso.getTemperatura() >= 39.0) {
            puntaje += 2;
            motivos.add("fiebre alta");
        } else if (caso.getTemperatura() >= 38.0) {
            puntaje += 1;
            motivos.add("fiebre moderada");
        }

        if (caso.getSaturacionOxigeno() < 90) {
            puntaje += 4;
            motivos.add("saturacion critica");
        } else if (caso.getSaturacionOxigeno() < 94) {
            puntaje += 2;
            motivos.add("saturacion baja");
        }

        if (caso.getFrecuenciaCardiaca() >= 120) {
            puntaje += 2;
            motivos.add("taquicardia marcada");
        } else if (caso.getFrecuenciaCardiaca() >= 100) {
            puntaje += 1;
            motivos.add("taquicardia leve");
        }

        if (caso.getEdad() >= 65) {
            puntaje += 1;
            motivos.add("adulto mayor");
        }

        if (caso.getNivelDolor() >= 8) {
            puntaje += 2;
            motivos.add("dolor intenso");
        } else if (caso.getNivelDolor() >= 5) {
            puntaje += 1;
            motivos.add("dolor moderado");
        }

        if (caso.tieneSintoma("dificultad respiratoria")) {
            puntaje += 3;
            motivos.add("dificultad respiratoria");
        }
        if (caso.tieneSintoma("dolor de pecho")) {
            puntaje += 3;
            motivos.add("dolor de pecho");
        }
        if (caso.tieneSintoma("confusion")) {
            puntaje += 3;
            motivos.add("confusion");
        }

        String prioridad;
        String recomendacion;
        if (puntaje >= 8) {
            prioridad = "ROJO";
            recomendacion = "Atencion inmediata y traslado a emergencia.";
        } else if (puntaje >= 4) {
            prioridad = "AMARILLO";
            recomendacion = "Atencion prioritaria y observacion.";
        } else {
            prioridad = "VERDE";
            recomendacion = "Atencion ambulatoria programada.";
        }

        if (motivos.isEmpty()) {
            motivos.add("sin signos de alarma detectados");
        }

        return new ResultadoTriaje(prioridad, puntaje, motivos, recomendacion);
    }
}
