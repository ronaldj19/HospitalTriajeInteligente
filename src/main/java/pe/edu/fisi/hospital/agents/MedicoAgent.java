package pe.edu.fisi.hospital.agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import pe.edu.fisi.hospital.MessageProtocols;
import pe.edu.fisi.hospital.ServiceNames;
import pe.edu.fisi.hospital.logic.MedicoLogic;
import pe.edu.fisi.hospital.model.DiagnosticoMedico;
import pe.edu.fisi.hospital.model.SolicitudMedica;
import pe.edu.fisi.hospital.util.DirectoryUtils;
import pe.edu.fisi.hospital.util.MessageUtils;

public class MedicoAgent extends Agent {
    private final MedicoLogic medicoLogic = new MedicoLogic();

    @Override
    protected void setup() {
        DirectoryUtils.registerService(this, ServiceNames.MEDICO, "Medico evaluador");
        System.out.println(getLocalName() + ": listo para integrar triaje y laboratorio.");

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage message = receive();
                if (message == null) {
                    block();
                    return;
                }

                SolicitudMedica solicitud = (SolicitudMedica) MessageUtils.readObject(message);
                DiagnosticoMedico diagnostico = medicoLogic.diagnosticar(solicitud);
                solicitud.setDiagnosticoMedico(diagnostico);

                System.out.println(getLocalName() + ": diagnostico para caso " + solicitud.getCasoId()
                        + " -> " + diagnostico.getDiagnosticoProbable());

                MessageUtils.replyWithObject(myAgent, message, solicitud,
                        MessageProtocols.RESULTADO_DIAGNOSTICO, ACLMessage.INFORM);
            }
        });
    }

    @Override
    protected void takeDown() {
        DirectoryUtils.deregister(this);
    }
}
