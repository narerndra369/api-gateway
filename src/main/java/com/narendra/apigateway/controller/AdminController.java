package com.narendra.apigateway.controller;

import com.narendra.apigateway.model.Movie;
import com.narendra.apigateway.model.MovieRating;
import com.narendra.apigateway.model.Rating;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/admin")
@Slf4j
public class AdminController {
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${movie-service.url}")
    private  String movieServiceUrl;
    @Value("${rating-service.url}")
    private  String ratingServiceUrl;

    @PostMapping
    public ResponseEntity<Object> addMovie(@RequestBody Movie movie) {
        try{
            log.info("Adding Movie");
            Movie savedMovie = restTemplate.postForObject(movieServiceUrl, movie, Movie.class);
            return ResponseEntity.ok().body(savedMovie);
        }catch(HttpStatusCodeException e){
            log.error("Error adding movie");
            return ResponseEntity.status(e.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(e.getResponseBodyAsString());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> updateMovie(@PathVariable Long id, @RequestBody Movie movie) {
        try{
            log.info("Updating Movie: {}",id);
            restTemplate.put(movieServiceUrl+"/"+id, movie);
            return ResponseEntity.ok().build();
        }catch(HttpStatusCodeException e){
            log.error("Error Updating movie");
            return ResponseEntity.status(e.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(e.getResponseBodyAsString());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getMovie(@PathVariable Long id) {
        Movie movie = null;
        try{
            movie = restTemplate.getForObject(movieServiceUrl +"/"+id, Movie.class);
        }catch(HttpStatusCodeException e){
            log.error("Error movie Not Found");
            return ResponseEntity.status(e.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(e.getResponseBodyAsString());
        }
        Rating rating = null;
                try{
                    rating = restTemplate.getForObject(ratingServiceUrl+"/"+movie.getName(),Rating.class);
                }catch(HttpStatusCodeException e){
                    if(e.getStatusCode() == HttpStatus.NOT_FOUND){
                        rating = new Rating(-1 ,movie.getName(),-1.0,-1);
                    }
                }catch(ResourceAccessException e){
                    log.warn("Resource Not Found");
                    rating = new Rating(-1 ,movie.getName(),-1.0,-1);
                }

        MovieRating movieRating = new MovieRating();

        movieRating.setMovie(movie);
        movieRating.setRating(rating);
        return ResponseEntity.ok().body(movieRating);
    }

}
