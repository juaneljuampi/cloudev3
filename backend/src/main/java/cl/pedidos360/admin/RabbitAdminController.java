package cl.pedidos360.admin;

import java.util.Map;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/admin/rabbit") @Profile("admin")
public class RabbitAdminController {
  private final RabbitAdmin admin;
  public RabbitAdminController(RabbitAdmin admin){this.admin=admin;}
  @PostMapping("/queues") public Map<String,String> createQueue(@RequestBody QueueRequest r){admin.declareQueue(QueueBuilder.durable(r.name()).quorum().build());return Map.of("resultado","cola quorum creada","nombre",r.name());}
  @DeleteMapping("/queues/{name}") public Map<String,String> deleteQueue(@PathVariable String name){admin.deleteQueue(name);return Map.of("resultado","cola eliminada","nombre",name);}
  @PostMapping("/exchanges") public Map<String,String> createExchange(@RequestBody ExchangeRequest r){String type=r.type()==null?"direct":r.type().toLowerCase();admin.declareExchange(switch(type){case "topic"->new TopicExchange(r.name());case "fanout"->new FanoutExchange(r.name());default->new DirectExchange(r.name());});return Map.of("resultado","exchange creado","nombre",r.name());}
  @DeleteMapping("/exchanges/{name}") public Map<String,String> deleteExchange(@PathVariable String name){admin.deleteExchange(name);return Map.of("resultado","exchange eliminado","nombre",name);}
  @PostMapping("/bindings") public Map<String,String> bind(@RequestBody BindingRequest r){admin.declareBinding(binding(r.queue(),r.exchange(),r.routingKey()));return Map.of("resultado","binding creado");}
  @DeleteMapping("/bindings") public Map<String,String> unbind(@RequestParam String queue,@RequestParam String exchange,@RequestParam String routingKey){admin.removeBinding(binding(queue,exchange,routingKey));return Map.of("resultado","binding eliminado");}
  private Binding binding(String queue,String exchange,String routingKey){return new Binding(queue,Binding.DestinationType.QUEUE,exchange,routingKey,Map.of());}
  public record QueueRequest(String name){}
  public record ExchangeRequest(String name,String type){}
  public record BindingRequest(String queue,String exchange,String routingKey){}
}
