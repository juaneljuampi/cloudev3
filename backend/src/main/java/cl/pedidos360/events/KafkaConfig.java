package cl.pedidos360.events;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {
  @Bean NewTopic created(@Value("${app.kafka.topics.created}") String name,
      @Value("${app.kafka.partitions:3}") int partitions,
      @Value("${app.kafka.replicas:3}") short replicas) {
    return TopicBuilder.name(name).partitions(partitions).replicas(replicas)
        .config("retention.ms","86400000").config("cleanup.policy","delete").build();
  }
  @Bean NewTopic status(@Value("${app.kafka.topics.status}") String name,
      @Value("${app.kafka.partitions:3}") int partitions,
      @Value("${app.kafka.replicas:3}") short replicas) {
    return TopicBuilder.name(name).partitions(partitions).replicas(replicas)
        .config("retention.ms","604800000").config("cleanup.policy","delete").build();
  }
  @Bean NewTopic dlq(@Value("${app.kafka.topics.dlq}") String name,
      @Value("${app.kafka.partitions:3}") int partitions,
      @Value("${app.kafka.replicas:3}") short replicas) {
    return TopicBuilder.name(name).partitions(partitions).replicas(replicas)
        .config("retention.ms","604800000").config("cleanup.policy","delete").build();
  }
}
