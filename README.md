# Biblioteca de Notificaciones

Una biblioteca de notificaciones Java extensible e independiente de frameworks que proporciona una interfaz unificada para enviar notificaciones a través de múltiples canales (Email, SMS, Push, Slack) con múltiples proveedores por canal.

---

## Tabla de Contenidos

- [Arquitectura](#arquitectura)
- [Patrones de Diseño](#patrones-de-diseño)
- [Principios SOLID](#principios-solid)
- [Características](#características)
- [Requisitos](#requisitos)
- [Instalación](#instalación)
- [Inicio Rápido](#inicio-rápido)
- [Configuración](#configuración)
- [Envío de Notificaciones](#envío-de-notificaciones)
- [Sistema de Plantillas](#sistema-de-plantillas)
- [Notificaciones Asíncronas](#notificaciones-asíncronas)
- [Políticas de Reintentos](#políticas-de-reintentos)
- [Escuchadores de Eventos](#escuchadores-de-eventos)
- [Validación de Mensajes](#validación-de-mensajes)
- [Manejo de Errores](#manejo-de-errores)
- [Agregar Canales Personalizados](#agregar-canales-personalizados)
- [Ejecutar Pruebas](#ejecutar-pruebas)
- [Docker](#docker)
- [Estructura del Proyecto](#estructura-del-proyecto)

---

## Arquitectura

```
com.notifications
├── core                        # Abstracciones centrales y orquestación
│   ├── NotificationService             # Punto de entrada principal — send, sendAsync, sendBatch, sendTemplated
│   ├── NotificationResult              # Resultado inmutable de una operación de notificación
│   ├── NotificationException           # Excepción tipada con códigos de error y tipos de error
│   └── NotificationEventPublisher      # Sistema de eventos basado en patrón Observador (SENT, FAILED, RETRYING)
│
├── channel                     # Implementaciones de canales
│   ├── NotificationChannel             # Interfaz de canal (send, getChannelName)
│   ├── EmailChannel                    # Canal de email
│   ├── SmsChannel                      # Canal de SMS
│   ├── PushChannel                     # Canal de notificaciones push
│   └── SlackChannel                    # Canal de Slack
│
├── message                     # Tipos de mensajes
│   ├── NotificationMessage             # Interfaz de mensaje (recipient, content, subject, metadata)
│   ├── EmailMessage                    # Mensaje de email con subject, cc, bcc, htmlContent, replyTo
│   ├── SmsMessage                      # Mensaje de SMS con senderId
│   ├── PushMessage                     # Mensaje push con title, imageUrl, badge, sound, data
│   └── SlackMessage                    # Mensaje de Slack con attachments, username, iconEmoji
│
├── provider                    # Implementaciones de proveedores (Patrón Estrategia)
│   ├── NotificationProvider            # Interfaz de proveedor
│   ├── SendGridProvider                # SendGrid para email
│   ├── MailgunProvider                 # Mailgun para email
│   ├── TwilioProvider                  # Twilio para SMS
│   ├── FCMProvider                     # Firebase Cloud Messaging para push
│   └── SlackWebhookProvider            # Webhooks de entrada de Slack
│
├── config                      # Configuración
│   └── NotificationConfig              # Configuración basada en Builder con RetryPolicy
│
├── validator                   # Validación de mensajes
│   ├── MessageValidator                # Interfaz de validador genérico con ValidationResult
│   ├── EmailValidator                  # Validación de email (formato, destinatario, asunto, contenido)
│   ├── SmsValidator                    # Validación de SMS (formato telefónico E.164, longitud del contenido)
│   ├── PushValidator                   # Validación de push (token de dispositivo, título, contenido)
│   └── SlackValidator                  # Validación de Slack (canal, contenido)
│
├── async                       # Soporte asíncrono
│   ├── AsyncNotificationSender         # Remitente asíncrono independiente con CompletableFuture
│   └── RetryPolicy                     # Reintento configurable (retardo fijo, retroceso exponencial)
│
├── template                    # Sistema de plantillas
│   ├── Template                        # Interfaz de plantilla
│   ├── SimpleTemplate                  # Motor de plantillas con sintaxis {{variable}}
│   ├── TemplateRegistry                # Almacenamiento y búsqueda de plantillas
│   └── TemplateMessageFactory          # Crea mensajes tipados a partir de plantillas
│
└── examples                    # Ejemplos de uso
    └── NotificationExamples            # Demostración ejecutable de todas las características
```

---

## Patrones de Diseño

| Patrón | Ubicación | Propósito |
|---------|-------|---------|
| **Estrategia** | Implementaciones de `NotificationProvider` | Los proveedores son estrategias intercambiables detrás de `NotificationChannel` |
| **Builder** | `NotificationConfig.Builder`, `EmailMessage.Builder`, `RetryPolicy.Builder` | Configuración y creación de objetos fluida y tipada de forma segura |
| **Fábrica** | `TemplateMessageFactory`, `NotificationConfig.Builder` | Creación centralizada de mensajes y canales |
| **Observador** | `NotificationEventPublisher` + `NotificationEventListener` | Sistema de eventos desacoplado para notificaciones ENVIADA/FALLIDA/REINTENTANDO |
| **Método Plantilla** | Implementaciones de `NotificationChannel` | Flujo de envío común con delegación a proveedores |

---

## Principios SOLID

| Principio | Aplicación |
|-----------|-------------|
| **Responsabilidad Única** | Cada clase tiene un propósito claro — los canales manejan el enrutamiento, los proveedores manejan las llamadas a la API, los validadores manejan la validación |
| **Abierto/Cerrado** | Se pueden agregar nuevos canales y proveedores sin modificar el código existente (implementar `NotificationChannel` o `NotificationProvider`) |
| **Sustitución de Liskov** | Todas las implementaciones de canal/proveedor son intercambiables a través de sus interfaces |
| **Segregación de Interfaces** | Interfaces pequeñas y enfocadas — `NotificationChannel`, `NotificationProvider`, `NotificationMessage`, `MessageValidator<T>` |
| **Inversión de Dependencia** | `NotificationService` depende de la interfaz `NotificationChannel`, no de implementaciones concretas |

---

## Características

### Obligatorias

- **Independiente de frameworks** — Cero dependencias de Spring, Quarkus, Jakarta EE o cualquier framework
- **Java 21** — Usa hilos virtuales para operaciones asíncronas
- **3+ canales** — Email, SMS, Push, Slack
- **5 proveedores** — SendGrid, Mailgun, Twilio, FCM, Slack Webhooks
- **Patrón Builder** — Todos los mensajes y configuraciones usan builders fluidos
- **134 pruebas unitarias** — JUnit 5 + Mockito

### Opcionales (todas implementadas)

- **Asíncrono con CompletableFuture** — `sendAsync()`, `sendBatch()` con hilos virtuales
- **Sistema de reintentos** — `RetryPolicy` con retroceso exponencial y retardo fijo
- **Validación de mensajes** — Validadores por canal con reporte detallado de errores
- **Sistema de plantillas** — Sintaxis `{{variable}}` con `TemplateRegistry` y `TemplateMessageFactory`
- **Notificación por eventos (Pub/Sub)** — `NotificationEventPublisher` conectado a `NotificationService`
- **Docker** — Dockerfile con build multinivel

---

## Requisitos

- Java 21 o superior
- Maven 3.8 o superior

---

## Instalación

### Desde Maven

```xml
<dependency>
    <groupId>com.notifications</groupId>
    <artifactId>notifications-lib</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Compilar desde el código fuente

```bash
# Usando Maven
mvn clean install

# Usando Maven wrapper (Linux/Mac)
./mvnw clean install

# Usando Maven wrapper (Windows)
mvnw.cmd clean install
```

---

## Inicio Rápido

```java
import com.notifications.config.NotificationConfig;
import com.notifications.core.NotificationService;
import com.notifications.message.EmailMessage;
import com.notifications.core.NotificationResult;

// 1. Configurar el servicio
NotificationConfig config = NotificationConfig.builder()
        .configureEmail("tu-api-key-sendgrid", "de@ejemplo.com", "Tu Aplicación")
        .configureSms("twilio-account-sid", "twilio-auth-token", "+1234567890")
        .configurePush("fcm-server-key", "tu-project-id")
        .build();

// 2. Crear el servicio
NotificationService service = new NotificationService(config);

// 3. Enviar una notificación
EmailMessage email = EmailMessage.builder()
        .recipient("usuario@ejemplo.com")
        .subject("¡Bienvenido!")
        .content("¡Gracias por unirte a nosotros!")
        .build();

NotificationResult result = service.send("EMAIL", email);
System.out.println("Enviado: " + result.isSuccess());
System.out.println("ID: " + result.getNotificationId());
```

---

## Configuración

### Configuración basada en Builder

```java
NotificationConfig config = NotificationConfig.builder()
        .configureEmail("api-key", "de@ejemplo.com", "Mi App")     // Email vía SendGrid
        .configureEmailWithMailgun("key", "domain.com", "de@...")  // Email vía Mailgun
        .configureSms("account-sid", "auth-token", "+1234567890")   // SMS vía Twilio
        .configurePush("fcm-server-key", "project-id")              // Push vía FCM
        .configureSlack("https://hooks.slack.com/...", "#general")  // Webhook de Slack
        .enableAsync(true)                                          // Habilitar soporte asíncrono
        .retryPolicy(RetryPolicy.exponentialBackoff(5, 1000))       // Política de reintentos personalizada
        .build();
```

### Canales Personalizados

```java
NotificationConfig config = NotificationConfig.builder()
        .addChannel(new WhatsAppChannel(new WhatsAppBusinessProvider()))
        .build();
```

---

## Envío de Notificaciones

### Email

```java
EmailMessage email = EmailMessage.builder()
        .recipient("usuario@ejemplo.com")
        .subject("Confirmación de Pedido")
        .content("¡Tu pedido ha sido confirmado!")
        .htmlContent("<h1>¡Gracias!</h1><p>Tu pedido está confirmado.</p>")
        .addCcRecipient("cc@ejemplo.com")
        .addBccRecipient("bcc@ejemplo.com")
        .replyTo("soporte@ejemplo.com")
        .metadata("orderId", "12345")
        .build();

service.send("EMAIL", email);
```

### SMS

```java
SmsMessage sms = SmsMessage.builder()
        .recipient("+15551234567")
        .content("Tu OTP es: 123456")
        .senderId("MiApp")
        .build();

service.send("SMS", sms);
```

### Notificación Push

```java
PushMessage push = PushMessage.builder()
        .recipient("device-token-abc123def456")
        .title("Nuevo Mensaje")
        .content("Tienes un nuevo mensaje de Juan")
        .imageUrl("https://ejemplo.com/imagen.png")
        .clickAction("ABRIR_CHAT")
        .badge(1)
        .sound("default")
        .channel("mensajes")
        .data("chatId", "789")
        .build();

service.send("PUSH", push);
```

### Slack

```java
SlackMessage slack = SlackMessage.builder()
        .channel("#general")
        .content("¡Despliegue completado!")
        .username("DeployBot")
        .iconEmoji(":rocket:")
        .addAttachment(new SlackMessage.SlackAttachment(
                "#00FF00", "Éxito", "Despliegue exitoso", null
        ))
        .build();

service.send("SLACK", slack);
```

---

## Sistema de Plantillas

### Crear y Registrar Plantillas

```java
TemplateRegistry registry = TemplateRegistry.create();
registry.register("bienvenida", "¡Bienvenido {{name}} a {{platform}}!");
registry.register("otp", "Tu OTP es {{code}}. Expira en {{minutes}} minutos.");
registry.register("pedido-confirmado", "Hola {{name}}, tu pedido #{{orderId}} está confirmado.");
```

### Renderizar Plantillas

```java
// Renderizar desde el registro
String text = registry.render("bienvenida", Map.of("name", "Carlos", "platform", "Acme"));
// => "¡Bienvenido Carlos a Acme!"

// Renderizar de forma independiente
SimpleTemplate template = SimpleTemplate.compile("¡Hola {{name}}!");
String result = template.render(Map.of("name", "Mundo"));
// => "¡Hola Mundo!"
```

### Enviar Notificaciones con Plantillas

```java
// Crear mensaje desde una plantilla y enviar en un solo paso
NotificationResult result = service.sendTemplated(
        "EMAIL", registry, "bienvenida", "usuario@ejemplo.com",
        Map.of("name", "Juan", "platform", "Acme")
);

// O crear el mensaje por separado
TemplateMessageFactory factory = TemplateMessageFactory.create(registry);
EmailMessage email = factory.createEmail("bienvenida", "usuario@ejemplo.com",
        Map.of("name", "Juan", "platform", "Acme"));
service.send("EMAIL", email);
```

### Características de las Plantillas

- **Sintaxis de variables**: `{{nombreVariable}}` — cualquier secuencia de caracteres de palabra
- **Variables faltantes**: Se renderizan como cadena vacía (sin error)
- **Plantillas con nombre**: Las plantillas pueden tener nombres para búsqueda en el registro
- **Fábrica tipada**: `TemplateMessageFactory` crea mensajes tipados (`EmailMessage`, `SmsMessage`, `PushMessage`, `SlackMessage`)
- **Asunto/contenido separados**: Para emails, usar diferentes plantillas para el asunto y el cuerpo

---

## Notificaciones Asíncronas

### Envío Asíncrono Individual

```java
CompletableFuture<NotificationResult> future = service.sendAsync("EMAIL", email);
future.thenAccept(result -> {
    System.out.println("Envío asíncrono completado: " + result.isSuccess());
});
```

### Envío Asíncrono por Lotes

```java
List<NotificationService.NotificationRequest> requests = List.of(
        new NotificationService.NotificationRequest("EMAIL", email1),
        new NotificationService.NotificationRequest("SMS", sms1),
        new NotificationService.NotificationRequest("PUSH", push1)
);

List<CompletableFuture<NotificationResult>> futures = service.sendBatch(requests);
CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
```

### Remitente Asíncrono Independiente

```java
AsyncNotificationSender sender = new AsyncNotificationSender();
sender.onSuccess(result -> System.out.println("¡Enviado!"))
       .onError(error -> System.err.println("Falló: " + error.getMessage()));

sender.sendAsync("EMAIL", email, (channel, message) -> {
    // Lógica de envío personalizada
    return service.send(channel, message);
});
sender.shutdown();
```

---

## Políticas de Reintentos

### Políticas Integradas

```java
// Predeterminada: 3 intentos, retroceso exponencial comenzando en 1000ms
RetryPolicy defaultPolicy = RetryPolicy.defaultPolicy();

// Retroceso exponencial: 5 intentos, retardo inicial 1000ms, multiplicador 2x
RetryPolicy exponential = RetryPolicy.exponentialBackoff(5, 1000);

// Retardo fijo: 3 intentos, 500ms entre cada uno
RetryPolicy fixed = RetryPolicy.fixedDelay(3, 500);

// Sin reintentos: intento único
RetryPolicy noRetry = RetryPolicy.noRetry();
```

### Política de Reintentos Personalizada

```java
RetryPolicy custom = RetryPolicy.builder()
        .maxAttempts(10)
        .initialDelayMillis(500)
        .maxDelayMillis(10000)    // Límite para retroceso exponencial
        .backoffMultiplier(2.5)
        .exponentialBackoff(true)
        .build();
```

### Usar en Configuración

```java
NotificationConfig config = NotificationConfig.builder()
        .configureEmail("key", "de@ejemplo.com", "App")
        .retryPolicy(RetryPolicy.exponentialBackoff(5, 1000))
        .build();
```

O con la API heredada (aún compatible):

```java
NotificationConfig config = NotificationConfig.builder()
        .configureEmail("key", "de@ejemplo.com", "App")
        .defaultRetryAttempts(5)
        .defaultRetryDelayMillis(1000)
        .build();
```

---

## Escuchadores de Eventos

`NotificationService` lanza eventos automáticamente a través de `NotificationEventPublisher`:

```java
service.getEventPublisher().addListener(new NotificationEventPublisher.NotificationEventListener() {
    @Override
    public void onNotificationSent(NotificationEventPublisher.NotificationEvent event) {
        System.out.println("Notificación enviada: " + event.notificationId()
                + " vía " + event.channel());
    }

    @Override
    public void onNotificationFailed(NotificationEventPublisher.NotificationEvent event) {
        System.err.println("Notificación fallida: " + event.errorMessage()
                + " en canal " + event.channel());
    }

    @Override
    public void onNotificationRetrying(NotificationEventPublisher.NotificationEvent event) {
        System.out.println("Reintentando: intento " + event.attemptNumber()
                + " para " + event.channel());
    }
});
```

### Tipos de Eventos

| Evento | Cuándo | Campos |
|-------|------|--------|
| `SENT` | Notificación entregada exitosamente | notificationId, channel, provider, recipient, attemptNumber |
| `FAILED` | Se agotaron todos los intentos de reintento | channel, recipient, errorMessage, attemptNumber |
| `RETRYING` | Antes de reintentar tras un fallo | channel, recipient, errorMessage, attemptNumber |

---

## Validación de Mensajes

### Validadores por Canal

```java
EmailValidator emailValidator = new EmailValidator();
SmsValidator smsValidator = new SmsValidator();
PushValidator pushValidator = new PushValidator();
SlackValidator slackValidator = new SlackValidator();
```

### Validar Antes de Enviar

```java
EmailMessage email = EmailMessage.builder()
        .recipient("usuario@ejemplo.com")
        .subject("Prueba")
        .content("Hola")
        .build();

MessageValidator<EmailMessage> validator = new EmailValidator();
if (validator.isValid(email)) {
    service.send("EMAIL", email);
} else {
    MessageValidator.ValidationResult result = validator.validate(email);
    System.out.println("Errores: " + result.getErrors());
}
```

### Reglas de Validación

| Canal | Reglas |
|---------|-------|
| **Email** | El destinatario debe tener formato válido, asunto requerido, contenido requerido |
| **SMS** | El teléfono debe estar en formato E.164 (`+1234567890`), contenido requerido, máximo 1600 caracteres |
| **Push** | Token de dispositivo requerido, título requerido, contenido requerido |
| **Slack** | Canal requerido (comienza con `#` o `@`), contenido requerido |

---

## Manejo de Errores

### Tipos de Excepciones

```java
try {
    service.send("EMAIL", email);
} catch (NotificationException e) {
    System.err.println("Código de Error: " + e.getErrorCode());
    System.err.println("Tipo de Error: " + e.getErrorType());
    System.err.println("Canal: " + e.getChannel());
    System.err.println("Mensaje: " + e.getMessage());
    if (e.getCause() != null) {
        System.err.println("Causa Raíz: " + e.getCause().getMessage());
    }
}
```

### Tipos de Error

| Tipo de Error | Descripción |
|------------|-------------|
| `VALIDATION_ERROR` | Datos del mensaje inválidos (destinatario, contenido, etc.) |
| `PROVIDER_ERROR` | Error de la API del proveedor o se agotaron todos los reintentos |
| `CONFIGURATION_ERROR` | Configuración faltante o inválida (canal no encontrado, etc.) |
| `NETWORK_ERROR` | Problemas de conectividad de red o reintento interrumpido |
| `TIMEOUT_ERROR` | Tiempo de espera de la solicitud agotado |
| `UNKNOWN_ERROR` | Errores inesperados |

### Códigos de Error

| Código | Descripción |
|------|-------------|
| `CHANNEL_NOT_FOUND` | El canal solicitado no está configurado |
| `MAX_RETRIES_EXCEEDED` | Se agotaron todos los intentos de reintento |
| `RETRY_INTERRUPTED` | La espera del reintento fue interrumpida |
| `PROVIDER_ERROR` | Error a nivel de proveedor |
| `VALIDATION_ERROR` | La validación del mensaje falló |

---

## Callbacks

### Callbacks de Éxito y Error

```java
service.onSuccess(result -> {
    System.out.println("Notificación enviada: " + result.getNotificationId());
});

service.onError((result, error) -> {
    System.err.println("Notificación fallida: " + error.getMessage());
});
```

---

## Agregar Canales Personalizados

### 1. Crear un Tipo de Mensaje

```java
public class WhatsAppMessage implements NotificationMessage {
    private final String recipient;
    private final String content;
    private final Map<String, Object> metadata;

    // Constructor, getters, validación

    public static Builder builder() { return new Builder(); }
}
```

### 2. Crear un Proveedor

```java
public class WhatsAppBusinessProvider implements NotificationProvider {
    @Override
    public String getProviderName() { return "WhatsApp Business"; }

    @Override
    public String getProviderType() { return "WHATSAPP"; }

    @Override
    public NotificationResult send(String recipient, String subject,
                                   String content, Map<String, Object> options)
            throws NotificationException {
        // Implementar llamada a la API
        return NotificationResult.success("WHATSAPP", getProviderName());
    }
}
```

### 3. Crear un Canal

```java
public class WhatsAppChannel implements NotificationChannel {
    private final NotificationProvider provider;

    public WhatsAppChannel(NotificationProvider provider) {
        this.provider = provider;
    }

    @Override
    public String getChannelName() { return "WHATSAPP"; }

    @Override
    public NotificationResult send(NotificationMessage message)
            throws NotificationException {
        WhatsAppMessage whatsappMsg = (WhatsAppMessage) message;
        return provider.send(whatsappMsg.getRecipient(), null,
                whatsappMsg.getContent(), Map.of());
    }
}
```

### 4. Registrar y Usar

```java
NotificationConfig config = NotificationConfig.builder()
        .addChannel(new WhatsAppChannel(new WhatsAppBusinessProvider()))
        .build();

NotificationService service = new NotificationService(config);
service.send("SLACK", whatsappMessage);
```

---

## Proveedores Soportados

| Canal | Proveedor | Estado |
|---------|----------|--------|
| Email | SendGrid | Soportado |
| Email | Mailgun | Soportado |
| SMS | Twilio | Soportado |
| Push | Firebase Cloud Messaging (FCM) | Soportado |
| Slack | Slack Webhooks | Soportado |

---

## Ejecutar Pruebas

```bash
# Ejecutar todas las pruebas
mvn test

# Ejecutar con reporte de cobertura
mvn test jacoco:report
# Abrir target/site/jacoco/index.html

# Ejecutar una clase de prueba específica
mvn test -Dtest=NotificationServiceMockTest
```

### Categorías de Pruebas

| Clase de Prueba | Pruebas | Descripción |
|------------|-------|-------------|
| `NotificationServiceTest` | 10 | Pruebas de integración con proveedores reales (simulados) |
| `NotificationServiceMockTest` | 14 | Pruebas unitarias con mocks de Mockito |
| `MainTest` | 7 | Pruebas de extremo a extremo: configuración, envío, plantillas, eventos, seguridad de nulos |
| `TemplateTest` | 29 | Motor de plantillas, registro, fábrica |
| `ChannelTest` | 14 | Validación y enrutamiento de canales |
| `ValidatorTest` | 19 | Reglas de validación de mensajes |
| `MessageTest` | 15 | Builders de mensajes e igualdad |
| `ProviderTest` | 16 | Implementaciones de proveedores |
| `AsyncTest` | 10 | Remitente asíncrono y políticas de reintento |

### Cobertura

| Paquete | Instrucciones | Ramas |
|---------|-------------|----------|
| async | 97% | 87% |
| template | 90% | 94% |
| validator | 87% | 71% |
| core | 81% | 58% |
| config | 80% | 75% |
| message | 78% | 30% |
| channel | 58% | 35% |
| provider | 51% | 48% |

---

## Ejecutar Ejemplos

```bash
# Usando Maven
mvn compile exec:java -Dexec.mainClass="com.notifications.examples.NotificationExamples"

# Usando JAR fat
mvn clean package -DskipTests
java -jar target/notifications-lib-1.0.0.jar
```

---

## Docker

```bash
# Construir la imagen
docker build -t notifications-lib .

# Ejecutar ejemplos
docker run notifications-lib
```

> **Nota**: Docker requiere WSL2 en Windows. Instalar con `wsl --install` en un PowerShell elevado y reiniciar.

---

## Estructura del Proyecto

```
notifications-lib/
├── src/
│   ├── main/java/com/notifications/   # 33 archivos fuente
│   │   ├── core/                       # NotificationService, Result, Exception, EventPublisher
│   │   ├── channel/                    # 4 implementaciones de canales
│   │   ├── message/                    # 4 tipos de mensajes
│   │   ├── provider/                   # 5 implementaciones de proveedores
│   │   ├── config/                     # NotificationConfig con Builder
│   │   ├── validator/                  # 4 validadores + interfaz
│   │   ├── async/                      # AsyncNotificationSender + RetryPolicy
│   │   ├── template/                   # Motor de plantillas + registro + fábrica
│   │   └── examples/                   # Demostración ejecutable
│   └── test/java/com/notifications/   # 9 archivos de prueba, 134 pruebas
├── pom.xml                             # Configuración Maven: Java 21, JaCoCo, plugin shade
├── Dockerfile                          # Build Docker multinivel
├── .dockerignore
├── .gitignore
├── mvnw / mvnw.cmd                     # Maven wrapper
└── README.md                           # Este archivo
```

---

## Stack Tecnológico

| Tecnología | Versión | Propósito |
|------------|---------|---------|
| Java | 21 | Lenguaje, hilos virtuales |
| Maven | 3.8+ | Herramienta de compilación |
| JUnit 5 | 5.10.1 | Framework de pruebas |
| Mockito | 5.7.0 | Framework de mocks |
| SLF4J | 2.0.9 | Fachada de registro |
| JaCoCo | 0.8.11 | Cobertura de código |
| Maven Shade | 3.5.1 | Empaquetado JAR fat |

---

## Mejores Prácticas de Seguridad

1. **Nunca hardcodear credenciales** — Usar variables de bóveda seguras o entorno
2. **Usar rotación de API keys** — Rotar regularmente las API keys
3. **Validar entradas** — Siempre validar los datos del mensaje antes de enviar
4. **Usar HTTPS** — Asegurar que todas las llamadas a la API de proveedores usen HTTPS
5. **Implementar límite de velocidad** — Prevenir el abuso del sistema de notificaciones

---

## Licencia

Licencia MIT

---

## Asistencia IA

Esta biblioteca fue desarrollada con la asistencia de **Claude (Anthropic)** a través de OpenCode. La IA ayudó con:

- Diseño de arquitectura y selección de patrones
- Implementación y refactorización de código
- Diseño de casos de prueba y análisis de cobertura
- Detección y corrección de errores (configuración del publicador de eventos, integración de políticas de reintento, seguridad de nulos)
- Estructura y completitud de la documentación

Las decisiones de diseño principales fueron tomadas por el desarrollador, con la IA proporcionando sugerencias e implementaciones para código repetitivo, escenarios de prueba y mejores prácticas.
