package pe.edu.fisi.hospital.agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import pe.edu.fisi.hospital.MessageProtocols;
import pe.edu.fisi.hospital.ServiceNames;
import pe.edu.fisi.hospital.logic.LaboratorioLogic;
import pe.edu.fisi.hospital.model.ResultadoLaboratorio;
import pe.edu.fisi.hospital.model.SolicitudMedica;
import pe.edu.fisi.hospital.util.DirectoryUtils;
import pe.edu.fisi.hospital.util.MessageUtils;

public class LaboratorioAgent extends Agent {
    private final LaboratorioLogic laboratorioLogic = new LaboratorioLogic();

    @Override
    protected void setup() {
        DirectoryUtils.registerService(this, ServiceNames.LABORATORIO, "Laboratorio de apoyo diagnostico");
        System.out.println(getLocalName() + ": listo para simular resultados de laboratorio.");

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage message = receive();
                if (message == null) {
                    block();
                    return;
                }

                SolicitudMedica solicitud = (SolicitudMedica) MessageUtils.readObject(message);
                ResultadoLaboratorio resultado = laboratorioLogic.analizar(solicitud);
                solicitud.setResultadoLaboratorio(resultado);

                System.out.println(getLocalName() + ": resultados generados para caso "
                        + solicitud.getCasoId() + " -> " + resultado.getSospechaClinica());

                MessageUtils.replyWithObject(myAgent, message, solicitud,
                        MessageProtocols.RESULTADO_LABORATORIO, ACLMessage.INFORM);
            }
        });
    }

    @Override
    protected void takeDown() {
        DirectoryUtils.deregister(this);
    }
}
