package com.example.evenoddchecker;

import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private EditText numberEditText;
    private Button checkButton;
    private Button clearButton;
    private Button randomButton;
    private Button speakButton;
    private TextView resultTextView;
    private TextView numberDisplayTextView;
    private TextView historyTextView;
    private TextView historyCountTextView;

    private ArrayList<String> historyList;
    private TextToSpeech textToSpeech;
    private Random random;
    private int currentNumber;
    private boolean hasResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        initData();
        setupClickListeners();
        initTextToSpeech();
    }

    private void initViews() {
        numberEditText = findViewById(R.id.numberEditText);
        checkButton = findViewById(R.id.checkButton);
        clearButton = findViewById(R.id.clearButton);
        randomButton = findViewById(R.id.randomButton);
        speakButton = findViewById(R.id.speakButton);
        resultTextView = findViewById(R.id.resultTextView);
        numberDisplayTextView = findViewById(R.id.numberDisplayTextView);
        historyTextView = findViewById(R.id.historyTextView);
        historyCountTextView = findViewById(R.id.historyCountTextView);
    }

    private void initData() {
        historyList = new ArrayList<>();
        random = new Random();
        hasResult = false;
    }

    private void initTextToSpeech() {
        textToSpeech = new TextToSpeech(this, new TextToSpeech.OnInitListener() {
            @Override
            public void onInit(int status) {
                if (status == TextToSpeech.SUCCESS) {
                    textToSpeech.setLanguage(Locale.US);
                }
            }
        });
    }

    private void setupClickListeners() {
        checkButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkNumber();
            }
        });

        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearAll();
            }
        });

        randomButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                generateRandomNumber();
            }
        });

        speakButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                speakResult();
            }
        });
    }

    private void checkNumber() {
        String input = numberEditText.getText().toString().trim();

        if (input.isEmpty()) {
            numberEditText.setError("Enter a number");
            showToast("Please enter a number");
            return;
        }

        try {
            currentNumber = Integer.parseInt(input);
            boolean isEven = (currentNumber % 2 == 0);
            hasResult = true;

            if (isEven) {
                resultTextView.setText("EVEN");
                resultTextView.setTextColor(getColor(android.R.color.holo_green_dark));
                numberDisplayTextView.setText(currentNumber + " is even");
                showToast(currentNumber + " is EVEN");
            } else {
                resultTextView.setText("ODD");
                resultTextView.setTextColor(getColor(android.R.color.holo_orange_dark));
                numberDisplayTextView.setText(currentNumber + " is odd");
                showToast(currentNumber + " is ODD");
            }

            addToHistory(currentNumber, isEven);
            animateResult();

        } catch (NumberFormatException e) {
            numberEditText.setError("Invalid number");
            showToast("Please enter a valid number");
        }
    }

    private void generateRandomNumber() {
        int randomNum = random.nextInt(201) - 100;
        numberEditText.setText(String.valueOf(randomNum));
        hasResult = false;
        resultTextView.setText("?");
        resultTextView.setTextColor(getColor(android.R.color.white));
        numberDisplayTextView.setText("");
        showToast("Random: " + randomNum + " - Click Check");
        numberEditText.requestFocus();
    }

    private void speakResult() {
        if (hasResult) {
            String message = numberDisplayTextView.getText().toString();
            textToSpeech.speak(message, TextToSpeech.QUEUE_FLUSH, null, null);
            showToast("Speaking...");
        } else {
            showToast("Check a number first");
        }
    }

    private void addToHistory(int number, boolean isEven) {
        String symbol = isEven ? "✓" : "✗";
        String entry = number + " → " + (isEven ? "Even " : "Odd ") + symbol;
        historyList.add(0, entry);

        if (historyList.size() > 10) {
            historyList.remove(10);
        }

        updateHistoryDisplay();
        historyCountTextView.setText(historyList.size() + "/10");
    }

    private void updateHistoryDisplay() {
        if (historyList.isEmpty()) {
            historyTextView.setText("No checks yet");
            historyTextView.setTextColor(getColor(android.R.color.darker_gray));
            return;
        }

        StringBuilder display = new StringBuilder();
        for (int i = 0; i < historyList.size(); i++) {
            String item = historyList.get(i);
            if (item.contains("Even")) {
                display.append("● ");
            } else {
                display.append("○ ");
            }
            display.append(item);
            if (i < historyList.size() - 1) {
                display.append("\n--------\n");
            }
        }

        historyTextView.setText(display.toString());
        historyTextView.setTextColor(getColor(android.R.color.white));
    }

    private void clearAll() {
        numberEditText.setText("");
        resultTextView.setText("?");
        resultTextView.setTextColor(getColor(android.R.color.white));
        numberDisplayTextView.setText("");
        historyList.clear();
        updateHistoryDisplay();
        historyCountTextView.setText("0/10");
        hasResult = false;
        numberEditText.clearFocus();
        showToast("Cleared");
    }

    private void animateResult() {
        resultTextView.animate()
                .scaleX(1.3f)
                .scaleY(1.3f)
                .setDuration(100)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        resultTextView.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(100)
                                .start();
                    }
                })
                .start();
    }

    private void showToast(String message) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        super.onDestroy();
    }
}