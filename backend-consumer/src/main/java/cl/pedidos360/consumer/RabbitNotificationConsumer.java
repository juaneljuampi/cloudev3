package cl.pedidos360.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RabbitNotificationConsumer {
  private static final Logger log = LoggerFactory.getLogger(RabbitNotificationConsumer.class);

  @RabbitListener(queues = "pedidos.notificaciones")
  public void receive(String message) {
    if (message == null || message.isBlank()) {
      throw new IllegalArgumentException("Mensaje de notificacion vacio");
    }
    log.info("Notificacion RabbitMQ procesada: {}", message);
  }
}
