package pe.edu.fisi.hospital.agents;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import pe.edu.fisi.hospital.MessageProtocols;
import pe.edu.fisi.hospital.ServiceNames;
import pe.edu.fisi.hospital.model.CasoPaciente;
import pe.edu.fisi.hospital.model.InformeFinal;
import pe.edu.fisi.hospital.model.SolicitudMedica;
import pe.edu.fisi.hospital.util.DirectoryUtils;
import pe.edu.fisi.hospital.util.MessageUtils;

public class SensorSignosMQTTAgent extends Agent {
    private final Queue<CasoPaciente> casosPendientes = new ConcurrentLinkedQueue<>();
    private MqttClient client;
    private String topic;

    @Override
    protected void setup() {
        DirectoryUtils.registerService(this, ServiceNames.SENSOR_MQTT, "Sensor MQTT de signos vitales");
        String broker = System.getProperty("hospital.mqtt.broker", "tcp://broker.hivemq.com:1883");
        topic = System.getProperty("hospital.mqtt.topic", "hospital/triaje/signos");

        conectarMqtt(broker, topic);

        addBehaviour(new TickerBehaviour(this, 1000) {
            @Override
            protected void onTick() {
                CasoPaciente caso;
                while ((caso = casosPendientes.poll()) != null) {
                    enviarCasoAlCoordinador(caso);
                }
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
                    System.out.println(getLocalName() + ": informe final para caso MQTT recibido.");
                    System.out.println(informe.toConsoleBlock());
                }
            }
        });
    }

    private void conectarMqtt(String broker, String topicName) {
        try {
            String clientId = getLocalName() + "-" + System.currentTimeMillis();
            client = new MqttClient(broker, clientId, new MemoryPersistence());
            MqttConnectOptions options = new MqttConnectOptions();
            options.setAutomaticReconnect(true);
            options.setCleanSession(true);

            client.setCallback(new MqttCallback() {
                @Override
                public void connectionLost(Throwable cause) {
                    System.out.println(getLocalName() + ": conexion MQTT perdida: " + cause.getMessage());
                }

                @Override
                public void messageArrived(String incomingTopic, MqttMessage message) {
                    String payload = new String(message.getPayload(), StandardCharsets.UTF_8);
                    try {
                        CasoPaciente caso = parseCasoPaciente(payload);
                        casosPendientes.add(caso);
                        System.out.println(getLocalName() + ": caso recibido por MQTT desde "
                                + incomingTopic + " -> " + caso.getNombre());
                    } catch (IllegalArgumentException e) {
                        System.out.println(getLocalName() + ": payload MQTT invalido: " + e.getMessage());
                    }
                }

                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {
                }
            });

            client.connect(options);
            client.subscribe(topicName, 0);
            System.out.println(getLocalName() + ": suscrito a MQTT " + broker + " topic=" + topicName);
        } catch (MqttException e) {
            System.out.println(getLocalName() + ": MQTT no disponible. El flujo JADE demo seguira funcionando. "
                    + e.getMessage());
        }
    }

    private void enviarCasoAlCoordinador(CasoPaciente caso) {
        AID coordinador = DirectoryUtils.findFirst(this, ServiceNames.COORDINADOR_TRIAJE);
        if (coordinador == null) {
            System.out.println(getLocalName() + ": no se encontro coordinador para caso MQTT " + caso.getId());
            casosPendientes.add(caso);
            return;
        }

        SolicitudMedica solicitud = new SolicitudMedica(caso, getLocalName());
        System.out.println(getLocalName() + ": convirtiendo dato MQTT en mensaje JADE para " + coordinador.getLocalName());
        MessageUtils.sendObject(this, coordinador, solicitud, MessageProtocols.NUEVO_CASO,
                ACLMessage.REQUEST, caso.getId());
    }

    private CasoPaciente parseCasoPaciente(String payload) {
        String[] parts = payload.split(";", -1);
        if (parts.length < 9) {
            throw new IllegalArgumentException("formato esperado: nombre;edad;temperatura;saturacion;pulso;presion;dolor;sintomas;alergias");
        }

        String nombre = parts[0].trim();
        int edad = parseInt(parts[1], "edad");
        double temperatura = parseDouble(parts[2], "temperatura");
        int saturacion = parseInt(parts[3], "saturacion");
        int pulso = parseInt(parts[4], "pulso");
        int presion = parseInt(parts[5], "presion");
        int dolor = parseInt(parts[6], "dolor");
        List<String> sintomas = splitList(parts[7]);
        List<String> alergias = splitList(parts[8]);
        String id = "MQTT-" + System.currentTimeMillis();

        return new CasoPaciente(id, nombre, edad, sintomas, alergias, temperatura,
                saturacion, pulso, presion, dolor);
    }

    private int parseInt(String value, String field) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " debe ser entero");
        }
    }

    private double parseDouble(String value, String field) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " debe ser decimal");
        }
    }

    private List<String> splitList(String value) {
        List<String> result = new ArrayList<>();
        if (value == null || value.trim().isEmpty() || "-".equals(value.trim())) {
            return result;
        }

        String[] parts = value.split(",");
        for (String part : parts) {
            String item = part.trim();
            if (!item.isEmpty()) {
                result.add(item);
            }
        }
        return result;
    }

    @Override
    protected void takeDown() {
        DirectoryUtils.deregister(this);
        if (client != null && client.isConnected()) {
            try {
                client.unsubscribe(topic);
                client.disconnect();
            } catch (MqttException e) {
                System.out.println(getLocalName() + ": no se pudo cerrar MQTT: " + e.getMessage());
            }
        }
    }
}
