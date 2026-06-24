package pe.edu.fisi.hospital.tools;

import java.nio.charset.StandardCharsets;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

public class MqttPacientePublisher {
    private static final String DEFAULT_PAYLOAD =
            "Luis Ramirez;58;38.7;91;112;105;6;fiebre,tos,dificultad respiratoria;-";

    public static void main(String[] args) throws Exception {
        String broker = System.getProperty("hospital.mqtt.broker", "tcp://broker.hivemq.com:1883");
        String topic = System.getProperty("hospital.mqtt.topic", "hospital/triaje/signos");
        String payload = args.length == 0 ? DEFAULT_PAYLOAD : String.join(" ", args);

        String clientId = "HospitalPublisher-" + System.currentTimeMillis();
        MqttClient client = new MqttClient(broker, clientId, new MemoryPersistence());
        MqttConnectOptions options = new MqttConnectOptions();
        options.setCleanSession(true);

        client.connect(options);
        MqttMessage message = new MqttMessage(payload.getBytes(StandardCharsets.UTF_8));
        message.setQos(0);
        client.publish(topic, message);
        client.disconnect();

        System.out.println("Payload MQTT publicado en " + topic + ":");
        System.out.println(payload);
    }
}
