package com.notifications.examples;

import com.notifications.async.AsyncNotificationSender;
import com.notifications.async.RetryPolicy;
import com.notifications.channel.EmailChannel;
import com.notifications.channel.SmsChannel;
import com.notifications.channel.PushChannel;
import com.notifications.config.NotificationConfig;
import com.notifications.core.NotificationEventPublisher;
import com.notifications.core.NotificationException;
import com.notifications.core.NotificationResult;
import com.notifications.core.NotificationService;
import com.notifications.message.EmailMessage;
import com.notifications.message.SmsMessage;
import com.notifications.message.PushMessage;
import com.notifications.provider.SendGridProvider;
import com.notifications.provider.TwilioProvider;
import com.notifications.provider.FCMProvider;
import com.notifications.template.SimpleTemplate;
import com.notifications.template.TemplateRegistry;
import com.notifications.template.TemplateMessageFactory;
import com.notifications.validator.EmailValidator;
import com.notifications.validator.SmsValidator;
import com.notifications.validator.PushValidator;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class NotificationExamples {

    public static void main(String[] args) {
        System.out.println("=== Ejemplos de la Biblioteca de Notificaciones ===\n");

        example1_BasicEmailNotification();
        example2_MultipleChannels();
        example3_AsyncNotification();
        example4_BatchNotifications();
        example5_ErrorHandling();
        example6_EventListener();
        example7_WithRetryPolicy();
        example8_MessageValidation();
        example9_Templates();
    }

    private static void example1_BasicEmailNotification() {
        System.out.println("--- Ejemplo 1: Notificación Básica por Email ---");

        NotificationConfig config = NotificationConfig.builder()
                .configureEmail("sg-api-key-12345", "noreply@example.com", "My App")
                .build();

        NotificationService service = new NotificationService(config);

        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Bienvenido a Nuestra Plataforma")
                .content("¡Gracias por unirte a nosotros!")
                .build();

        try {
            NotificationResult result = service.send("EMAIL", email);
            System.out.println("Email enviado exitosamente: " + result.isSuccess());
            System.out.println("Proveedor: " + result.getProvider());
        } catch (NotificationException e) {
            System.err.println("Falló al enviar email: " + e.getMessage());
        }

        System.out.println();
    }

    private static void example2_MultipleChannels() {
        System.out.println("--- Ejemplo 2: Múltiples Canales ---");

        NotificationConfig config = NotificationConfig.builder()
                .configureEmail("sg-api-key-12345", "noreply@example.com", "My App")
                .configureSms("AC1234567890", "auth-token-xyz", "+1234567890")
                .configurePush("fcm-server-key-abc", "my-project-id")
                .build();

        NotificationService service = new NotificationService(config);

        // Enviar email
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Confirmación de Pedido")
                .content("¡Tu pedido ha sido confirmado!")
                .build();

        // Enviar SMS
        SmsMessage sms = SmsMessage.builder()
                .recipient("+15551234567")
                .content("Tu OTP es: 123456")
                .senderId("MyApp")
                .build();

        // Enviar Push
        PushMessage push = PushMessage.builder()
                .recipient("device-token-abc123def456")
                .title("Nuevo Mensaje")
                .content("Tienes un nuevo mensaje de Juan")
                .clickAction("OPEN_CHAT")
                .build();

        try {
            NotificationResult emailResult = service.send("EMAIL", email);
            System.out.println("Email enviado: " + emailResult.isSuccess());

            NotificationResult smsResult = service.send("SMS", sms);
            System.out.println("SMS enviado: " + smsResult.isSuccess());

            NotificationResult pushResult = service.send("PUSH", push);
            System.out.println("Push enviado: " + pushResult.isSuccess());
        } catch (NotificationException e) {
            System.err.println("Notificación fallida: " + e.getMessage());
        }

        System.out.println();
    }

    private static void example3_AsyncNotification() {
        System.out.println("--- Ejemplo 3: Notificación Asíncrona ---");

        NotificationConfig config = NotificationConfig.builder()
                .configureEmail("sg-api-key-12345", "noreply@example.com", "My App")
                .build();

        NotificationService service = new NotificationService(config);

        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Prueba Asíncrona")
                .content("Esta es una notificación asíncrona")
                .build();

        CompletableFuture<NotificationResult> future = service.sendAsync("EMAIL", email);

        future.thenAccept(result -> {
            System.out.println("Email asíncrono enviado: " + result.isSuccess());
        }).exceptionally(throwable -> {
            System.err.println("Email asíncrono falló: " + throwable.getMessage());
            return null;
        });

        // Esperar a que la operación asíncrona se complete
        future.join();
        service.shutdown();

        System.out.println();
    }

    private static void example4_BatchNotifications() {
        System.out.println("--- Ejemplo 4: Notificaciones por Lotes ---");

        NotificationConfig config = NotificationConfig.builder()
                .configureEmail("sg-api-key-12345", "noreply@example.com", "My App")
                .build();

        NotificationService service = new NotificationService(config);

        List<NotificationService.NotificationRequest> requests = List.of(
                new NotificationService.NotificationRequest("EMAIL",
                        EmailMessage.builder()
                                .recipient("user1@example.com")
                                .subject("Email Lote 1")
                                .content("Mensaje 1")
                                .build()),
                new NotificationService.NotificationRequest("EMAIL",
                        EmailMessage.builder()
                                .recipient("user2@example.com")
                                .subject("Email Lote 2")
                                .content("Mensaje 2")
                                .build()),
                new NotificationService.NotificationRequest("EMAIL",
                        EmailMessage.builder()
                                .recipient("user3@example.com")
                                .subject("Email Lote 3")
                                .content("Mensaje 3")
                                .build())
        );

        List<CompletableFuture<NotificationResult>> futures = service.sendBatch(requests);

        // Esperar a que todas se completen
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        System.out.println("Notificaciones por lotes enviadas: " + futures.size());
        service.shutdown();

        System.out.println();
    }

    private static void example5_ErrorHandling() {
        System.out.println("--- Ejemplo 5: Manejo de Errores ---");

        NotificationConfig config = NotificationConfig.builder()
                .configureEmail("sg-api-key-12345", "noreply@example.com", "My App")
                .build();

        NotificationService service = new NotificationService(config);

        // Intentar enviar a un email inválido
        EmailMessage invalidEmail = EmailMessage.builder()
                .recipient("invalid-email")
                .subject("Test")
                .content("Esto debería fallar")
                .build();

        try {
            service.send("EMAIL", invalidEmail);
        } catch (NotificationException e) {
            System.err.println("Error esperado capturado:");
            System.err.println("  Código de Error: " + e.getErrorCode());
            System.err.println("  Tipo de Error: " + e.getErrorType());
            System.err.println("  Canal: " + e.getChannel());
            System.err.println("  Mensaje: " + e.getMessage());
        }

        // Intentar usar un canal inexistente
        try {
            service.send("WHATSAPP", EmailMessage.builder()
                    .recipient("test@example.com")
                    .subject("Test")
                    .content("Test")
                    .build());
        } catch (NotificationException e) {
            System.err.println("\nError de canal no encontrado:");
            System.err.println("  Código de Error: " + e.getErrorCode());
            System.err.println("  Mensaje: " + e.getMessage());
        }

        service.shutdown();

        System.out.println();
    }

    private static void example6_EventListener() {
        System.out.println("--- Ejemplo 6: Escuchador de Eventos ---");

        NotificationConfig config = NotificationConfig.builder()
                .configureEmail("sg-api-key-12345", "noreply@example.com", "My App")
                .build();

        NotificationService service = new NotificationService(config);

        // Registrar escuchador de eventos en el servicio
        service.getEventPublisher().addListener(
                new NotificationEventPublisher.NotificationEventListener() {
                    @Override
                    public void onNotificationSent(NotificationEventPublisher.NotificationEvent event) {
                        System.out.println("Evento: Notificación enviada vía " + event.channel() +
                                " a " + event.recipient() + " (ID: " + event.notificationId() + ")");
                    }

                    @Override
                    public void onNotificationFailed(NotificationEventPublisher.NotificationEvent event) {
                        System.out.println("Evento: Notificación fallida vía " + event.channel() +
                                ", error: " + event.errorMessage());
                    }

                    @Override
                    public void onNotificationRetrying(NotificationEventPublisher.NotificationEvent event) {
                        System.out.println("Evento: Reintentando notificación (intento " +
                                event.attemptNumber() + ")");
                    }
                });

        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Prueba de Eventos")
                .content("Esto dispara eventos")
                .build();

        try {
            service.send("EMAIL", email);
        } catch (NotificationException e) {
            System.err.println("Falló: " + e.getMessage());
        }

        service.shutdown();

        System.out.println();
    }

    private static void example7_WithRetryPolicy() {
        System.out.println("--- Ejemplo 7: Política de Reintentos ---");

        RetryPolicy policy = RetryPolicy.exponentialBackoff(3, 1000);
        System.out.println("Máximo de intentos: " + policy.getMaxAttempts());
        System.out.println("Retardo inicial: " + policy.getInitialDelayMillis() + "ms");
        System.out.println("Retardo para intento 1: " + policy.getDelayForAttempt(1) + "ms");
        System.out.println("Retardo para intento 2: " + policy.getDelayForAttempt(2) + "ms");
        System.out.println("Retardo para intento 3: " + policy.getDelayForAttempt(3) + "ms");

        RetryPolicy fixedPolicy = RetryPolicy.fixedDelay(5, 500);
        System.out.println("\nPolítica de retardo fijo:");
        System.out.println("Máximo de intentos: " + fixedPolicy.getMaxAttempts());
        System.out.println("Retardo para cualquier intento: " + fixedPolicy.getDelayForAttempt(1) + "ms");

        System.out.println();
    }

    private static void example8_MessageValidation() {
        System.out.println("--- Ejemplo 8: Validación de Mensajes ---");

        EmailValidator emailValidator = new EmailValidator();
        SmsValidator smsValidator = new SmsValidator();
        PushValidator pushValidator = new PushValidator();

        // Email válido
        EmailMessage validEmail = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .build();
        System.out.println("Email válido: " + emailValidator.isValid(validEmail));

        // Email inválido
        EmailMessage invalidEmail = EmailMessage.builder()
                .recipient("invalid-email")
                .subject("Test")
                .content("Hello")
                .build();
        var emailResult = emailValidator.validate(invalidEmail);
        System.out.println("Email inválido válido: " + emailResult.isValid());
        System.out.println("Errores de email: " + emailResult.getErrors());

        // SMS válido
        SmsMessage validSms = SmsMessage.builder()
                .recipient("+15551234567")
                .content("Hello")
                .build();
        System.out.println("\nSMS válido: " + smsValidator.isValid(validSms));

        // SMS inválido
        SmsMessage invalidSms = SmsMessage.builder()
                .recipient("123456")
                .content("")
                .build();
        var smsResult = smsValidator.validate(invalidSms);
        System.out.println("SMS inválido válido: " + smsResult.isValid());
        System.out.println("Errores de SMS: " + smsResult.getErrors());

        // Push válido
        PushMessage validPush = PushMessage.builder()
                .recipient("device-token-abc123def456ghi789")
                .title("Test")
                .content("Hello")
                .build();
        System.out.println("\nPush válido: " + pushValidator.isValid(validPush));

        System.out.println();
    }

    private static void example9_Templates() {
        System.out.println("--- Ejemplo 9: Sistema de Plantillas ---");

        TemplateRegistry registry = TemplateRegistry.create();
        registry.register("bienvenida", "¡Bienvenido {{name}} a {{platform}}!");
        registry.register("otp", "Tu OTP es {{code}}. Expira en {{minutes}} minutos.");
        registry.register("pedido-confirmado", "Hola {{name}}, tu pedido #{{orderId}} ha sido confirmado.");

        // Renderizar plantilla independiente
        SimpleTemplate template = SimpleTemplate.compile("Hello {{name}}!");
        System.out.println("Renderizado independiente: " + template.render(Map.of("name", "Mundo")));

        // Renderizar desde el registro
        System.out.println("Renderizado desde registro: " + registry.render("bienvenida",
                Map.of("name", "Carlos", "platform", "Acme")));

        System.out.println("Renderizado OTP: " + registry.render("otp",
                Map.of("code", "654321", "minutes", "5")));

        // Enviar email con plantilla
        NotificationConfig config = NotificationConfig.builder()
                .configureEmail("sg-api-key-12345", "noreply@example.com", "My App")
                .build();

        NotificationService service = new NotificationService(config);

        try {
            NotificationResult result = service.sendTemplated("EMAIL", registry, "bienvenida",
                    "user@example.com", Map.of("name", "Juan", "platform", "Acme"));
            System.out.println("Email con plantilla enviado: " + result.isSuccess());
        } catch (NotificationException e) {
            System.err.println("Falló: " + e.getMessage());
        }

        // Enviar vía fábrica
        TemplateMessageFactory factory = TemplateMessageFactory.create(registry);
        EmailMessage email = factory.createEmail("bienvenida", "user@example.com",
                Map.of("name", "Pedro", "platform", "Acme"));
        System.out.println("Asunto del email de fábrica: " + email.getSubject());
        System.out.println("Contenido del email de fábrica: " + email.getContent());

        service.shutdown();

        System.out.println();
    }
}
