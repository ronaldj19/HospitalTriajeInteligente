package pe.edu.fisi.hospital.tools;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

public class PacienteMqttInteractivo {
    public static void main(String[] args) throws Exception {
        String broker = System.getProperty("hospital.mqtt.broker", "tcp://broker.hivemq.com:1883");
        String topic = System.getProperty("hospital.mqtt.topic", "hospital/triaje/signos");

        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Ingreso interactivo de paciente para HospitalTriajeInteligente ===");
        System.out.println("Los sintomas y alergias deben separarse por coma. Use '-' si no hay alergias.");

        String nombre = readText(scanner, "Nombre", "Paciente Prueba");
        int edad = readInt(scanner, "Edad", 1, 120);
        double temperatura = readDouble(scanner, "Temperatura C", 30.0, 45.0);
        int saturacion = readInt(scanner, "Saturacion O2 (%)", 50, 100);
        int pulso = readInt(scanner, "Frecuencia cardiaca", 30, 220);
        int presion = readInt(scanner, "Presion sistolica", 50, 250);
        int dolor = readInt(scanner, "Nivel de dolor (0-10)", 0, 10);
        String sintomas = readText(scanner, "Sintomas", "fiebre,tos");
        String alergias = readText(scanner, "Alergias", "-");

        String payload = String.join(";",
                nombre,
                String.valueOf(edad),
                String.valueOf(temperatura),
                String.valueOf(saturacion),
                String.valueOf(pulso),
                String.valueOf(presion),
                String.valueOf(dolor),
                sintomas,
                alergias
        );

        publish(broker, topic, payload);

        System.out.println("\nCaso publicado por MQTT.");
        System.out.println("Topic: " + topic);
        System.out.println("Payload: " + payload);
        System.out.println("Revise la consola de la aplicacion JADE para ver el diagnostico colaborativo.");
    }

    private static void publish(String broker, String topic, String payload) throws Exception {
        String clientId = "HospitalPacienteInteractivo-" + System.currentTimeMillis();
        MqttClient client = new MqttClient(broker, clientId, new MemoryPersistence());
        MqttConnectOptions options = new MqttConnectOptions();
        options.setCleanSession(true);

        client.connect(options);
        MqttMessage message = new MqttMessage(payload.getBytes(StandardCharsets.UTF_8));
        message.setQos(0);
        client.publish(topic, message);
        client.disconnect();
    }

    private static String readText(Scanner scanner, String label, String defaultValue) {
        while (true) {
            System.out.print(label + " [" + defaultValue + "]: ");
            String value = scanner.nextLine().trim();
            if (value.isEmpty()) {
                return defaultValue;
            }
            if (!value.contains(";")) {
                return value;
            }
            System.out.println("El valor no debe contener ';'.");
        }
    }

    private static int readInt(Scanner scanner, String label, int min, int max) {
        while (true) {
            System.out.print(label + " (" + min + "-" + max + "): ");
            String value = scanner.nextLine().trim();
            try {
                int parsed = Integer.parseInt(value);
                if (parsed >= min && parsed <= max) {
                    return parsed;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Ingrese un numero entero valido entre " + min + " y " + max + ".");
        }
    }

    private static double readDouble(Scanner scanner, String label, double min, double max) {
        while (true) {
            System.out.print(label + " (" + min + "-" + max + "): ");
            String value = scanner.nextLine().trim().replace(',', '.');
            try {
                double parsed = Double.parseDouble(value);
                if (parsed >= min && parsed <= max) {
                    return parsed;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Ingrese un numero decimal valido entre " + min + " y " + max + ".");
        }
    }
}
