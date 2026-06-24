# Informe Basico: Hospital de Triaje Inteligente con JADE y MQTT

## 1. Titulo del proyecto

HospitalTriajeInteligente: sistema multiagente para triaje medico colaborativo usando JADE, paginas amarillas, mensajes ACL y MQTT.

## 2. Integrantes

- Integrante 1: Ronald Bautista Morales
- Integrante 2: Ayder Huasacca Huaraca
- Integrante 3:

## 3. Resumen

El proyecto desarrollado simula un hospital de triaje inteligente. Su objetivo es demostrar como un conjunto de agentes autonomos puede colaborar para evaluar un caso medico, clasificar su urgencia, generar resultados simulados de laboratorio, emitir un diagnostico probable y recomendar una accion desde farmacia.

La aplicacion utiliza el framework JADE para crear y coordinar agentes. Los agentes se registran en paginas amarillas mediante `DFService`, se descubren dinamicamente por tipo de servicio y se comunican usando mensajes `ACLMessage`. Adicionalmente, se incorpora MQTT para simular la llegada de datos desde sensores IoT o desde una herramienta interactiva de ingreso de pacientes.

Este sistema no busca reemplazar una evaluacion medica real. Es una simulacion academica para demostrar colaboracion entre agentes inteligentes.

## 4. Problema

En una sala de emergencia, la evaluacion inicial de un paciente requiere la participacion coordinada de varias areas:

- Triaje, para determinar la prioridad de atencion.
- Laboratorio, para apoyar la evaluacion con indicadores clinicos.
- Medico, para interpretar la informacion y emitir un diagnostico probable.
- Farmacia, para revisar alergias y proponer una recomendacion segura.

En un escenario real, si esta informacion no se coordina correctamente, se pueden generar demoras, duplicidad de trabajo o decisiones incompletas. Por ello, el problema elegido consiste en simular un sistema colaborativo donde distintos agentes procesen partes diferentes del caso y compartan sus resultados hasta construir un informe final.

## 5. Objetivo general

Desarrollar una aplicacion multiagente usando JADE que simule un hospital de triaje inteligente, en el cual varios agentes colaboren mediante paginas amarillas y mensajes ACL para producir un informe final de atencion.

## 6. Objetivos especificos

- Implementar como minimo tres agentes autonomos usando JADE.
- Registrar servicios en paginas amarillas usando `DFService`.
- Permitir que los agentes se descubran dinamicamente por tipo de servicio.
- Enviar informacion entre agentes usando `ACLMessage`.
- Enviar objetos serializables entre agentes usando `setContentObject()`.
- Integrar MQTT para simular entrada de datos desde sensores o ingreso interactivo.
- Generar un informe final colaborativo del caso medico.
- Agregar pruebas unitarias para validar la logica de negocio.

## 7. Tecnologias utilizadas

- Java 11 o superior.
- Maven.
- JADE 4.5.0.
- Eclipse Paho MQTT Client.
- JUnit 5.
- Broker MQTT publico HiveMQ: `tcp://broker.hivemq.com:1883`.

## 8. Arquitectura de la solucion

La solucion se organiza en tres capas principales:

1. Capa de agentes JADE:
   Contiene los agentes que se comunican y colaboran.

2. Capa de logica de negocio:
   Contiene clases Java independientes que calculan triaje, laboratorio, diagnostico y farmacia.

3. Capa de entrada MQTT:
   Permite ingresar casos desde sensores simulados o desde una herramienta interactiva.

La aplicacion principal se inicia desde `App.java`, donde se crea el contenedor JADE y se lanzan los agentes.

## 9. Agentes implementados

### 9.1 PacienteAgent

Este agente crea un caso medico de demostracion y lo envia al coordinador. Tambien recibe el informe final y lo imprime en consola.

Funcion principal:

- Crear un caso demo.
- Enviar una `SolicitudMedica`.
- Recibir un `InformeFinal`.

### 9.2 SensorSignosMQTTAgent

Este agente se suscribe a un topic MQTT y escucha datos de pacientes. Cuando recibe un mensaje MQTT, lo convierte en un objeto `CasoPaciente` y lo envia al coordinador usando mensajes JADE.

Topic usado:

```text
hospital/triaje/signos
```

Formato del mensaje:

```text
nombre;edad;temperatura;saturacion;pulso;presion;dolor;sintomas;alergias
```

### 9.3 CoordinadorTriajeAgent

