package com.example.quizapp;

public class QuizProgressModel {
    private int completedQuizzes;
    private int remainingQuizzes;
    private int correctCount;
    private String date;

    // Empty constructor required for Firebase
    public QuizProgressModel() {}

    public QuizProgressModel(int completedQuizzes, int remainingQuizzes, int correctCount, String date) {
        this.completedQuizzes = completedQuizzes;
        this.remainingQuizzes = remainingQuizzes;
        this.correctCount = correctCount;
        this.date = date;
    }

    public int getCompletedQuizzes() {
        return completedQuizzes;
    }

    public void setCompletedQuizzes(int completedQuizzes) {
        this.completedQuizzes = completedQuizzes;
    }

    public int getRemainingQuizzes() {
        return remainingQuizzes;
    }

    public void setRemainingQuizzes(int remainingQuizzes) {
        this.remainingQuizzes = remainingQuizzes;
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public void setCorrectCount(int correctCount) {
        this.correctCount = correctCount;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
