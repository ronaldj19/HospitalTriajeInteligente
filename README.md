# HospitalTriajeInteligente

Aplicacion academica basada en JADE para simular un hospital de triaje inteligente.
No es un sistema medico real ni debe usarse para decisiones clinicas.

## Problema

En una emergencia hospitalaria, un paciente puede llegar con signos vitales y sintomas
que deben ser evaluados rapidamente por varias areas: triaje, laboratorio, medico y
farmacia. La aplicacion demuestra como varios agentes colaboran para producir una
decision final.

## Solucion

El sistema usa agentes JADE que se registran en paginas amarillas mediante `DFService`.
El `CoordinadorTriajeAgent` descubre los servicios disponibles y envia mensajes ACL con
objetos serializados. Cada agente aporta una parte de la logica de negocio y el siguiente
agente lee el resultado anterior.

Tambien incluye MQTT para simular signos vitales enviados por sensores IoT.

## Agentes

| Agente | Servicio DF | Responsabilidad |
|---|---|---|
| `PacienteAgent` | No registra servicio | Crea un caso demo y recibe el informe final. |
| `SensorSignosMQTTAgent` | `servicio-sensor-mqtt` | Recibe signos vitales por MQTT y crea casos de paciente. |
| `CoordinadorTriajeAgent` | `servicio-coordinador-triaje` | Orquesta el flujo completo y busca servicios en paginas amarillas. |
| `TriajeAgent` | `servicio-triaje` | Calcula prioridad `ROJO`, `AMARILLO` o `VERDE`. |
| `LaboratorioAgent` | `servicio-laboratorio` | Genera resultados simulados segun sintomas y signos vitales. |
| `MedicoAgent` | `servicio-medico` | Lee triaje y laboratorio para emitir diagnostico probable. |
| `FarmaciaAgent` | `servicio-farmacia` | Lee diagnostico y alergias para sugerir tratamiento simulado. |

## Flujo de mensajes

1. `PacienteAgent` o `SensorSignosMQTTAgent` crea un `CasoPaciente`.
2. Envia una `SolicitudMedica` al `CoordinadorTriajeAgent`.
3. El coordinador busca `servicio-triaje` en paginas amarillas.
4. `TriajeAgent` evalua prioridad y responde.
5. El coordinador envia el caso a `LaboratorioAgent`.
6. `LaboratorioAgent` simula marcadores y responde.
7. El coordinador envia todo a `MedicoAgent`.
8. `MedicoAgent` genera diagnostico e indicaciones.
9. El coordinador envia todo a `FarmaciaAgent`.
10. `FarmaciaAgent` revisa alergias y medicacion.
11. El coordinador crea el `InformeFinal` y lo devuelve al agente solicitante.

## Estructura

```text
HospitalTriajeInteligente/
+-- pom.xml
+-- README.md
+-- lib/
    +-- jade.jar
+-- src/main/java/pe/edu/fisi/hospital/
    +-- App.java
    +-- agents/
    +-- logic/
    +-- model/
    +-- tools/
    +-- util/
+-- src/test/java/pe/edu/fisi/hospital/
    +-- logic/
    +-- model/
```

`lib/jade.jar` se incluye dentro del proyecto para que el repositorio sea portable.
Maven lo referencia desde el `pom.xml` con `systemPath`.

## Ejecutar

Desde PowerShell:

```powershell
cd "Multi-Agent System\HospitalTriajeInteligente"
mvn clean compile
mvn compile exec:java
```

Por defecto se abre la GUI de JADE, se inicia un caso demo y tambien se intenta activar
MQTT. Si MQTT no esta disponible, el caso demo sigue funcionando con JADE puro.

Ejecutar sin MQTT:

```powershell
mvn compile exec:java "-Dhospital.mqtt=false"
```

Ejecutar sin GUI:

```powershell
mvn compile exec:java "-Djade.gui=false"
```

Ejecutar pruebas unitarias:

```powershell
mvn test
```

## Probar MQTT

Con la aplicacion principal corriendo, abrir otra terminal en la misma carpeta y ejecutar:

```powershell
mvn compile exec:java "-Dexec.mainClass=pe.edu.fisi.hospital.tools.MqttPacientePublisher"
```

Formato del payload MQTT:

```text
nombre;edad;temperatura;saturacion;pulso;presion;dolor;sintomas;alergias
```

Ejemplo:

```text
Luis Ramirez;58;38.7;91;112;105;6;fiebre,tos,dificultad respiratoria;-
```

Broker y topic por defecto:

```text
broker: tcp://broker.hivemq.com:1883
topic: hospital/triaje/signos
```

Se pueden cambiar con propiedades Maven:

```powershell
mvn compile exec:java "-Dhospital.mqtt.broker=tcp://broker.hivemq.com:1883" "-Dhospital.mqtt.topic=hospital/triaje/signos"
```

## Ingresar pacientes manualmente

Con la aplicacion principal corriendo, abrir otra terminal en la carpeta del proyecto y ejecutar:

```powershell
mvn compile exec:java "-Dexec.mainClass=pe.edu.fisi.hospital.tools.PacienteMqttInteractivo"
```

La herramienta pedira:

- Nombre
- Edad
- Temperatura
- Saturacion de oxigeno
- Frecuencia cardiaca
- Presion sistolica
- Nivel de dolor
- Sintomas separados por coma
- Alergias separadas por coma

Ejemplos de sintomas que afectan el diagnostico:

```text
fiebre,tos,dificultad respiratoria,dolor de pecho
confusion,dolor intenso
cefalea leve
```

## Evidencias para el informe

Capturas recomendadas:

- GUI de JADE con todos los agentes activos.
- Consola mostrando registros de paginas amarillas.
- Consola mostrando el caso demo y el informe final.
- Consola mostrando un caso recibido por MQTT.

Puntos para explicar en el video:

- Los agentes no se llaman directamente por clase; se descubren por `DFService`.
- Los datos viajan como objetos serializados en `ACLMessage`.
- Cada agente lee resultados anteriores y agrega su propia decision.
- MQTT simula sensores externos, pero JADE sigue siendo el framework principal.
