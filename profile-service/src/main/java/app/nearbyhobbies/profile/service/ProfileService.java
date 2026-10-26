package app.nearbyhobbies.profile.service;
import app.nearbyhobbies.profile.api.*;
import app.nearbyhobbies.profile.domain.UserProfile;
import app.nearbyhobbies.profile.repository.UserProfileRepository;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
public class ProfileService {
 private final UserProfileRepository profiles; private final ProfileEventOutbox events;
 public ProfileService(UserProfileRepository profiles,ProfileEventOutbox events){this.profiles=profiles;this.events=events;}
 @Transactional(readOnly=true) public ProfileView get(UUID userId){
  return profiles.findById(userId).map(ProfileView::from).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Profile not created yet"));
 }
 @Transactional public ProfileView upsert(UUID userId,UpsertProfileRequest request){
  String bio=request.bio()==null?null:request.bio().trim();
  UserProfile profile=profiles.findById(userId).orElseGet(()->new UserProfile(userId,request.displayName().trim(),bio,request.discoverable()));
  profile.update(request.displayName().trim(),bio,request.discoverable());
  profile=profiles.save(profile);events.profileUpdated(profile);return ProfileView.from(profile);
 }
}
