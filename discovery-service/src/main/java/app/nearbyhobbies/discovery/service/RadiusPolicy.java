package app.nearbyhobbies.discovery.service;
import app.nearbyhobbies.discovery.domain.AgeBand;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
@Component
public class RadiusPolicy {
 private final double child,teen,adult,senior;
 public RadiusPolicy(@Value("${app.discovery.child-max-radius-km:2}")double child,@Value("${app.discovery.teen-max-radius-km:5}")double teen,@Value("${app.discovery.adult-max-radius-km:10}")double adult,@Value("${app.discovery.senior-max-radius-km:10}")double senior){this.child=child;this.teen=teen;this.adult=adult;this.senior=senior;}
 public double max(AgeBand band){return switch(band){case CHILD->child;case TEEN->teen;case ADULT->adult;case SENIOR->senior;};}
}
