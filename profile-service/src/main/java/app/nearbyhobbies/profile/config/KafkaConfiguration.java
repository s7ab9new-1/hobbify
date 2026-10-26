package app.nearbyhobbies.profile.config;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.*;
import org.springframework.kafka.config.TopicBuilder;
@Configuration
public class KafkaConfiguration {
 @Bean NewTopic profileEventsTopic(){return TopicBuilder.name("profile.profile-events").partitions(3).replicas(1).build();}
}
