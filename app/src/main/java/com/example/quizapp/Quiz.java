package com.example.quizapp;

import java.util.List;

public class Quiz {
    public String question;
    public List<String> answers;
    public String correctAnswer;

    public Quiz() {} // Needed for Firebase

    public Quiz(String question, List<String> answers, String correctAnswer) {
        this.question = question;
        this.answers = answers;
        this.correctAnswer = correctAnswer;
    }
}

