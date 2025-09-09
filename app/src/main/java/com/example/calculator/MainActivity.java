package com.example.calculator;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private Button button1,button2,button3,button4,button5,button6,button7,button8,button9,button0,button00;
    private Button buttonDOT,buttonEQUAL,buttonPLUS,buttonMINUS,buttonMUL,buttonDIV,buttonBACK,buttonPER,buttonCAN;
    private TextView number1,number2,putErrors;
    private HorizontalScrollView horizontalScrollView;


    public void horizontalScroll(){
        horizontalScrollView.post(new Runnable() {
            @Override
            public void run() {
                horizontalScrollView.fullScroll(View.FOCUS_RIGHT);
            }
        });
    }


    public void clickListener(Button button){
        button.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onClick(View v) {

                if (button == buttonCAN) {
                    number1.setText("");
                    number2.setText("");
                    number2.setHint("");
                    putErrors.setText("");
                    horizontalScroll();

                }else if (button == buttonBACK) {
                    if (!putErrors.getText().toString().isEmpty()) {
                        putErrors.setText("");
                    }

                    String currentEquation = number1.getText().toString();

                    if (!currentEquation.isEmpty()) {
                        // Remove the first character
                        number2.setText("");
                        number2.setHint("");
                        String newEquation = currentEquation.substring(0, currentEquation.length() - 1);
                        number1.setText(newEquation); // Set the modified text back to the TextView

                        horizontalScroll();
                    }
                    updateHint(number1.getText().toString());

                }else if (button == buttonEQUAL) {
                    String currentEquation = number1.getText().toString().trim();
                    if (!currentEquation.contains("−")
                            && !currentEquation.contains("×")
                            && !currentEquation.contains("÷")
                            && !currentEquation.contains("%")
                            && !currentEquation.contains("+")) {
                        return;
                    }
                    else if (currentEquation.isEmpty()) {
                        number2.setText("");
                    }else {
                        try {
//                            String equation = String.valueOf(solveExpression(currentEquation));
                            String equation = String.valueOf(solveProgram.compute(currentEquation));
                            number2.setText(equation);

                        } catch (Exception e) {
                            putErrors.setText("Invalid Equation!");
                        }
                    }
                }
            }
        });
    }


    public void clickListener(Button button, String num) {
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String currentEquation = number1.getText().toString();

                // Calculate with the result obtained
                if ((button == buttonPER || button == buttonDIV || button == buttonMINUS
                        || button == buttonPLUS || button == buttonMUL) && !number2.getText().toString().isEmpty()) {
                    String result = number2.getText().toString();
                    number1.setText(result + num);
                    number2.setText("");
                    number2.setHint("");
                    return;
                }

                // Clear input if an error is present
                if (!number2.getText().toString().isEmpty() || !putErrors.getText().toString().isEmpty()) {
                    number1.setText("");
                    number2.setText("");
                    putErrors.setText("");
                }

                // Prevent starting with invalid operators
                if ((button == buttonPER || button == buttonDIV || button == buttonPLUS
                        || button == buttonMUL || button == buttonDOT || button == button00)
                        && currentEquation.trim().isEmpty()) {
                    return;
                }

                //  Prevent multiple leading zeros like "05", "000", but allow "0.2"
                if (button == button0) {
                    if (currentEquation.equals("0")) {
                        return; // Prevent "00", "000"
                    }
                    if (currentEquation.isEmpty()) {
                        number1.append("0");
                        return; // Allow a single zero at start
                    }

                    // Get last entered number (after last operator)
                    String[] parts = currentEquation.split("[+−×÷%]");
                    String lastPart = parts[parts.length - 1];

                    if (lastPart.equals("0")) {
                        return; // Stop multiple leading zeros like "05"
                    }
                }

                //  Prevent multiple dots in the same number
                if (button == buttonDOT) {
                    if (currentEquation.isEmpty()) {
                        return; // Prevent starting with a dot
                    }

                    char lastChar = currentEquation.charAt(currentEquation.length() - 1);

                    // Prevent dot if the last character is an operator
                    if (lastChar == '+' || lastChar == '−' || lastChar == '×' || lastChar == '÷' || lastChar == '%') {
                        return;
                    }

                    // Get the last number (after last operator)
                    String[] parts = currentEquation.split("[+−×÷%]");
                    String lastPart = parts[parts.length - 1];

                    if (lastPart.contains(".")) {
                        return; // Stop execution if a dot already exists
                    }
                }

                // Prevent "5+*" and similar invalid operator sequences
                if (button == buttonPER || button == buttonDIV || button == buttonPLUS
                        || button == buttonMUL || button == buttonMINUS) {
                    if (!currentEquation.isEmpty()) {
                        char lastChar = currentEquation.charAt(currentEquation.length() - 1);

                        // Prevent inserting an operator if the last character is a dot (".")
                        if (lastChar == '.') {
                            return;
                        }

                        // If the last character is already an operator, replace it
                        if (lastChar == '+' || lastChar == '×' || lastChar == '÷' || lastChar == '%') {
                            if (button == buttonMINUS) {
                                number1.append(num);
                                horizontalScroll();
                                return;
                            } else {
                                number1.setText(currentEquation.substring(0, currentEquation.length() - 1));
                            }
                        } else if (lastChar == '−') {
                            if (button == buttonPLUS) {
                                number1.setText(currentEquation.substring(0, currentEquation.length() - 1));
                            }
                            return;
                        }
                    }
                }

                //  Append number/operator and update UI
                number1.append(num);
                horizontalScroll();
                updateHint(number1.getText().toString());
            }
        });
    }


    // Function to update the upcoming result only when the equation is complete
    private void updateHint(String equation) {
        if (isEquationComplete(equation)) {
            try {
                String hint = String.valueOf(solveProgram.compute(equation));
                number2.setHint(hint);
            } catch (Exception e) {
                number2.setHint(""); // Clear hint if expression is invalid
            }
        } else {
            number2.setHint(""); // Clear hint if the equation is incomplete
        }
    }

    // Function to check if the equation is complete (number-operator-number)
    private boolean isEquationComplete(String equation) {
        // Check if the equation ends with a number-operator-number or number followed by '%' (percentage)
        return equation.matches(".*\\d+[×÷+−%]\\d+$") || equation.matches(".*\\d+[×÷+−%]$");
    }







    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //        FOR NUMBER BUTTONS
        button1 = findViewById(R.id.button1);
        button2 = findViewById(R.id.button2);
        button3 = findViewById(R.id.button3);
        button4 = findViewById(R.id.button4);
        button5 = findViewById(R.id.button5);
        button6 = findViewById(R.id.button6);
        button7 = findViewById(R.id.button7);
        button8 = findViewById(R.id.button8);
        button9 = findViewById(R.id.button9);
        button00 = findViewById(R.id.button00);
        button0 = findViewById(R.id.button0);

