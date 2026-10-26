package app.nearbyhobbies.discovery.service;
import app.nearbyhobbies.discovery.api.*;
import app.nearbyhobbies.discovery.domain.*;
import app.nearbyhobbies.discovery.repository.*;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
public class DiscoveryService {
 private static final double EARTH_KM=6371.0088;
 private final DiscoveryProfileRepository profiles;private final DiscoveryInterestRepository interests;private final RadiusPolicy radiusPolicy;private final int resultLimit;
 public DiscoveryService(DiscoveryProfileRepository profiles,DiscoveryInterestRepository interests,RadiusPolicy radiusPolicy,@Value("${app.discovery.result-limit:50}")int resultLimit){this.profiles=profiles;this.interests=interests;this.radiusPolicy=radiusPolicy;this.resultLimit=resultLimit;}
 @Transactional public DiscoverySettingsResponse saveSettings(UUID userId,AgeBand band,DiscoverySettingsRequest request){
  double max=radiusPolicy.max(band);if(request.radiusKm()>max)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Maximum radius for "+band+" accounts is "+max+" km");
  DiscoveryProfile p=profiles.findById(userId).orElseGet(()->new DiscoveryProfile(userId));p.updateSettings(request.latitude(),request.longitude(),request.radiusKm());profiles.save(p);
  return new DiscoverySettingsResponse("saved",request.radiusKm(),max);
 }
 @Transactional(readOnly=true) public DiscoverySearchResponse search(UUID userId,AgeBand tokenBand,DiscoverySearchRequest request){
  DiscoveryProfile viewer=profiles.findById(userId).orElseThrow(()->new ResponseStatusException(HttpStatus.CONFLICT,"Account data is syncing from Identity; retry shortly"));
  if(viewer.getAgeBand()==null||viewer.getAccountStatus()==null||viewer.getAgeBand()!=tokenBand)throw new ResponseStatusException(HttpStatus.CONFLICT,"Account eligibility is syncing from Identity; retry shortly");
  if(viewer.getAccountStatus()!=AccountStatus.ACTIVE)throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Account is not eligible for discovery");
  if(!viewer.isDiscoverable())throw new ResponseStatusException(HttpStatus.CONFLICT,"Turn on discoverability in your profile before searching");
  if(viewer.getLatitude()==null||viewer.getLongitude()==null||viewer.getPreferredRadiusKm()==null)throw new ResponseStatusException(HttpStatus.CONFLICT,"Save your discovery location and radius first");
  double max=radiusPolicy.max(tokenBand),radius=Math.min(viewer.getPreferredRadiusKm(),max);
  List<String> requested=request.interestIds().stream().map(String::trim).distinct().toList();
  Set<String> selected=interests.findByUserIdInAndInterestIdIn(List.of(userId),requested).stream().map(DiscoveryInterest::getInterestId).collect(Collectors.toSet());
  if(selected.size()!=requested.size())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Choose interests already saved on your profile");
  List<DiscoveryProfile> candidates=profiles.findEligibleCandidates(userId,tokenBand,AccountStatus.ACTIVE);
  if(candidates.isEmpty())return new DiscoverySearchResponse(radius,0,List.of());
  List<UUID> ids=candidates.stream().map(DiscoveryProfile::getUserId).toList();
  Map<UUID,List<String>> shared=interests.findByUserIdInAndInterestIdIn(ids,requested).stream().collect(Collectors.groupingBy(DiscoveryInterest::getUserId,Collectors.mapping(DiscoveryInterest::getInterestId,Collectors.toList())));
  List<Match> matches=new ArrayList<>();
  for(DiscoveryProfile candidate:candidates){List<String> common=shared.get(candidate.getUserId());if(common==null||common.isEmpty()||candidate.getDisplayName()==null)continue;
   double distance=distanceKm(viewer.getLatitude(),viewer.getLongitude(),candidate.getLatitude(),candidate.getLongitude());if(distance<=radius)matches.add(new Match(candidate,distance,common));
  }
  matches.sort(Comparator.comparingDouble(Match::distance));
  List<PersonCard> people=matches.stream().limit(resultLimit).map(m->new PersonCard(m.profile().getUserId(),m.profile().getDisplayName(),m.interests().stream().sorted().toList(),distanceBand(m.distance()))).toList();
  return new DiscoverySearchResponse(radius,people.size(),people);
 }
 private static double distanceKm(double lat1,double lon1,double lat2,double lon2){double p1=Math.toRadians(lat1),p2=Math.toRadians(lat2),dp=Math.toRadians(lat2-lat1),dl=Math.toRadians(lon2-lon1);double a=Math.sin(dp/2)*Math.sin(dp/2)+Math.cos(p1)*Math.cos(p2)*Math.sin(dl/2)*Math.sin(dl/2);return 2*EARTH_KM*Math.asin(Math.sqrt(a));}
 private static String distanceBand(double km){if(km<1)return "Under 1 km";if(km<2)return "1-2 km";if(km<5)return "2-5 km";if(km<10)return "5-10 km";return "10+ km";}
 private record Match(DiscoveryProfile profile,double distance,List<String> interests){}
}
