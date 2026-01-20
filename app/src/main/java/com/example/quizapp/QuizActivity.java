package com.example.quizapp;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class QuizActivity extends AppCompatActivity {

    private String phoneNumber = "USER_PHONE";
    private List<Quiz> quizzes = new ArrayList<>();
    private int currentIndex = 0;
    private int correctCount = 0;

    private TextView questionTxt, answer1Txt, answer2Txt, answer3Txt, answer4Txt, coudDownTxt;
    private MaterialCardView answer1Card, answer2Card, answer3Card, answer4Card;

    private CountDownTimer countDownTimer;
    private static final long QUIZ_TIME_MS = 60000; // 60s per quiz

    private final int DEFAULT_CARD_COLOR = Color.parseColor("#52F60000");
    private final int DEFAULT_TEXT_COLOR = Color.parseColor("#BFFFFFFF");
    private final int CORRECT_COLOR = Color.parseColor("#4CAF50");

    int totalQuizzesToday = 20;
    int completedQuizzesToday = 0;

    private DatabaseReference userRef; // Updated: Added for reuse

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);


        phoneNumber = getIntent().getStringExtra("PHONE_NUMBER");
        if (phoneNumber == null) {
            phoneNumber = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                    .getString("phoneNumber", null);
        }

        questionTxt = findViewById(R.id.questionTxtId);
        answer1Txt = findViewById(R.id.answer1TxtId);
        answer2Txt = findViewById(R.id.answer2TxtId);
        answer3Txt = findViewById(R.id.answer3TxtId);
        answer4Txt = findViewById(R.id.answer4TxtId);
        coudDownTxt = findViewById(R.id.coudDownTxtId);

        answer1Card = findViewById(R.id.answer1CardViewId);
        answer2Card = findViewById(R.id.answer2CardViewId);
        answer3Card = findViewById(R.id.answer3CardViewId);
        answer4Card = findViewById(R.id.answer4CardViewId);

        userRef = FirebaseDatabase.getInstance().getReference("Users").child(phoneNumber); // Updated

        loadUserQuizzes();
    }

    private static final int QUIZ_PER_DAY = 20;

    private void loadUserQuizzes() {
        DatabaseReference userRef = FirebaseDatabase.getInstance()
                .getReference("Users").child(phoneNumber);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

                // 1️⃣ Daily progress
                QuizProgressModel todayProgress = null;
                if (snapshot.child("quizProgress").child(today).exists()) {
                    todayProgress = snapshot.child("quizProgress").child(today).getValue(QuizProgressModel.class);
                }
                completedQuizzesToday = (todayProgress != null) ? todayProgress.getCompletedQuizzes() : 0;
                correctCount = (todayProgress != null) ? todayProgress.getCorrectCount() : 0;

                // 2️⃣ Total quizzes completed so far
                Long totalCompletedLong = snapshot.child("totalCompletedQuizzes").getValue(Long.class);
                int totalCompletedQuizzes = (totalCompletedLong != null) ? totalCompletedLong.intValue() : 0;

                // 3️⃣ Load quizzes starting from totalCompletedQuizzes index
                DatabaseReference quizRef = FirebaseDatabase.getInstance().getReference("Quizzes");

                quizRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot quizSnapshot) {
                        quizzes.clear();

                        int totalQuizzes = (int) quizSnapshot.getChildrenCount();
                        int startIndex = totalCompletedQuizzes; // start from last completed
                        int endIndex = Math.min(startIndex + QUIZ_PER_DAY - completedQuizzesToday, totalQuizzes);

                        int index = 0;
                        for (DataSnapshot qSnap : quizSnapshot.getChildren()) {
                            if (index >= startIndex && index < endIndex) {
                                String question = qSnap.child("question").getValue(String.class);
                                String correctAnswer = qSnap.child("correctAnswer").getValue(String.class);

                                List<String> answersList = new ArrayList<>();
                                for (DataSnapshot ansSnap : qSnap.child("answers").getChildren()) {
                                    answersList.add(ansSnap.getValue(String.class));
                                }

                                quizzes.add(new Quiz(question, answersList, correctAnswer));
                            }
                            index++;
                        }

                        if (!quizzes.isEmpty()) {
                            currentIndex = 0;
                            showQuiz(currentIndex);
                        } else {
                            showNoQuizDialog();
                            Toast.makeText(QuizActivity.this, "No quizzes available for today", Toast.LENGTH_SHORT).show();




                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void showNoQuizDialog() {
        // Inflate your custom dialog layout
// Inflate your custom layout
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_welldone, null);

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(QuizActivity.this);
        builder.setView(dialogView);

        final androidx.appcompat.app.AlertDialog dialog = builder.create();

// ✅ Make dialog background transparent
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            // ✅ Dim the background fully
            WindowManager.LayoutParams lp = dialog.getWindow().getAttributes();
            lp.dimAmount = 1.0f; // full dim
            dialog.getWindow().setAttributes(lp);
            dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }

        dialog.setCancelable(true); // cannot dismiss by tapping outside
        dialog.show();

// Optional: dismiss dialog on card click
        dialogView.findViewById(R.id.topicCardViewId).setOnClickListener(v -> dialog.dismiss());
    }


    private void showQuiz(int index) {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }

        if (index >= quizzes.size()) {
            Toast.makeText(this, "Completed! Correct answers: " + correctCount, Toast.LENGTH_LONG).show();
            return;
        }

        Quiz q = quizzes.get(index);
        questionTxt.setText(q.question);

        resetAnswerColors();
        enableAnswerClicks();

        if (q.answers != null && q.answers.size() >= 4) {
            answer1Txt.setText(q.answers.get(0));
            answer2Txt.setText(q.answers.get(1));
            answer3Txt.setText(q.answers.get(2));
            answer4Txt.setText(q.answers.get(3));
        }

        View.OnClickListener cardClick = v -> {
            if (countDownTimer != null) {
                countDownTimer.cancel();
                countDownTimer = null;
            }

            MaterialCardView clickedCard = (MaterialCardView) v;
            String clickedText = "";
            if (clickedCard == answer1Card) clickedText = answer1Txt.getText().toString();
            else if (clickedCard == answer2Card) clickedText = answer2Txt.getText().toString();
            else if (clickedCard == answer3Card) clickedText = answer3Txt.getText().toString();
            else if (clickedCard == answer4Card) clickedText = answer4Txt.getText().toString();

            if (clickedText.equals(q.correctAnswer)) {
                clickedCard.setCardBackgroundColor(CORRECT_COLOR);
                setTextColorForCard(clickedCard, Color.WHITE);
                correctCount++;

                // Updated: Increment totalCorrectAnswers safely
                userRef.child("totalCorrectAnswers").runTransaction(new Transaction.Handler() {
                    @NonNull
                    @Override
                    public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                        Long total = currentData.getValue(Long.class);
                        if (total == null) total = 0L;
                        currentData.setValue(total + 1);
                        return Transaction.success(currentData);
                    }

                    @Override
                    public void onComplete(@NonNull DatabaseError error, boolean committed, DataSnapshot currentData) {}
                });

            } else {
                clickedCard.setCardBackgroundColor(Color.RED);
                setTextColorForCard(clickedCard, Color.WHITE);
                highlightCorrectAnswer(q.correctAnswer);
            }

            disableAnswerClicks();

            clickedCard.postDelayed(() -> {
                completedQuizzesToday++;
                updateCompletionPercentage();
                currentIndex++;
                showQuiz(currentIndex);
            }, 1000);
        };

        answer1Card.setOnClickListener(cardClick);
        answer2Card.setOnClickListener(cardClick);
        answer3Card.setOnClickListener(cardClick);
        answer4Card.setOnClickListener(cardClick);

        startTimer();
    }

    private void startTimer() {
        countDownTimer = new CountDownTimer(QUIZ_TIME_MS, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                coudDownTxt.setText(String.valueOf(millisUntilFinished / 1000));
            }

            @Override
            public void onFinish() {
                highlightCorrectAnswer(quizzes.get(currentIndex).correctAnswer);
                disableAnswerClicks();
                completedQuizzesToday++;
                updateCompletionPercentage();

                coudDownTxt.postDelayed(() -> {
                    currentIndex++;
                    showQuiz(currentIndex);
                }, 900);
            }
        }.start();
    }

    private void updateCompletionPercentage() {
        TextView completePresentageTxt = findViewById(R.id.completePresentageTxtId);
        if (totalQuizzesToday > 0) {
            int percentage = (completedQuizzesToday * 100) / totalQuizzesToday;
            completePresentageTxt.setText(percentage + "%");
            saveQuizProgress();
        } else {
            completePresentageTxt.setText("No quizzes today");
        }
    }

    private void saveQuizProgress() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        // Updated: Save daily progress
        QuizProgressModel progress = new QuizProgressModel(
                completedQuizzesToday,
                totalQuizzesToday - completedQuizzesToday,
                correctCount,
                today
        );
        userRef.child("quizProgress").child(today).setValue(progress);

        // Updated: Increment totalCompletedQuizzes safely
        userRef.child("totalCompletedQuizzes").runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                Long total = currentData.getValue(Long.class);
                if (total == null) total = 0L;
                currentData.setValue(total + 1);
                return Transaction.success(currentData);
            }

            @Override
            public void onComplete(@NonNull DatabaseError error, boolean committed, DataSnapshot currentData) {}
        });
    }

    private void disableAnswerClicks() {
        answer1Card.setClickable(false);
        answer2Card.setClickable(false);
        answer3Card.setClickable(false);
        answer4Card.setClickable(false);
    }

    private void enableAnswerClicks() {
        answer1Card.setClickable(true);
        answer2Card.setClickable(true);
        answer3Card.setClickable(true);
        answer4Card.setClickable(true);
    }

    private void resetAnswerColors() {
        answer1Card.setCardBackgroundColor(DEFAULT_CARD_COLOR);
        answer2Card.setCardBackgroundColor(DEFAULT_CARD_COLOR);
        answer3Card.setCardBackgroundColor(DEFAULT_CARD_COLOR);
        answer4Card.setCardBackgroundColor(DEFAULT_CARD_COLOR);

        answer1Txt.setTextColor(DEFAULT_TEXT_COLOR);
        answer2Txt.setTextColor(DEFAULT_TEXT_COLOR);
        answer3Txt.setTextColor(DEFAULT_TEXT_COLOR);
        answer4Txt.setTextColor(DEFAULT_TEXT_COLOR);
    }

    private void setTextColorForCard(MaterialCardView card, int color) {
        if (card == answer1Card) answer1Txt.setTextColor(color);
        else if (card == answer2Card) answer2Txt.setTextColor(color);
        else if (card == answer3Card) answer3Txt.setTextColor(color);
        else answer4Txt.setTextColor(color);
    }

    private void highlightCorrectAnswer(String correctAnswer) {
        if (answer1Txt.getText().toString().equals(correctAnswer)) {
            answer1Card.setCardBackgroundColor(CORRECT_COLOR);
            answer1Txt.setTextColor(Color.WHITE);
        }
        if (answer2Txt.getText().toString().equals(correctAnswer)) {
            answer2Card.setCardBackgroundColor(CORRECT_COLOR);
            answer2Txt.setTextColor(Color.WHITE);
        }
        if (answer3Txt.getText().toString().equals(correctAnswer)) {
            answer3Card.setCardBackgroundColor(CORRECT_COLOR);
            answer3Txt.setTextColor(Color.WHITE);
        }
        if (answer4Txt.getText().toString().equals(correctAnswer)) {
            answer4Card.setCardBackgroundColor(CORRECT_COLOR);
            answer4Txt.setTextColor(Color.WHITE);
        }
    }
}
