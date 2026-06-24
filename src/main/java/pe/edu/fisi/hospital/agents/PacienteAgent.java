package pe.edu.fisi.hospital.agents;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;
import pe.edu.fisi.hospital.MessageProtocols;
import pe.edu.fisi.hospital.ServiceNames;
import pe.edu.fisi.hospital.model.CasoPaciente;
import pe.edu.fisi.hospital.model.InformeFinal;
import pe.edu.fisi.hospital.model.SolicitudMedica;
import pe.edu.fisi.hospital.util.DirectoryUtils;
import pe.edu.fisi.hospital.util.MessageUtils;

public class PacienteAgent extends Agent {
    @Override
    protected void setup() {
        System.out.println(getLocalName() + ": preparando caso de paciente demo.");

        addBehaviour(new TickerBehaviour(this, 1500) {
            private int intentos = 0;

            @Override
            protected void onTick() {
                intentos++;
                AID coordinador = DirectoryUtils.findFirst(myAgent, ServiceNames.COORDINADOR_TRIAJE);
                if (coordinador == null) {
                    System.out.println(getLocalName() + ": esperando coordinador de triaje...");
                    if (intentos >= 8) {
                        System.out.println(getLocalName() + ": no se encontro coordinador. Caso no enviado.");
                        stop();
                    }
                    return;
                }

                CasoPaciente caso = CasoPaciente.demoRespiratorioSevero();
                SolicitudMedica solicitud = new SolicitudMedica(caso, getLocalName());
                System.out.println(getLocalName() + ": enviando caso demo al coordinador -> " + caso);
                MessageUtils.sendObject(myAgent, coordinador, solicitud, MessageProtocols.NUEVO_CASO,
                        ACLMessage.REQUEST, caso.getId());
                stop();
            }
        });

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage message = receive();
                if (message == null) {
                    block();
                    return;
                }

                Object payload = MessageUtils.readObject(message);
                if (payload instanceof InformeFinal) {
                    InformeFinal informe = (InformeFinal) payload;
                    System.out.println(getLocalName() + ": informe final recibido.");
                    System.out.println(informe.toConsoleBlock());
                }
            }
        });
    }
}