Es el agente central del flujo. Recibe casos nuevos, busca servicios en paginas amarillas y envia la informacion al agente correspondiente.

Responsabilidades:

- Recibir casos desde paciente o MQTT.
- Buscar agentes por servicio usando `DFService`.
- Enviar el caso al agente de triaje.
- Enviar resultados al laboratorio.
- Enviar resultados al medico.
- Enviar diagnostico a farmacia.
- Construir el informe final.

### 9.4 TriajeAgent

Evalua la prioridad del paciente usando signos vitales y sintomas.

Clasificaciones posibles:

- `ROJO`: atencion inmediata.
- `AMARILLO`: atencion prioritaria.
- `VERDE`: atencion ambulatoria.

Ejemplos de factores considerados:

- Fiebre alta.
- Saturacion baja.
- Frecuencia cardiaca elevada.
- Edad avanzada.
- Dolor intenso.
- Dificultad respiratoria.
- Dolor de pecho.

### 9.5 LaboratorioAgent

Genera resultados simulados de laboratorio segun los datos del paciente.

Ejemplos de resultados:

- Leucocitos elevados.
- PCR elevada.
- Panel respiratorio recomendado.
- Hipoxemia.
- Gasometria alterada.

### 9.6 MedicoAgent

Lee el resultado de triaje y laboratorio, y genera un diagnostico probable.

Ejemplo:

```text
insuficiencia respiratoria asociada a infeccion respiratoria probable
```

Tambien indica si el paciente requiere emergencia.

### 9.7 FarmaciaAgent

Lee el diagnostico y las alergias del paciente. Luego genera una recomendacion simulada de tratamiento.

Ejemplo:

```text
oxigenoterapia bajo supervision
antipiretico hospitalario si fiebre persiste
evitar penicilinas si el paciente es alergico
```

## 10. Uso de paginas amarillas en JADE

El proyecto utiliza las paginas amarillas de JADE mediante `DFService`.

Cada agente de servicio se registra con un tipo:

| Agente | Servicio registrado |
|---|---|
| CoordinadorTriajeAgent | `servicio-coordinador-triaje` |
| TriajeAgent | `servicio-triaje` |
| LaboratorioAgent | `servicio-laboratorio` |
| MedicoAgent | `servicio-medico` |
| FarmaciaAgent | `servicio-farmacia` |
| SensorSignosMQTTAgent | `servicio-sensor-mqtt` |

El coordinador no necesita conocer directamente las clases de los otros agentes. Solo busca el servicio requerido y JADE devuelve el agente registrado.

Esto demuestra una caracteristica importante de los sistemas multiagente: los agentes pueden descubrirse dinamicamente.

## 11. Comunicacion entre agentes

La comunicacion se realiza con `ACLMessage`.

El sistema envia objetos Java serializables usando:

```java
message.setContentObject(payload);
```

Y los agentes leen los objetos con:

```java
message.getContentObject();
```

El objeto principal del flujo es `SolicitudMedica`, que viaja por todos los agentes y va acumulando resultados:

- `CasoPaciente`
- `ResultadoTriaje`
- `ResultadoLaboratorio`
- `DiagnosticoMedico`
- `RecomendacionFarmacia`
- `InformeFinal`

## 12. Flujo de funcionamiento

1. El sistema inicia el contenedor JADE.
2. Los agentes se registran en paginas amarillas.
3. `PacienteAgent` crea un caso demo o `SensorSignosMQTTAgent` recibe un caso por MQTT.
4. El caso se envia al `CoordinadorTriajeAgent`.
5. El coordinador busca `servicio-triaje`.
6. `TriajeAgent` calcula la prioridad.
7. El coordinador envia el caso a `LaboratorioAgent`.
8. `LaboratorioAgent` genera resultados simulados.
9. El coordinador envia el caso a `MedicoAgent`.
10. `MedicoAgent` genera diagnostico probable.
11. El coordinador envia el caso a `FarmaciaAgent`.
12. `FarmaciaAgent` genera recomendacion y advertencias.
13. El coordinador construye el informe final.
14. El informe final se devuelve al agente que inicio el caso.

## 13. Integracion MQTT

MQTT se usa para simular sensores o entrada externa de datos medicos.

El agente `SensorSignosMQTTAgent` se conecta al broker:

```text
tcp://broker.hivemq.com:1883
```

Y escucha el topic:

```text
hospital/triaje/signos
```

