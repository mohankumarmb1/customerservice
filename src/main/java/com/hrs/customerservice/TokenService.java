package com.hrs.customerservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Date;
import java.util.concurrent.CompletableFuture;

@Service
public class TokenService
{
    private static final Logger log = LoggerFactory.getLogger(TokenService.class);

    @Autowired
    private ApplicationContext ctx;

    @Autowired
    private KafkaTemplate<String,Object> template;

    public Principal validateToken(String token)
    {

        log.info("TokenService.validateToken() called with token: " + token);

        WebClient authValidateWebClient = ctx.getBean("authValidateWebClient", WebClient.class);

        log.info("Calling auth-service to validate token: " + token);
        // forward a request to the auth service for validation
        Principal authResponse = authValidateWebClient.get()
                .header("Authorization", token)
                .retrieve()
                .bodyToMono(Principal.class)
                .block(); // Thread is Blocked until the response is received | SYNC

        log.info("Response from auth-service: " + authResponse);

        if (authResponse.getState().equals("VALID"))
        {
            log.info("Token is valid");
            return authResponse;
        }
        else if (authResponse.getState().equals("INVALID"))
        {
            log.info("Token is invalid");
            return authResponse;
        }
        else
        {
            log.info("Error in auth-service: " + authResponse);
            throw new RuntimeException("Error in auth-service: " + authResponse);
        }

        // if the token is valid, return true
        // else return false
        //return null;
    }

    public void notify(String userId, String message)
    {
        log.info("sending notification via Kafka");
        Notification notification=new Notification();
        notification.setUserId(userId);
        notification.setMessage(message);
        notification.setTimestamp(new Date());

        try
        {
            ObjectMapper mapper=new ObjectMapper();
            CompletableFuture<SendResult<String,Object>> response = template.send("HotelNotificationTopic",mapper.writeValueAsString(notification));
            response.whenComplete((result,ex)->{
                if (ex == null) {
                    log.info("Sent message with offset=[" + result.getRecordMetadata().offset() + "]");
                } else {
                    log.info("Unable to send message due to : " + ex.getMessage());
                }
            });
        }
        catch(Exception e)
        {
            log.error("Unable to push notification to Kafka");
            throw new RuntimeException(e.getMessage());
        }
    }

}
