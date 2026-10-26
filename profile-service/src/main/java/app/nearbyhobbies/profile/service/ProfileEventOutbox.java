package app.nearbyhobbies.profile.service;
import app.nearbyhobbies.profile.domain.*;
import app.nearbyhobbies.profile.events.ProfileEvent;
import app.nearbyhobbies.profile.repository.OutboxEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
@Service
public class ProfileEventOutbox {
 private final OutboxEventRepository outbox; private final ObjectMapper mapper;
 public ProfileEventOutbox(OutboxEventRepository outbox,ObjectMapper mapper){this.outbox=outbox;this.mapper=mapper;}
 public void profileUpdated(UserProfile profile){record("ProfileUpdated",profile.getUserId(),profile.getDisplayName(),profile.isDiscoverable(),null);}
 public void interestsUpdated(UUID userId,List<String> ids){record("InterestsUpdated",userId,null,null,ids);}
 private void record(String type,UUID userId,String name,Boolean discoverable,List<String> interests){
  UUID eventId=UUID.randomUUID();ProfileEvent event=new ProfileEvent(eventId,type,1,Instant.now(),userId,name,discoverable,interests);
  try{outbox.save(new OutboxEvent(eventId,"profile.profile-events",userId.toString(),type,mapper.writeValueAsString(event)));}
  catch(Exception ex){throw new IllegalStateException("Could not record profile event",ex);}
 }
}
