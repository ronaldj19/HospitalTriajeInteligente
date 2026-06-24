package pe.edu.fisi.hospital.agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import pe.edu.fisi.hospital.MessageProtocols;
import pe.edu.fisi.hospital.ServiceNames;
import pe.edu.fisi.hospital.logic.FarmaciaLogic;
import pe.edu.fisi.hospital.model.RecomendacionFarmacia;
import pe.edu.fisi.hospital.model.SolicitudMedica;
import pe.edu.fisi.hospital.util.DirectoryUtils;
import pe.edu.fisi.hospital.util.MessageUtils;

public class FarmaciaAgent extends Agent {
    private final FarmaciaLogic farmaciaLogic = new FarmaciaLogic();

    @Override
    protected void setup() {
        DirectoryUtils.registerService(this, ServiceNames.FARMACIA, "Farmacia clinica");
        System.out.println(getLocalName() + ": listo para revisar alergias y disponibilidad.");

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage message = receive();
                if (message == null) {
                    block();
                    return;
                }

                SolicitudMedica solicitud = (SolicitudMedica) MessageUtils.readObject(message);
                RecomendacionFarmacia recomendacion = farmaciaLogic.recomendar(solicitud);
                solicitud.setRecomendacionFarmacia(recomendacion);

                System.out.println(getLocalName() + ": recomendacion generada para caso "
                        + solicitud.getCasoId() + ".");

                MessageUtils.replyWithObject(myAgent, message, solicitud,
                        MessageProtocols.RESULTADO_FARMACIA, ACLMessage.INFORM);
            }
        });
    }

    @Override
    protected void takeDown() {
        DirectoryUtils.deregister(this);
    }
}
