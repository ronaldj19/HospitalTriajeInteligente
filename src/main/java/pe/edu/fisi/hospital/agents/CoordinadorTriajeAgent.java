package pe.edu.fisi.hospital.agents;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import pe.edu.fisi.hospital.MessageProtocols;
import pe.edu.fisi.hospital.ServiceNames;
import pe.edu.fisi.hospital.model.InformeFinal;
import pe.edu.fisi.hospital.model.SolicitudMedica;
import pe.edu.fisi.hospital.util.DirectoryUtils;
import pe.edu.fisi.hospital.util.MessageUtils;

public class CoordinadorTriajeAgent extends Agent {
    private final Map<String, AID> solicitantesPorCaso = new ConcurrentHashMap<>();

    @Override
    protected void setup() {
        DirectoryUtils.registerService(this, ServiceNames.COORDINADOR_TRIAJE, "Coordinador central de triaje");
        System.out.println(getLocalName() + ": listo para coordinar casos medicos.");

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage message = receive();
                if (message == null) {
                    block();
                    return;
                }

                Object payload = MessageUtils.readObject(message);
                if (!(payload instanceof SolicitudMedica)) {
                    System.out.println(getLocalName() + ": mensaje ignorado, no es SolicitudMedica.");
                    return;
                }

                SolicitudMedica solicitud = (SolicitudMedica) payload;
                manejarSolicitud(message, solicitud);
            }
        });
    }

    private void manejarSolicitud(ACLMessage message, SolicitudMedica solicitud) {
        String protocol = message.getProtocol();

        if (MessageProtocols.NUEVO_CASO.equals(protocol)) {
            solicitantesPorCaso.put(solicitud.getCasoId(), message.getSender());
            System.out.println(getLocalName() + ": nuevo caso recibido desde "
                    + message.getSender().getLocalName() + " -> " + solicitud.getCasoPaciente().getNombre());
            enviarAService(solicitud, ServiceNames.TRIAJE, MessageProtocols.EVALUAR_TRIAJE);
            return;
        }

        if (MessageProtocols.RESULTADO_TRIAJE.equals(protocol)) {
            System.out.println(getLocalName() + ": resultado de triaje recibido. Enviando a laboratorio.");
            enviarAService(solicitud, ServiceNames.LABORATORIO, MessageProtocols.SOLICITAR_LABORATORIO);
            return;
        }

        if (MessageProtocols.RESULTADO_LABORATORIO.equals(protocol)) {
            System.out.println(getLocalName() + ": laboratorio completo. Enviando a medico.");
            enviarAService(solicitud, ServiceNames.MEDICO, MessageProtocols.SOLICITAR_DIAGNOSTICO);
            return;
        }

        if (MessageProtocols.RESULTADO_DIAGNOSTICO.equals(protocol)) {
            System.out.println(getLocalName() + ": diagnostico recibido. Enviando a farmacia.");
            enviarAService(solicitud, ServiceNames.FARMACIA, MessageProtocols.SOLICITAR_FARMACIA);
            return;
        }

        if (MessageProtocols.RESULTADO_FARMACIA.equals(protocol)) {
            finalizarCaso(solicitud);
            return;
        }

        System.out.println(getLocalName() + ": protocolo no reconocido: " + protocol);
    }

    private void enviarAService(SolicitudMedica solicitud, String serviceName, String protocol) {
        AID target = DirectoryUtils.findFirst(this, serviceName);
        if (target == null) {
            System.out.println(getLocalName() + ": no se encontro servicio en paginas amarillas: " + serviceName);
            return;
        }

        System.out.println(getLocalName() + ": servicio encontrado [" + serviceName + "] -> "
                + target.getLocalName());
        MessageUtils.sendObject(this, target, solicitud, protocol, ACLMessage.REQUEST, solicitud.getCasoId());
    }

    private void finalizarCaso(SolicitudMedica solicitud) {
        InformeFinal informe = InformeFinal.desdeSolicitud(solicitud);
        AID solicitante = solicitantesPorCaso.remove(solicitud.getCasoId());

        System.out.println(getLocalName() + ": caso finalizado colaborativamente.");
        System.out.println(informe.toConsoleBlock());

        if (solicitante != null) {
            MessageUtils.sendObject(this, solicitante, informe, MessageProtocols.INFORME_FINAL,
                    ACLMessage.INFORM, solicitud.getCasoId());
        }
    }

    @Override
    protected void takeDown() {
        DirectoryUtils.deregister(this);
    }
}
