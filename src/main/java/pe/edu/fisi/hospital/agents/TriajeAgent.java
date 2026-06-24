package pe.edu.fisi.hospital.agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import pe.edu.fisi.hospital.MessageProtocols;
import pe.edu.fisi.hospital.ServiceNames;
import pe.edu.fisi.hospital.logic.TriajeLogic;
import pe.edu.fisi.hospital.model.ResultadoTriaje;
import pe.edu.fisi.hospital.model.SolicitudMedica;
import pe.edu.fisi.hospital.util.DirectoryUtils;
import pe.edu.fisi.hospital.util.MessageUtils;

public class TriajeAgent extends Agent {
    private final TriajeLogic triajeLogic = new TriajeLogic();

    @Override
    protected void setup() {
        DirectoryUtils.registerService(this, ServiceNames.TRIAJE, "Evaluador de prioridad clinica");
        System.out.println(getLocalName() + ": listo para evaluar prioridad.");

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage message = receive();
                if (message == null) {
                    block();
                    return;
                }

                SolicitudMedica solicitud = (SolicitudMedica) MessageUtils.readObject(message);
                ResultadoTriaje resultado = triajeLogic.evaluar(solicitud.getCasoPaciente());
                solicitud.setResultadoTriaje(resultado);

                System.out.println(getLocalName() + ": caso " + solicitud.getCasoId()
                        + " clasificado como " + resultado.getPrioridad()
                        + " (puntaje " + resultado.getPuntajeRiesgo() + ").");

                MessageUtils.replyWithObject(myAgent, message, solicitud,
                        MessageProtocols.RESULTADO_TRIAJE, ACLMessage.INFORM);
            }
        });
    }

    @Override
    protected void takeDown() {
        DirectoryUtils.deregister(this);
    }
}
