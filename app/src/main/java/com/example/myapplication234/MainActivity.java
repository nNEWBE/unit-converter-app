package com.example.myapplication234;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private AutoCompleteTextView categorySpinner, fromSpinner, toSpinner;
    private TextInputEditText inputValue;
    private TextView resultText;
    private Button swapButton, convertButton, resetButton, undoButton;

    private Map<String, String[]> categoryUnits = new HashMap<>();
    private Map<String, Map<String, Double>> conversionRates = new HashMap<>();

    // For undo functionality
    private static class ConversionState {
        final String inputValue;
        final String resultValue;

        ConversionState(String inputValue, String resultValue) {
            this.inputValue = inputValue;
            this.resultValue = resultValue;
        }
    }
    private Deque<ConversionState> history = new ArrayDeque<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        initializeViews();
        populateCategories();
        setupListeners();
    }

    private void initializeViews() {
        categorySpinner = findViewById(R.id.categorySpinner);
        fromSpinner = findViewById(R.id.conversionTypeSpinner);
        toSpinner = findViewById(R.id.conversionTypeSpinner_2);
        inputValue = findViewById(R.id.inputValue);
        resultText = findViewById(R.id.resultText);
        swapButton = findViewById(R.id.swapButton);
        convertButton = findViewById(R.id.convertButton);
        resetButton = findViewById(R.id.resetButton);
        undoButton = findViewById(R.id.undoButton);
        undoButton.setEnabled(false); // Initially disabled
    }

    private void populateCategories() {
        // Define units for each category
        categoryUnits.put("Length", new String[]{"cm", "m", "ft", "inch"});
        categoryUnits.put("Weight", new String[]{"kg", "g", "lb", "oz"});
        categoryUnits.put("Temperature", new String[]{"°C", "°F", "K"});

        // Set up category adapter
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categoryUnits.keySet().toArray(new String[0]));
        categorySpinner.setAdapter(categoryAdapter);

        // Set initial category and update unit spinners
        String initialCategory = categoryAdapter.getItem(0).toString();
        categorySpinner.setText(initialCategory, false);
        updateUnitSpinners(initialCategory);

        // Populate conversion rates
        populateConversionRates();
    }

    private void populateConversionRates() {
        // Length
        Map<String, Double> lengthConversions = new HashMap<>();
        lengthConversions.put("cm-m", 0.01);
        lengthConversions.put("m-cm", 100.0);
        lengthConversions.put("cm-ft", 0.0328084);
        lengthConversions.put("ft-cm", 30.48);
        lengthConversions.put("cm-inch", 0.393701);
        lengthConversions.put("inch-cm", 2.54);
        lengthConversions.put("m-ft", 3.28084);
        lengthConversions.put("ft-m", 0.3048);
        lengthConversions.put("m-inch", 39.3701);
        lengthConversions.put("inch-m", 0.0254);
        lengthConversions.put("ft-inch", 12.0);
        lengthConversions.put("inch-ft", 0.0833333);
        conversionRates.put("Length", lengthConversions);

        // Weight
        Map<String, Double> weightConversions = new HashMap<>();
        weightConversions.put("kg-g", 1000.0);
        weightConversions.put("g-kg", 0.001);
        weightConversions.put("kg-lb", 2.20462);
        weightConversions.put("lb-kg", 0.453592);
        weightConversions.put("kg-oz", 35.274);
        weightConversions.put("oz-kg", 0.0283495);
        weightConversions.put("g-lb", 0.00220462);
        weightConversions.put("lb-g", 453.592);
        weightConversions.put("g-oz", 0.035274);
        weightConversions.put("oz-g", 28.3495);
        weightConversions.put("lb-oz", 16.0);
        weightConversions.put("oz-lb", 0.0625);
        conversionRates.put("Weight", weightConversions);
    }

    private void setupListeners() {
        categorySpinner.setOnItemClickListener((parent, view, position, id) -> {
            String selectedCategory = parent.getItemAtPosition(position).toString();
            updateUnitSpinners(selectedCategory);
        });

        fromSpinner.setOnItemClickListener((parent, view, position, id) -> {
            if (fromSpinner.getText().toString().equals(toSpinner.getText().toString())) {
                swapSelections();
            }
        });

        toSpinner.setOnItemClickListener((parent, view, position, id) -> {
            if (toSpinner.getText().toString().equals(fromSpinner.getText().toString())) {
                swapSelections();
            }
        });

        swapButton.setOnClickListener(v -> swapSelections());
        convertButton.setOnClickListener(v -> convertUnits());

        // Add listeners for reset and undo buttons
        resetButton.setOnClickListener(v -> resetConversion());
        undoButton.setOnClickListener(v -> undoConversion());
    }

    private void updateUnitSpinners(String category) {
        String[] units = categoryUnits.get(category);
        ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, units);
        fromSpinner.setAdapter(unitAdapter);
        toSpinner.setAdapter(unitAdapter);

        if (units.length > 1) {
            fromSpinner.setText(unitAdapter.getItem(0).toString(), false);
            toSpinner.setText(unitAdapter.getItem(1).toString(), false);
        } else if (units.length == 1) {
            fromSpinner.setText(unitAdapter.getItem(0).toString(), false);
            toSpinner.setText(unitAdapter.getItem(0).toString(), false);
        }
    }

    private void swapSelections() {
        String temp = fromSpinner.getText().toString();
        fromSpinner.setText(toSpinner.getText().toString(), false);
        toSpinner.setText(temp, false);
    }

    private void convertUnits() {
        String originalInput = inputValue.getText().toString();
        String originalResult = resultText.getText().toString();

        String inputStr = originalInput.trim();
        if (TextUtils.isEmpty(inputStr)) {
            Toast.makeText(this, "Please enter a value to convert", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double input = Double.parseDouble(inputStr);
            String fromUnit = fromSpinner.getText().toString();
            String toUnit = toSpinner.getText().toString();
            String category = categorySpinner.getText().toString();

            // Push the state before conversion
            history.push(new ConversionState(originalInput, originalResult));
            undoButton.setEnabled(true);

            if (fromUnit.equals(toUnit)) {
                resultText.setText(inputStr);
                return;
            }

            double result = 0;
            boolean conversionSupported = true;
            if (category.equals("Temperature")) {
                result = convertTemperature(input, fromUnit, toUnit);
            } else {
                Map<String, Double> rates = conversionRates.get(category);
                String conversionKey = fromUnit + "-" + toUnit;
                if (rates != null && rates.containsKey(conversionKey)) {
                    result = input * rates.get(conversionKey);
                } else {
                    // Try reverse conversion
                    String reverseKey = toUnit + "-" + fromUnit;
                    if (rates != null && rates.containsKey(reverseKey)) {
                        result = input / rates.get(reverseKey);
                    } else {
                        Toast.makeText(this, "Conversion not supported", Toast.LENGTH_SHORT).show();
                        conversionSupported = false;
                    }
                }
            }

            if (conversionSupported) {
                // Format and display the result
                String resultString = String.format("%.2f", result);
                resultText.setText(resultString);
            } else {
                // If conversion was not supported, pop the state we just added
                if (!history.isEmpty()) {
                    history.pop();
                }
                if (history.isEmpty()) {
                    undoButton.setEnabled(false);
                }
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid number", Toast.LENGTH_SHORT).show();
            // If conversion failed, pop the state we just added
            if (!history.isEmpty()) {
                history.pop();
            }
            if (history.isEmpty()) {
                undoButton.setEnabled(false);
            }
        }
    }

    private double convertTemperature(double value, String fromUnit, String toUnit) {
        if (fromUnit.equals("°C")) {
            if (toUnit.equals("°F")) return (value * 9.0/5.0) + 32;
            if (toUnit.equals("K")) return value + 273.15;
        } else if (fromUnit.equals("°F")) {
            if (toUnit.equals("°C")) return (value - 32) * 5.0/9.0;
            if (toUnit.equals("K")) return (value - 32) * 5.0/9.0 + 273.15;
        } else if (fromUnit.equals("K")) {
            if (toUnit.equals("°C")) return value - 273.15;
            if (toUnit.equals("°F")) return (value - 273.15) * 9.0/5.0 + 32;
        }
        return value; // Should not happen if units are different
    }

    private void resetConversion() {
        inputValue.setText("");
        resultText.setText("-");
        // Reset spinners to initial state
        ArrayAdapter<String> categoryAdapter = (ArrayAdapter<String>) categorySpinner.getAdapter();
        if (categoryAdapter != null && categoryAdapter.getCount() > 0) {
            String initialCategory = categoryAdapter.getItem(0).toString();
            categorySpinner.setText(initialCategory, false);
            updateUnitSpinners(initialCategory);
        }
        history.clear();
        undoButton.setEnabled(false);
    }

    private void undoConversion() {
        if (!history.isEmpty()) {
            ConversionState lastState = history.pop();
            inputValue.setText(lastState.inputValue);
            resultText.setText(lastState.resultValue);
        }
        if (history.isEmpty()) {
            undoButton.setEnabled(false);
        }
    }
}
