package com.narendra.apigateway.controller;

import com.narendra.apigateway.model.Movie;
import com.narendra.apigateway.model.Rating;
import com.narendra.apigateway.model.RatingRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/public")
@Slf4j
public class PublicController {
    private final RestTemplate restTemplate = new RestTemplate();


    @Value("${rating-service.url}")
    private  String ratingServiceUrl;

    @PostMapping
    public ResponseEntity<Object> addRating(@RequestBody RatingRequest ratingRequest) {
        Rating rating = null;
        try{
            rating = restTemplate.postForObject(ratingServiceUrl, ratingRequest, Rating.class);
            log.info("Rating Object returened by rating service: {}",rating);
        }catch(
    HttpStatusCodeException e){
        log.error("Error adding rating");
        return ResponseEntity.status(e.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(e.getResponseBodyAsString());
    }
        return ResponseEntity.ok().body(rating);
    }

}
