package pe.edu.fisi.hospital;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.util.leap.Properties;
import jade.wrapper.AgentContainer;
import jade.wrapper.StaleProxyException;
import pe.edu.fisi.hospital.agents.CoordinadorTriajeAgent;
import pe.edu.fisi.hospital.agents.FarmaciaAgent;
import pe.edu.fisi.hospital.agents.LaboratorioAgent;
import pe.edu.fisi.hospital.agents.MedicoAgent;
import pe.edu.fisi.hospital.agents.PacienteAgent;
import pe.edu.fisi.hospital.agents.SensorSignosMQTTAgent;
import pe.edu.fisi.hospital.agents.TriajeAgent;

public class App {
    public static void main(String[] args) {
        boolean gui = Boolean.parseBoolean(System.getProperty("jade.gui", "true"));
        boolean mqttEnabled = Boolean.parseBoolean(System.getProperty("hospital.mqtt", "true"));
        boolean demoPacienteEnabled = Boolean.parseBoolean(System.getProperty("hospital.demoPaciente", "true"));

        Properties properties = new Properties();
        properties.setProperty(Profile.GUI, Boolean.toString(gui));
        Profile profile = new ProfileImpl(properties);
        AgentContainer container = Runtime.instance().createMainContainer(profile);

        try {
            container.acceptNewAgent("Coordinador", new CoordinadorTriajeAgent()).start();
            container.acceptNewAgent("Triaje", new TriajeAgent()).start();
            container.acceptNewAgent("Laboratorio", new LaboratorioAgent()).start();
            container.acceptNewAgent("Medico", new MedicoAgent()).start();
            container.acceptNewAgent("Farmacia", new FarmaciaAgent()).start();

            if (mqttEnabled) {
                container.acceptNewAgent("SensorMQTT", new SensorSignosMQTTAgent()).start();
            }

            if (demoPacienteEnabled) {
                container.acceptNewAgent("PacienteDemo", new PacienteAgent()).start();
            }
        } catch (StaleProxyException e) {
            throw new IllegalStateException("No se pudieron iniciar los agentes JADE.", e);
        }
    }
}
