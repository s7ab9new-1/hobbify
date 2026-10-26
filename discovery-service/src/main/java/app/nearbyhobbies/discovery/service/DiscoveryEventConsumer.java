package app.nearbyhobbies.discovery.service;
import app.nearbyhobbies.discovery.domain.*;
import app.nearbyhobbies.discovery.events.*;
import app.nearbyhobbies.discovery.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
@Component
public class DiscoveryEventConsumer {
 private final ObjectMapper mapper;private final DiscoveryProfileRepository profiles;private final DiscoveryInterestRepository interests;
 public DiscoveryEventConsumer(ObjectMapper mapper,DiscoveryProfileRepository profiles,DiscoveryInterestRepository interests){this.mapper=mapper;this.profiles=profiles;this.interests=interests;}
 @KafkaListener(topics="identity.account-events",groupId="discovery-service-identity")
 @Transactional public void onIdentity(String payload)throws Exception{
  IdentityLifecycleEvent e=mapper.readValue(payload,IdentityLifecycleEvent.class);
  DiscoveryProfile p=profiles.findById(e.accountId()).orElseGet(()->new DiscoveryProfile(e.accountId()));
  p.syncIdentity(AgeBand.valueOf(e.ageBand()),AccountStatus.valueOf(e.status()));profiles.save(p);
 }
 @KafkaListener(topics="profile.profile-events",groupId="discovery-service-profile")
 @Transactional public void onProfile(String payload)throws Exception{
  ProfileEvent e=mapper.readValue(payload,ProfileEvent.class);
  DiscoveryProfile p=profiles.findById(e.userId()).orElseGet(()->new DiscoveryProfile(e.userId()));
  if("ProfileUpdated".equals(e.eventType()))p.syncProfile(e.displayName(),e.discoverable());
  profiles.save(p);
  if("InterestsUpdated".equals(e.eventType())){
   interests.deleteAllByUserId(e.userId());
   List<String> ids=e.interestIds()==null?List.of():e.interestIds().stream().distinct().toList();
   interests.saveAll(ids.stream().map(id->new DiscoveryInterest(UUID.randomUUID(),e.userId(),id)).toList());
  }
 }
}
