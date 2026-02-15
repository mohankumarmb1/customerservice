package com.egov.customerservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1")
public class MainRestController
{
    private static final Logger logger = LoggerFactory.getLogger(MainRestController.class);

    @Autowired
    ProfileRepository profileRepository;

    @Autowired
    TokenService tokenService;

    @PostMapping("save/profile")
    ResponseEntity<Profile> saveProfile(@RequestHeader("Authorization") String sec_token,
                                        @RequestBody Profile profile)
    {
        logger.info("Saving profile");
        // Validate the sec_token
        logger.info("Forwarding request to auth service for validation");

        Principal principal =  tokenService.validateToken(sec_token); // /save/profile execution will halt here

        if(principal.getState().equals("INVALID"))
        {
            logger.error("Invalid token Save profile aborted");
            return ResponseEntity.badRequest().build();
        }
        // Save the profile with the cust_id returned from the auth service as the principal
        logger.info("Saving profile with cust_id: " + principal.getCust_id());
        profile.setCust_id(principal.getCust_id());
        profileRepository.save(profile);
        logger.info("Profile saved successfully");

        return ResponseEntity.ok(profile);
    }

}
