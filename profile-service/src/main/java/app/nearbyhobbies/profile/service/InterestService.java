package app.nearbyhobbies.profile.service;
import app.nearbyhobbies.profile.api.*;
import app.nearbyhobbies.profile.domain.*;
import app.nearbyhobbies.profile.repository.*;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
public class InterestService {
 private final HobbyRepository hobbies;private final UserInterestRepository selections;private final UserProfileRepository profiles;private final ProfileEventOutbox events;
 public InterestService(HobbyRepository hobbies,UserInterestRepository selections,UserProfileRepository profiles,ProfileEventOutbox events){this.hobbies=hobbies;this.selections=selections;this.profiles=profiles;this.events=events;}
 @Transactional(readOnly=true) public List<InterestView> catalog(){return hobbies.findByActiveTrueOrderByCategoryAscNameAsc().stream().map(InterestView::from).toList();}
 @Transactional(readOnly=true) public MyInterestsView mine(UUID userId){
  List<String> ids=selections.findByUserIdOrderByInterestIdAsc(userId).stream().map(UserInterest::getInterestId).toList();
  if(ids.isEmpty())return new MyInterestsView(List.of());
  return new MyInterestsView(hobbies.findByIdInAndActiveTrue(ids).stream().map(InterestView::from).toList());
 }
 @Transactional public MyInterestsView replace(UUID userId,UpdateInterestsRequest request){
  if(!profiles.existsById(userId))throw new ResponseStatusException(HttpStatus.CONFLICT,"Create your profile before saving interests");
  List<String> ids=request.interestIds().stream().map(String::trim).distinct().sorted().toList();
  List<Hobby> found=hobbies.findByIdInAndActiveTrue(ids);
  Set<String> known=found.stream().map(Hobby::getId).collect(Collectors.toSet());
  if(known.size()!=ids.size())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"One or more interest IDs are unknown or inactive");
  selections.deleteByUserId(userId);
  selections.saveAll(ids.stream().map(id->new UserInterest(UUID.randomUUID(),userId,id)).toList());
  events.interestsUpdated(userId,ids);
  return new MyInterestsView(found.stream().sorted(Comparator.comparing(Hobby::getId)).map(InterestView::from).toList());
 }
}

