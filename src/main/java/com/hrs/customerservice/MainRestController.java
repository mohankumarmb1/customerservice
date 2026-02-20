package com.hrs.customerservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/customer")
public class MainRestController
{
    private static final Logger logger = LoggerFactory.getLogger(MainRestController.class);

    @Autowired
    ProfileRepository profileRepository;

    @Autowired
    TokenService tokenService;

    @Autowired
    AccountRepository accountRepository;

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
        try{
            tokenService.notify(principal.getCust_id(),"Welcome to our Hotel Reservation platform");
//            String cust_id_digits = principal.getCust_id().replaceAll("\\D", ""); // Remove non-digit characters
//            if (!cust_id_digits.isEmpty()) {
//                long cust_id_long = Long.parseLong(cust_id_digits);
//                tokenService.notify(cust_id_long, "Welcome to our Hotel Reservation platform");
//            }
        }
        catch (Exception e)
        {
            logger.error("Error while simulating processing time", e);
        }


        return ResponseEntity.ok(profile);
    }

    // Restrict Origin of this Endpoint Invocation Strictly to be one of the Auth-Services Instances Only
    @PostMapping("create/account")
    ResponseEntity<String> createAccount(@RequestParam("cust_id") String cust_id)
    {
        Account account = new Account();
        account.setCust_id(cust_id); // declare this as a mongodb index as it will be queried frequently
        account.setAccount_type("BASIC");

        Account savedAccount =  accountRepository.save(account);

        return ResponseEntity.ok(savedAccount.getAccount_id());
    }

}
