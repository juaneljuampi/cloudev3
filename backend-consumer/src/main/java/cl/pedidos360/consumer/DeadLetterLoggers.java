package cl.pedidos360.consumer;

import cl.pedidos360.events.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class DeadLetterLoggers {
  private static final Logger log = LoggerFactory.getLogger(DeadLetterLoggers.class);

  @KafkaListener(topics = "${app.kafka.topics.dlq}", groupId = "pedidos-dlq-logger")
  public void logKafkaFailure(OrderEvent payload) {
    log.error("Mensaje recibido en Kafka DLQ: {}", payload);
  }

  @RabbitListener(queues = "pedidos.notificaciones.dlq")
  public void logRabbitFailure(String payload) {
    log.error("Mensaje recibido en RabbitMQ DLQ pedidos.notificaciones.dlq: {}", payload);
  }
}
