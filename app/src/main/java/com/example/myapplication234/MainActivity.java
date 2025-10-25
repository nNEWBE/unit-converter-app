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

public class MainActivity extends AppCompatActivity implements AdapterView.OnItemSelectedListener {
    private AutoCompleteTextView fromSpinner;
    private AutoCompleteTextView toSpinner;
    private TextInputEditText inputValue;
    private TextView resultText;
    private ArrayAdapter<CharSequence> adapter;
    private String selectedFrom = "";
    private String selectedTo = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Initialize UI components
        TextInputLayout fromLayout = findViewById(R.id.fromLayout);
        TextInputLayout toLayout = findViewById(R.id.toLayout);
        fromSpinner = fromLayout.findViewById(R.id.conversionTypeSpinner);
        toSpinner = toLayout.findViewById(R.id.conversionTypeSpinner_2);
        inputValue = findViewById(R.id.inputValue);
        resultText = findViewById(R.id.resultText);
        Button swapButton = findViewById(R.id.swapButton);
        Button convertButton = findViewById(R.id.convertButton);

        // Create adapter for the spinners
        adapter = ArrayAdapter.createFromResource(this,
                R.array.conversion_types_1, android.R.layout.simple_spinner_dropdown_item);

        // Set adapters to the spinners
        fromSpinner.setAdapter(adapter);
        toSpinner.setAdapter(adapter);

        // Set default selections
        fromSpinner.setText(adapter.getItem(1).toString(), false); // Default to first conversion type
        toSpinner.setText(adapter.getItem(2).toString(), false);   // Default to second conversion type

        // Set up item click listeners
        fromSpinner.setOnItemClickListener((parent, view, position, id) -> {
            selectedFrom = parent.getItemAtPosition(position).toString();
            if (selectedFrom.equals(selectedTo)) {
                // If same as 'to' selection, swap them
                swapSelections();
            } else {
                // Update the selected unit
                selectedFrom = fromSpinner.getText().toString();
            }
        });

        toSpinner.setOnItemClickListener((parent, view, position, id) -> {
            selectedTo = parent.getItemAtPosition(position).toString();
            if (selectedFrom.equals(selectedTo)) {
                // If same as 'from' selection, swap them
                swapSelections();
            } else {
                // Update the selected unit
                selectedTo = toSpinner.getText().toString();
            }
        });

        // Set initial selections
        selectedFrom = (String) adapter.getItem(0);
        selectedTo = (String) adapter.getItem(1);

        // Set up swap button
        swapButton.setOnClickListener(v -> swapSelections());

        // Set up convert button
        convertButton.setOnClickListener(v -> convertUnits());
    }

    private void swapSelections() {
        String temp = fromSpinner.getText().toString();
        fromSpinner.setText(toSpinner.getText().toString(), false);
        toSpinner.setText(temp, false);
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        // This method is kept for backward compatibility
        // The actual selection handling is now done through OnItemClickListener
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {
        // Do nothing
    }

    private void convertUnits() {
        // Get input value
        String inputStr = inputValue.getText().toString().trim();
        Log.d("ConvertUnits", "Input string: " + inputStr);

        if (TextUtils.isEmpty(inputStr)) {
            Toast.makeText(this, "Please enter a value to convert", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double input = Double.parseDouble(inputStr);
            double result = 0;
            String fromUnit = fromSpinner.getText().toString().trim();
            String toUnit = toSpinner.getText().toString().trim();

            Log.d("ConvertUnits", "Converting " + input + " from " + fromUnit + " to " + toUnit);

            // Length conversions
            if (fromUnit.equals("cm") && toUnit.equals("inch")) {
                result = input / 2.54;
            } else if (fromUnit.equals("m") && toUnit.equals("ft")) {
                result = input * 3.28084;
            }
            // Weight conversions
            else if (fromUnit.equals("kg") && toUnit.equals("lb")) {
                result = input * 2.20462;
            } else if (fromUnit.equals("g") && toUnit.equals("oz")) {
                result = input * 0.035274;
            }
            // Temperature conversions
            else if (fromUnit.equals("°C") && toUnit.equals("°F")) {
                result = (input * 9/5) + 32;
            } else if (fromUnit.equals("°C") && toUnit.equals("K")) {
                result = input + 273.15;
            }
            // Area conversions
            else if (fromUnit.equals("m²") && toUnit.equals("ft²")) {
                result = input * 10.764;
            }
            // Volume conversions
            else if (fromUnit.equals("L") && toUnit.equals("gal")) {
                result = input * 0.264172;
            }
            // Time conversions
            else if (fromUnit.equals("hr") && toUnit.equals("min")) {
                result = input * 60;
            }
            // Add reverse conversions
            else if (fromUnit.equals("inch") && toUnit.equals("cm")) {
                result = input * 2.54;
            } else if (fromUnit.equals("ft") && toUnit.equals("m")) {
                result = input / 3.28084;
            } else if (fromUnit.equals("lb") && toUnit.equals("kg")) {
                result = input / 2.20462;
            } else if (fromUnit.equals("oz") && toUnit.equals("g")) {
                result = input / 0.035274;
            } else if (fromUnit.equals("°F") && toUnit.equals("°C")) {
                result = (input - 32) * 5/9;
            } else if (fromUnit.equals("K") && toUnit.equals("°C")) {
                result = input - 273.15;
            } else if (fromUnit.equals("ft²") && toUnit.equals("m²")) {
                result = input / 10.764;
            } else if (fromUnit.equals("gal") && toUnit.equals("L")) {
                result = input / 0.264172;
            } else if (fromUnit.equals("min") && toUnit.equals("hr")) {
                result = input / 60;
            } else if (fromUnit.equals("min") && toUnit.equals("sec")) {
                result = input * 60;
            } else if (fromUnit.equals("sec") && toUnit.equals("min")) {
                result = input / 60;
            } else if (fromUnit.equals("ml") && toUnit.equals("fl oz")) {
                result = input * 0.033814;
            } else if (fromUnit.equals("fl oz") && toUnit.equals("ml")) {
                result = input / 0.033814;
            } else if (fromUnit.equals("in²") && toUnit.equals("m²")) {
                result = input * 0.00064516;
            } else if (fromUnit.equals("yd²") && toUnit.equals("m²")) {
                result = input * 0.836127;
            } else if (fromUnit.equals("m²") && toUnit.equals("in²")) {
                result = input / 0.00064516;
            } else if (fromUnit.equals("m²") && toUnit.equals("yd²")) {
                result = input / 0.836127;
            } else if (fromUnit.equals(toUnit)) {
                result = input; // Same unit, no conversion needed
            } else {
                Toast.makeText(this, "Conversion not supported yet", Toast.LENGTH_SHORT).show();
                return;
            }

            // Format the result to show only necessary decimal places
            String resultStr;
            if (result == (long) result) {
                resultStr = String.format("%d", (long) result);
            } else {
                resultStr = String.format("%.2f", result);
            }

            Log.d("ConvertUnits", "Conversion result: " + resultStr);
            resultText.setText(resultStr);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid number", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "An error occurred during conversion", Toast.LENGTH_SHORT).show();
        }
    }
}