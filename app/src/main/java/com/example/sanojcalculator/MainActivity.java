package com.example.sanojcalculator;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import com.google.android.material.button.MaterialButton;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.Scriptable;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    TextView resultTv, solutionTv;
    MaterialButton buttonC, buttonBrackOpen, buttonBrackClose;
    MaterialButton buttonDivide, buttonMultiply, buttonPlus, buttonMinus, buttonEquals;
    MaterialButton button0, button1, button2, button3, button4, button5, button6, button7, button8, button9;
    MaterialButton buttonAC, buttonDot;

    boolean justEvaluated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        resultTv = findViewById(R.id.result_tv);
        solutionTv = findViewById(R.id.solution_tv);

        buttonC          = assignId(R.id.button_c);
        buttonBrackOpen  = assignId(R.id.button_open_bracket);
        buttonBrackClose = assignId(R.id.button_close_bracket);
        buttonDivide     = assignId(R.id.button_divide);
        buttonMultiply   = assignId(R.id.button_multiply);
        buttonPlus       = assignId(R.id.button_plus);
        buttonMinus      = assignId(R.id.button_minus);
        buttonEquals     = assignId(R.id.button_equals);
        button0          = assignId(R.id.button_0);
        button1          = assignId(R.id.button_1);
        button2          = assignId(R.id.button_2);
        button3          = assignId(R.id.button_3);
        button4          = assignId(R.id.button_4);
        button5          = assignId(R.id.button_5);
        button6          = assignId(R.id.button_6);
        button7          = assignId(R.id.button_7);
        button8          = assignId(R.id.button_8);
        button9          = assignId(R.id.button_9);
        buttonAC         = assignId(R.id.button_ac);
        buttonDot        = assignId(R.id.button_dot);

        // Force correct display symbols on operator buttons
        buttonC.setText("⌫");
        buttonDivide.setText("÷");
        buttonMultiply.setText("×");
        buttonPlus.setText("+");
        buttonMinus.setText("−");
        buttonEquals.setText("=");
    }

    MaterialButton assignId(int id) {
        MaterialButton btn = findViewById(id);
        btn.setOnClickListener(this);
        return btn;
    }

    @Override
    public void onClick(View view) {
        MaterialButton button = (MaterialButton) view;
        String buttonText = button.getText().toString().trim();
        String dataToCalculate = solutionTv.getText().toString();

        // AC — clear everything
        if (buttonText.equals("AC")) {
            solutionTv.setText("");
            resultTv.setText("0");
            justEvaluated = false;
            return;
        }

        // = — show result, lock for next input
        if (buttonText.equals("=")) {
            String result = resultTv.getText().toString();
            solutionTv.setText(result);
            justEvaluated = true;
            return;
        }

        // ⌫ — backspace (FIX: was checking "C" but button shows "⌫")
        if (buttonText.equals("⌫")) {
            if (dataToCalculate.length() > 0) {
                dataToCalculate = dataToCalculate.substring(0, dataToCalculate.length() - 1);
                solutionTv.setText(dataToCalculate);
                // Update result after backspace
                if (dataToCalculate.isEmpty()) {
                    resultTv.setText("0");
                } else {
                    String result = getResult(dataToCalculate);
                    if (!result.equals("Err")) {
                        resultTv.setText(result);
                    }
                }
            }
            return;
        }

        // After "=", if user types operator → continue from result
        // If user types a number → start fresh
        if (justEvaluated) {
            if (buttonText.equals("+") || buttonText.equals("−") ||
                    buttonText.equals("×") || buttonText.equals("÷")) {
                // continue from result
            } else {
                dataToCalculate = "";
            }
            justEvaluated = false;
        }

        // Convert display symbols to JS-evaluable operators
        String toAppend = buttonText;
        switch (buttonText) {
            case "×": toAppend = "*"; break;
            case "÷": toAppend = "/"; break;
            case "−": toAppend = "-"; break;
        }

        dataToCalculate = dataToCalculate + toAppend;
        solutionTv.setText(dataToCalculate);

        String finalResult = getResult(dataToCalculate);
        if (!finalResult.equals("Err")) {
            resultTv.setText(finalResult);
        }
    }

    String getResult(String data) {
        try {
            Context context = Context.enter();
            context.setOptimizationLevel(-1);
            Scriptable scriptable = context.initStandardObjects();
            String finalResult = context.evaluateString(
                    scriptable, data, "Javascript", 1, null).toString();
            if (finalResult.endsWith(".0")) {
                finalResult = finalResult.replace(".0", "");
            }
            return finalResult;
        } catch (Exception e) {
            return "Err";
        }
    }
}