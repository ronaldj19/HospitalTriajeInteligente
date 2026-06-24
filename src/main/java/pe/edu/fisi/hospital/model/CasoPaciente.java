package pe.edu.fisi.hospital.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class CasoPaciente implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String nombre;
    private final int edad;
    private final List<String> sintomas;
    private final List<String> alergias;
    private final double temperatura;
    private final int saturacionOxigeno;
    private final int frecuenciaCardiaca;
    private final int presionSistolica;
    private final int nivelDolor;

    public CasoPaciente(String id, String nombre, int edad, List<String> sintomas, List<String> alergias,
                        double temperatura, int saturacionOxigeno, int frecuenciaCardiaca,
                        int presionSistolica, int nivelDolor) {
        this.id = id == null || id.trim().isEmpty() ? UUID.randomUUID().toString() : id;
        this.nombre = nombre;
        this.edad = edad;
        this.sintomas = new ArrayList<>(sintomas);
        this.alergias = new ArrayList<>(alergias);
        this.temperatura = temperatura;
        this.saturacionOxigeno = saturacionOxigeno;
        this.frecuenciaCardiaca = frecuenciaCardiaca;
        this.presionSistolica = presionSistolica;
        this.nivelDolor = nivelDolor;
    }

    public static CasoPaciente demoRespiratorioSevero() {
        List<String> sintomas = new ArrayList<>();
        sintomas.add("fiebre");
        sintomas.add("tos");
        sintomas.add("dificultad respiratoria");
        sintomas.add("dolor de pecho");

        List<String> alergias = new ArrayList<>();
        alergias.add("penicilina");

        return new CasoPaciente(
                "CASO-DEMO-001",
                "Ana Torres",
                67,
                sintomas,
                alergias,
                39.1,
                88,
                122,
                94,
                8
        );
    }

    public boolean tieneSintoma(String sintoma) {
        return contieneNormalizado(sintomas, sintoma);
    }

    public boolean tieneAlergia(String alergia) {
        return contieneNormalizado(alergias, alergia);
    }

    private boolean contieneNormalizado(List<String> values, String searched) {
        String normalized = normalize(searched);
        for (String value : values) {
            if (normalize(value).contains(normalized)) {
                return true;
            }
        }
        return false;
    }

    private String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).trim();
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public int getEdad() {
        return edad;
    }

    public List<String> getSintomas() {
        return Collections.unmodifiableList(sintomas);
    }

    public List<String> getAlergias() {
        return Collections.unmodifiableList(alergias);
    }

    public double getTemperatura() {
        return temperatura;
    }

    public int getSaturacionOxigeno() {
        return saturacionOxigeno;
    }

    public int getFrecuenciaCardiaca() {
        return frecuenciaCardiaca;
    }

    public int getPresionSistolica() {
        return presionSistolica;
    }

    public int getNivelDolor() {
        return nivelDolor;
    }

    public String sintomasTexto() {
        return String.join(", ", sintomas);
    }

    public String alergiasTexto() {
        return alergias.isEmpty() ? "ninguna reportada" : String.join(", ", alergias);
    }

    @Override
    public String toString() {
        return "CasoPaciente{" +
                "id='" + id + '\'' +
                ", nombre='" + nombre + '\'' +
                ", edad=" + edad +
                ", sintomas=" + sintomas +
                ", alergias=" + alergias +
                ", temperatura=" + temperatura +
                ", saturacionOxigeno=" + saturacionOxigeno +
                ", frecuenciaCardiaca=" + frecuenciaCardiaca +
                ", presionSistolica=" + presionSistolica +
                ", nivelDolor=" + nivelDolor +
                '}';
    }
}
