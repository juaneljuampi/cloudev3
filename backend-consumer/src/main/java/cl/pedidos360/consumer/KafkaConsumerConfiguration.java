package cl.pedidos360.consumer;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConsumerConfiguration {
  @Bean
  DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<Object, Object> template,
      @Value("${app.kafka.topics.dlq}") String dlq) {
    var recoverer = new DeadLetterPublishingRecoverer(template,
        (record, exception) -> new TopicPartition(dlq, record.partition()));
    return new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 2));
  }

  @Bean
  NewTopic dlqTopic(@Value("${app.kafka.topics.dlq}") String name,
      @Value("${app.kafka.partitions:3}") int partitions,
      @Value("${app.kafka.replicas:3}") short replicas) {
    return TopicBuilder.name(name).partitions(partitions).replicas(replicas)
        .config("retention.ms", "604800000").config("cleanup.policy", "delete").build();
  }
}
