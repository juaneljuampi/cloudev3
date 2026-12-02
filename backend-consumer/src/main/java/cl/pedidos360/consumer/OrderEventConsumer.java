package cl.pedidos360.consumer;

import cl.pedidos360.events.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventConsumer {
  private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

  @KafkaListener(topics = "${app.kafka.topics.created}", groupId = "pedidos-analitica")
  public void onCreated(OrderEvent event) {
    process(event, "creacion");
  }

  @KafkaListener(topics = "${app.kafka.topics.status}", groupId = "pedidos-analitica")
  public void onStatus(OrderEvent event) {
    process(event, "cambio de estado");
  }

  private void process(OrderEvent event, String flow) {
    if (event == null || event.pedidoId() == null || event.cliente() == null
        || event.producto() == null || event.cantidad() < 1 || event.total() == null) {
      throw new IllegalArgumentException("Evento de pedido incompleto en flujo " + flow);
    }
    log.info("Evento Kafka procesado: flujo={}, pedidoId={}, estado={}",
        flow, event.pedidoId(), event.estado());
  }
}
