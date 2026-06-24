package pe.edu.fisi.hospital.util;

import jade.core.AID;
import jade.core.Agent;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.UnreadableException;
import java.io.IOException;
import java.io.Serializable;

public final class MessageUtils {
    private static final String ONTOLOGY = "HospitalTriajeInteligente";
    private static final String LANGUAGE = "JavaSerialization";

    private MessageUtils() {
    }

    public static void sendObject(Agent sender, AID receiver, Serializable payload,
                                  String protocol, int performative, String conversationId) {
        ACLMessage message = new ACLMessage(performative);
        message.addReceiver(receiver);
        message.setOntology(ONTOLOGY);
        message.setLanguage(LANGUAGE);
        message.setProtocol(protocol);
        message.setConversationId(conversationId);
        try {
            message.setContentObject(payload);
            sender.send(message);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo serializar el mensaje " + protocol, e);
        }
    }

    public static void replyWithObject(Agent sender, ACLMessage request, Serializable payload,
                                       String protocol, int performative) {
        ACLMessage reply = request.createReply();
        reply.setPerformative(performative);
        reply.setOntology(ONTOLOGY);
        reply.setLanguage(LANGUAGE);
        reply.setProtocol(protocol);
        try {
            reply.setContentObject(payload);
            sender.send(reply);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo serializar la respuesta " + protocol, e);
        }
    }

    public static Object readObject(ACLMessage message) {
        try {
            return message.getContentObject();
        } catch (UnreadableException e) {
            throw new IllegalArgumentException("El mensaje recibido no contiene un objeto legible.", e);
        }
    }
}