Cuando llega un mensaje, el agente lo transforma en un `CasoPaciente` y lo incorpora al flujo JADE.

Esto permite demostrar integracion entre sistemas multiagente e IoT.

## 14. Herramienta interactiva de ingreso de pacientes

Se implemento la clase:

```text
pe.edu.fisi.hospital.tools.PacienteMqttInteractivo
```

Esta herramienta permite ingresar datos por consola:

- Nombre
- Edad
- Temperatura
- Saturacion de oxigeno
- Frecuencia cardiaca
- Presion sistolica
- Nivel de dolor
- Sintomas
- Alergias

Luego publica esos datos por MQTT para que el sistema JADE los procese.

Comando:

```powershell
mvn --% compile exec:java -Dexec.mainClass=pe.edu.fisi.hospital.tools.PacienteMqttInteractivo
```

## 15. Caso de prueba usado

Paciente:

```text
Nombre: Ana Torres
Edad: 67
Temperatura: 39.1
Saturacion: 88
Frecuencia cardiaca: 122
Presion sistolica: 94
Dolor: 8
Sintomas: fiebre, tos, dificultad respiratoria, dolor de pecho
Alergias: penicilina
```

Resultado esperado:

```text
Prioridad: ROJO
Estado final: DERIVACION URGENTE
```

El sistema clasifica el caso como urgente por:

- Saturacion critica.
- Fiebre alta.
- Frecuencia cardiaca elevada.
- Dolor intenso.
- Dificultad respiratoria.
- Edad avanzada.

## 16. Ejemplo de informe final generado

```text
=== INFORME FINAL DE TRIAJE ===
Paciente: Ana Torres | edad: 67
Sintomas: fiebre, tos, dificultad respiratoria, dolor de pecho
Alergias: penicilina
Signos: T=39.1 C, SpO2=88%, FC=122, PAS=94, dolor=8/10
Prioridad: ROJO | puntaje: 17
Laboratorio: infeccion respiratoria probable
Medico: insuficiencia respiratoria asociada a infeccion respiratoria probable
Indicacion: Derivar a emergencia, monitorizar oxigenacion y evaluar soporte ventilatorio.
Farmacia: oxigenoterapia bajo supervision; antipiretico hospitalario si fiebre persiste
Estado final: DERIVACION URGENTE
```

## 17. Pruebas unitarias

Se agregaron pruebas unitarias con JUnit 5.

Pruebas implementadas:

- `TriajeLogicTest`
- `FlujoHospitalLogicTest`
- `CasoPacienteTest`

Comando:

```powershell
mvn test
```

Resultado:

```text
Tests run: 4, Failures: 0, Errors: 0
```

## 18. Estructura del proyecto

```text
HospitalTriajeInteligente/
+-- lib/
|   +-- jade.jar
+-- pom.xml
+-- README.md
+-- INFORME.md
+-- src/main/java/pe/edu/fisi/hospital/
|   +-- App.java
|   +-- agents/
|   +-- logic/
|   +-- model/
|   +-- tools/
|   +-- util/
+-- src/test/java/pe/edu/fisi/hospital/
    +-- logic/
    +-- model/
```

## 19. Componentes JADE usados

| Componente | Uso en el proyecto |
|---|---|
| `Agent` | Clase base para todos los agentes. |
| `AgentContainer` | Contenedor donde se ejecutan los agentes. |
| `ProfileImpl` | Configuracion de la plataforma JADE. |
| `DFService` | Registro y busqueda en paginas amarillas. |
| `DFAgentDescription` | Descripcion del agente registrado. |
| `ServiceDescription` | Descripcion del servicio ofrecido. |
| `ACLMessage` | Mensajes entre agentes. |
| `CyclicBehaviour` | Recepcion constante de mensajes. |
| `TickerBehaviour` | Envio periodico o diferido de casos. |

## 20. Conclusiones

El proyecto demuestra que JADE permite construir sistemas multiagente donde cada agente tiene una responsabilidad clara y colabora con otros mediante mensajes. El uso de paginas amarillas facilita que los agentes se descubran dinamicamente sin depender directamente de nombres de clases o referencias fijas.

La integracion con MQTT permite simular escenarios IoT, donde sensores o herramientas externas envian datos hacia el sistema. De esta manera, el proyecto combina agentes inteligentes, comunicacion distribuida y entrada de datos en tiempo real.

