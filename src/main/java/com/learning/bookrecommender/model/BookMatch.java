package com.learning.bookrecommender.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookMatch {
    private Integer id;
    private String title;
    private String author;
    private String bookType;
    private String description;
    private String imageUrl;
    private double similarity;
}
