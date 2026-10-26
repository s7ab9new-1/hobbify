package app.nearbyhobbies.identity.config;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.*;
import org.springframework.kafka.config.TopicBuilder;
@Configuration
public class KafkaConfiguration {
 @Bean NewTopic identityAccountEventsTopic(){return TopicBuilder.name("identity.account-events").partitions(3).replicas(1).build();}
}
