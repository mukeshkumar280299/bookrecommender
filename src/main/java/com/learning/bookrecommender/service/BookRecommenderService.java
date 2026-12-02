package com.learning.bookrecommender.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learning.bookrecommender.model.Book;
import com.learning.bookrecommender.model.BookData;
import com.learning.bookrecommender.model.BookMatch;
import jakarta.annotation.PostConstruct;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class BookRecommenderService {

    private final EmbeddingModel embeddingModel;
    private final List<Book> bookList = new ArrayList<>();

    public BookRecommenderService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @PostConstruct
    public void loadBookData() throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        ClassPathResource resource = new ClassPathResource("books.json");
        InputStream inputStream = resource.getInputStream();

        List<BookData> listBookData = objectMapper.readValue(inputStream, new TypeReference<List<BookData>>() {
        });

        for (BookData bookData : listBookData) {
            float[] vectors = embeddingModel.embed(bookData.getDescription());
            Book vectorizedBook = new Book(bookData.getId(), bookData.getTitle(), bookData.getAuthor(), bookData.getBook_type(), bookData.getDescription(), bookData.getImageUrl(), vectors);
            bookList.add(vectorizedBook);
        }

        inputStream.close();
    }

    public List<BookMatch> searchBookForRecommendation(String query) {
        float[] queryVector = embeddingModel.embed(query);

        List<BookMatch> bookMatchesList = new ArrayList<>();

        for (Book book : bookList) {
            double similarity = cosineSimilarity(queryVector, book.getVector());

            BookMatch bookMatch = new BookMatch(book.getId(), book.getTitle(), book.getAuthor(), book.getBookType(), book.getDescription(), book.getImageUrl(), similarity);

            bookMatchesList.add(bookMatch);
        }

        sortBySimilarity(bookMatchesList);

        return topKBook(bookMatchesList, 5);
    }

    private double cosineSimilarity(float[] firstVector, float[] secondVector) {
        double dotProdcut = 0.0;
        double normFirstVector = 0.0;
        double normSecondVector = 0.0;

        for (int i = 0; i < firstVector.length; i++) {
            dotProdcut += firstVector[i] * secondVector[i];
            normFirstVector += firstVector[i] * firstVector[i];
            normSecondVector += secondVector[i] * secondVector[i];
        }

        if (normFirstVector == 0 || normSecondVector == 0) {
            return 0.0;
        }

        return dotProdcut / Math.sqrt(normFirstVector) * Math.sqrt(normSecondVector);
    }

    private void sortBySimilarity(List<BookMatch> bookMatchList) {
        Collections.sort(bookMatchList, (first, second) -> Double.compare(second.getSimilarity(), first.getSimilarity()));
    }

    private List<BookMatch> topKBook(List<BookMatch> bookMatchList, int limit) {

        List<BookMatch> topMatchBookList = new ArrayList<>();
        int numberOfMatches = Math.min(limit, bookMatchList.size());

        for (int i = 0; i < numberOfMatches; i++) {
            topMatchBookList.add(bookMatchList.get(i));
        }

        return topMatchBookList;
    }
}
