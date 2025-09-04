package com.narendra.apigateway.model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Rating {

    private long id;

    private String name;

    private double avgRating;

    private int count;
}
