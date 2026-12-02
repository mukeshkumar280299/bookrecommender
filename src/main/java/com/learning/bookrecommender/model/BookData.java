package com.learning.bookrecommender.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BookData {
    private Integer id;
    private String title;
    private String author;
    private String book_type;
    private String description;
    private String imageUrl;
}
