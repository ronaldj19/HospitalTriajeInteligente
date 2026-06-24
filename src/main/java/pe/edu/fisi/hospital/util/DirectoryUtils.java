package pe.edu.fisi.hospital.util;

import jade.core.AID;
import jade.core.Agent;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;

public final class DirectoryUtils {
    private DirectoryUtils() {
    }

    public static void registerService(Agent agent, String serviceType, String serviceName) {
        DFAgentDescription description = new DFAgentDescription();
        description.setName(agent.getAID());

        ServiceDescription service = new ServiceDescription();
        service.setType(serviceType);
        service.setName(serviceName);
        description.addServices(service);

        try {
            DFService.register(agent, description);
            System.out.println(agent.getLocalName() + " registro en paginas amarillas: " + serviceType);
        } catch (FIPAException e) {
            throw new IllegalStateException("No se pudo registrar el servicio " + serviceType, e);
        }
    }

    public static AID findFirst(Agent agent, String serviceType) {
        DFAgentDescription template = new DFAgentDescription();
        ServiceDescription service = new ServiceDescription();
        service.setType(serviceType);
        template.addServices(service);

        try {
            DFAgentDescription[] results = DFService.search(agent, template);
            if (results.length == 0) {
                return null;
            }
            return results[0].getName();
        } catch (FIPAException e) {
            throw new IllegalStateException("No se pudo buscar el servicio " + serviceType, e);
        }
    }

    public static void deregister(Agent agent) {
        try {
            DFService.deregister(agent);
        } catch (FIPAException e) {
            System.out.println(agent.getLocalName() + " no pudo salir del DF: " + e.getMessage());
        }
    }
}
