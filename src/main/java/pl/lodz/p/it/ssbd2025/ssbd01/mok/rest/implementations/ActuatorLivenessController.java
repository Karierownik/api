package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.availability.AvailabilityChangeEvent;
import org.springframework.boot.availability.LivenessState;
import org.springframework.context.ApplicationContext;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RestController
@RequestMapping(APPLICATION_CONTEXT)
@RequiredArgsConstructor
public class ActuatorLivenessController {

    private final ApplicationContext applicationContext;

//    curl localhost:8080/api/actuator-liveness/flip
    @GetMapping("/actuator-liveness/flip")
    @PreAuthorize("isAnonymous()")
    public String flipLiveness() {
        AvailabilityChangeEvent.publish(applicationContext, LivenessState.BROKEN);
        return "Actuator liveness set to: DOWN";
    }

}