//        FOR CALCULATION BUTTON
        buttonDOT = findViewById(R.id.buttonDOT);
        buttonEQUAL = findViewById(R.id.buttonEQUAL);
        buttonPLUS = findViewById(R.id.buttonPLUS);
        buttonMINUS = findViewById(R.id.buttonMINUS);
        buttonMUL = findViewById(R.id.buttonMUL);
        buttonDIV = findViewById(R.id.buttonDIV);
        buttonBACK = findViewById(R.id.buttonBACK);
        buttonPER = findViewById(R.id.buttonPER);
        buttonCAN = findViewById(R.id.buttonCAN);

//       FOR NUMBER BUTTON
        number1 = findViewById(R.id.number1);
        number2 = findViewById(R.id.number2);
        putErrors = findViewById(R.id.putErrors);

        horizontalScrollView = findViewById(R.id.horizontalScrollView);

        clickListener(button1,"1");
        clickListener(button2,"2");
        clickListener(button3,"3");
        clickListener(button4,"4");

        clickListener(button5,"5");
        clickListener(button6,"6");
        clickListener(button7,"7");
        clickListener(button8,"8");
        clickListener(button9,"9");
        clickListener(button0,"0");
        clickListener(button00,"00");

//        NO. BUTTONS
        clickListener(buttonDOT,".");
        clickListener(buttonDIV,"÷");
        clickListener(buttonMINUS,"−");
        clickListener(buttonMUL,"×");
        clickListener(buttonPER,"%");
        clickListener(buttonPLUS,"+");

        clickListener(buttonCAN);
        clickListener(buttonBACK);
        clickListener(buttonEQUAL);

    }
}


