package gym.fitnessonphone;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText inputTotalCost, inputDistance, inputPeople;
    private CardView resultCardFuelShare;
    private TextView textFuelShareResult;
    private AppCompatButton btnCalculateFuelShare, btnCopyFuelShare, btnShareFuelShare, btnResetFuelShare;

    private final DecimalFormat df = new DecimalFormat("#0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // make sure this layout file is named activity_main.xml

        inputTotalCost = findViewById(R.id.inputTotalCost);
        inputDistance = findViewById(R.id.inputDistance);
        inputPeople = findViewById(R.id.inputPeople);

        resultCardFuelShare = findViewById(R.id.resultCardFuelShare);
        textFuelShareResult = findViewById(R.id.textFuelShareResult);

        btnCalculateFuelShare = findViewById(R.id.btnCalculateFuelShare);
        btnCopyFuelShare = findViewById(R.id.btnCopyFuelShare);
        btnShareFuelShare = findViewById(R.id.btnShareFuelShare);
        btnResetFuelShare = findViewById(R.id.btnResetFuelShare);

        btnCalculateFuelShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                calculateFuelShare();
            }
        });

        btnCopyFuelShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copyResultToClipboard();
            }
        });

        btnShareFuelShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                shareResult();
            }
        });

        btnResetFuelShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                resetForm();
            }
        });
    }

    private void calculateFuelShare() {
        String costStr = inputTotalCost.getText().toString().trim();
        String distStr = inputDistance.getText().toString().trim();
        String peopleStr = inputPeople.getText().toString().trim();

        boolean hasError = false;

        if (TextUtils.isEmpty(costStr)) {
            inputTotalCost.setError("Enter total fuel cost");
            hasError = true;
        }
        if (TextUtils.isEmpty(distStr)) {
            inputDistance.setError("Enter distance in km");
            hasError = true;
        }
        if (TextUtils.isEmpty(peopleStr)) {
            inputPeople.setError("Enter number of people");
            hasError = true;
        }
        if (hasError) return;

        double totalCost;
        double distance;
        int people;

        try {
            totalCost = Double.parseDouble(costStr);
            if (totalCost < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            inputTotalCost.setError("Enter a valid positive number");
            return;
        }

        try {
            distance = Double.parseDouble(distStr);
            if (distance <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            inputDistance.setError("Enter a valid distance greater than 0");
            return;
        }

        try {
            people = Integer.parseInt(peopleStr);
            if (people <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            inputPeople.setError("Enter a valid integer >= 1");
            return;
        }

        double costPerPerson = totalCost / people;
        double costPerKm = totalCost / distance;

        String resultText = "Cost per person: " + df.format(costPerPerson)
                + " (currency)\nCost per km: " + df.format(costPerKm) + " (currency/km)";

        textFuelShareResult.setText(resultText);
        resultCardFuelShare.setVisibility(View.VISIBLE);
        btnCopyFuelShare.setVisibility(View.VISIBLE);
        btnShareFuelShare.setVisibility(View.VISIBLE);
    }

    private void copyResultToClipboard() {
        String result = textFuelShareResult.getText().toString();
        if (TextUtils.isEmpty(result) || result.contains("--")) {
            Toast.makeText(this, "No result to copy", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("FuelShare Result", result);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Result copied to clipboard!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        String result = textFuelShareResult.getText().toString();
        if (TextUtils.isEmpty(result) || result.contains("--")) {
            Toast.makeText(this, "No result to share", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, "FuelShare result:\n" + result);
        sendIntent.setType("text/plain");
        Intent shareIntent = Intent.createChooser(sendIntent, "Share via");
        startActivity(shareIntent);
    }

    private void resetForm() {
        inputTotalCost.setText("");
        inputDistance.setText("");
        inputPeople.setText("");
        resultCardFuelShare.setVisibility(View.GONE);
        btnCopyFuelShare.setVisibility(View.GONE);
        btnShareFuelShare.setVisibility(View.GONE);
    }
}