El caso del hospital de triaje inteligente es socialmente util porque representa una situacion donde la coordinacion rapida entre areas puede mejorar la atencion inicial de pacientes.

## 21. Limitaciones

- El diagnostico es simulado y no debe usarse en contextos medicos reales.
- Las reglas de triaje son simplificadas.
- El broker MQTT usado es publico, por lo que depende de conexion a internet.
- La GUI usada es la GUI estandar de JADE, no una interfaz grafica medica personalizada.

## 22. Trabajo futuro

- Agregar una interfaz grafica propia para ingresar pacientes.
- Guardar historiales en una base de datos.
- Agregar mas agentes, como ambulancia, camas disponibles o admision.
- Usar un broker MQTT local para evitar depender de internet.
- Agregar reglas medicas mas completas.
- Exportar el informe final a PDF.

## 23. Prompts para generar imagenes con IA

### Imagen 1: Arquitectura general del sistema

```text
Crea una imagen tipo diagrama academico claro y profesional de un sistema multiagente para un hospital de triaje inteligente. Debe mostrar un paciente o sensor IoT enviando datos por MQTT hacia un agente Sensor MQTT. Luego mostrar una plataforma JADE con agentes: Coordinador, Triaje, Laboratorio, Medico y Farmacia. Incluir paginas amarillas JADE como un registro de servicios. Mostrar flechas de comunicacion ACLMessage entre agentes y un informe final al paciente. Estilo limpio, educativo, colores medicos azul, blanco y verde, sin texto pequeno ilegible.
```

### Imagen 2: Flujo del caso medico

```text
Crea una infografia educativa sobre el flujo de un caso medico en un hospital de triaje inteligente. Secuencia: ingreso de paciente, evaluacion de triaje, analisis de laboratorio, diagnostico medico, recomendacion de farmacia, informe final. Representar cada etapa como un bloque conectado por flechas. Estilo moderno, claro, universitario, con iconos medicos simples y colores sobrios.
```

### Imagen 3: Agentes colaborando

```text
Crea una ilustracion conceptual de agentes de software colaborando dentro de una plataforma JADE para resolver un caso de emergencia medica. Cada agente debe representarse como un modulo o asistente digital: Triaje, Laboratorio, Medico, Farmacia y Coordinador. Deben compartir informacion hacia un informe final. Estilo tecnologico, limpio, sin apariencia de ciencia ficcion exagerada, orientado a una presentacion academica.
```

### Imagen 4: Integracion MQTT e IoT

```text
Crea una imagen explicativa donde sensores hospitalarios capturan signos vitales como temperatura, oxigenacion, pulso y presion. Los datos viajan por MQTT hacia un sistema multiagente JADE. Mostrar un broker MQTT en el centro y luego agentes que procesan la informacion. Estilo diagrama tecnico entendible para estudiantes.
```

### Imagen 5: Resultado final del triaje

```text
Crea una imagen tipo dashboard medico academico mostrando un informe final de triaje: prioridad ROJO, signos vitales, diagnostico probable, recomendacion de farmacia y estado final derivacion urgente. Estilo interfaz limpia, profesional, con colores de alerta moderados y sin datos personales reales.
```

## 24. Prompt completo para pedir a GPT que mejore el informe

```text
Actua como redactor academico de ingenieria de software. Mejora y convierte el siguiente informe en un documento formal para un curso de Sistemas Inteligentes. El proyecto se llama HospitalTriajeInteligente y fue desarrollado en Java usando JADE, paginas amarillas con DFService, mensajes ACLMessage, objetos serializables, MQTT con Eclipse Paho, Maven y JUnit.

El sistema simula un hospital de triaje inteligente. Tiene agentes: PacienteAgent, SensorSignosMQTTAgent, CoordinadorTriajeAgent, TriajeAgent, LaboratorioAgent, MedicoAgent y FarmaciaAgent. El coordinador busca servicios en paginas amarillas y envia el caso a cada agente. Cada agente procesa una parte del caso medico y agrega resultados. MQTT permite ingresar datos de pacientes por sensores simulados o consola interactiva.

Incluye secciones: resumen, problema, objetivos, arquitectura, descripcion de agentes, uso de paginas amarillas, comunicacion entre agentes, integracion MQTT, caso de prueba, resultados, pruebas unitarias, conclusiones y trabajo futuro. Agrega lenguaje claro, formal y facil de entender. Tambien sugiere donde insertar imagenes generadas por IA y redacta pies de figura.
```
