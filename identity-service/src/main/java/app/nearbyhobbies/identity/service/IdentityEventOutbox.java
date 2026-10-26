package app.nearbyhobbies.identity.service;
import app.nearbyhobbies.identity.domain.*;
import app.nearbyhobbies.identity.events.AccountLifecycleEvent;
import app.nearbyhobbies.identity.repository.OutboxEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
@Service
public class IdentityEventOutbox {
 private final OutboxEventRepository outbox; private final ObjectMapper mapper;
 public IdentityEventOutbox(OutboxEventRepository outbox,ObjectMapper mapper){this.outbox=outbox;this.mapper=mapper;}
 public void record(String eventType,Account account){
  UUID eventId=UUID.randomUUID();
  AccountLifecycleEvent event=new AccountLifecycleEvent(eventId,eventType,1,Instant.now(),account.getId(),account.getAgeBand(),account.getStatus());
  try{outbox.save(new OutboxEvent(eventId,"identity.account-events",account.getId().toString(),eventType,mapper.writeValueAsString(event)));}
  catch(Exception ex){throw new IllegalStateException("Could not record identity event",ex);}
 }
}
