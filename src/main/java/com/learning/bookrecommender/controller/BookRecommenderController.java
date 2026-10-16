package com.learning.bookrecommender.controller;

import com.learning.bookrecommender.model.BookMatch;
import com.learning.bookrecommender.service.BookRecommenderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BookRecommenderController {

    @Autowired
    private BookRecommenderService bookRecommenderService;

    @PostMapping("/book-search")
    public List<BookMatch> searchBookForRecommendation(@RequestParam String query) {

        return bookRecommenderService.searchBookForRecommendation(query);

    }
}
