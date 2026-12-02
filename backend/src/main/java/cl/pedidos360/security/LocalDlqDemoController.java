package cl.pedidos360.security;

import cl.pedidos360.events.OrderEvent;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/** Sends deliberately invalid local messages to demonstrate Kafka and RabbitMQ dead letters. */
@RestController
@Profile("local")
public class LocalDlqDemoController {
  private final KafkaTemplate<String, OrderEvent> kafka;
  private final RabbitTemplate rabbit;
  private final String createdTopic;

  public LocalDlqDemoController(KafkaTemplate<String, OrderEvent> kafka, RabbitTemplate rabbit,
      @Value("${app.kafka.topics.created}") String createdTopic) {
    this.kafka = kafka;
    this.rabbit = rabbit;
    this.createdTopic = createdTopic;
  }

  @PostMapping("/api/dev/dlq-test")
  public Map<String, String> sendInvalidMessages() {
    var invalid = new OrderEvent(null, null, "Pedido DLQ de prueba", 0,
        BigDecimal.ZERO, "INVALIDO", Instant.now());
    kafka.send(createdTopic, "dlq-demo", invalid);
    rabbit.convertAndSend("pedidos.exchange", "pedido.creado", " ");
    return Map.of("resultado", "mensajes invalidos enviados", "kafkaTopic", createdTopic,
        "rabbitQueue", "pedidos.notificaciones");
  }
}
