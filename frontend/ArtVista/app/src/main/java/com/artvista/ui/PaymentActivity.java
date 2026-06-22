package com.artvista.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.artvista.R;
import com.google.android.material.card.MaterialCardView;
import com.razorpay.Checkout;
import com.razorpay.PaymentResultListener;

import org.json.JSONObject;

public class PaymentActivity extends AppCompatActivity implements PaymentResultListener {

    private static final String TAG = "PaymentActivity";
    private RadioButton rbUpi, rbPhonePe, rbPaytm, rbCreditCard, rbDebitCard;
    private MaterialCardView cardUpi, cardPhonePe, cardPaytm, cardCreditCard, cardDebitCard;
    private Button btnConfirmPayment;
    private double totalAmount = 0;
    private String selectedMethod = "upi";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        // Preload Razorpay
        Checkout.preload(getApplicationContext());

        totalAmount = getIntent().getDoubleExtra("total_amount", 0);

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        rbUpi = findViewById(R.id.rbUpi);
        rbPhonePe = findViewById(R.id.rbPhonePe);
        rbPaytm = findViewById(R.id.rbPaytm);
        rbCreditCard = findViewById(R.id.rbCreditCard);
        rbDebitCard = findViewById(R.id.rbDebitCard);
        
        cardUpi = findViewById(R.id.cardUpi);
        cardPhonePe = findViewById(R.id.cardPhonePe);
        cardPaytm = findViewById(R.id.cardPaytm);
        cardCreditCard = findViewById(R.id.cardCreditCard);
        cardDebitCard = findViewById(R.id.cardDebitCard);
        
        btnConfirmPayment = findViewById(R.id.btnConfirmPayment);
        
        if (totalAmount > 0) {
            btnConfirmPayment.setText("Pay ₹" + String.format("%.2f", totalAmount));
        }
    }

    private void setupClickListeners() {
        cardUpi.setOnClickListener(v -> selectPayment("upi"));
        cardPhonePe.setOnClickListener(v -> selectPayment("phonepe"));
        cardPaytm.setOnClickListener(v -> selectPayment("paytm"));
        cardCreditCard.setOnClickListener(v -> selectPayment("credit"));
        cardDebitCard.setOnClickListener(v -> selectPayment("debit"));

        btnConfirmPayment.setOnClickListener(v -> {
            startPayment();
        });
    }

    private void startPayment() {
        final Checkout checkout = new Checkout();
        checkout.setKeyID("rzp_test_T3YblkE0yymbxH");

        try {
            JSONObject options = new JSONObject();
            options.put("name", "ArtVista");
            options.put("description", "Art Purchase");
            options.put("image", "https://s3.amazonaws.com/rzp-mobile/images/rzp.png");
            options.put("theme.color", "#E91E63"); // primary_pink color
            options.put("currency", "INR");
            options.put("amount", (int)(totalAmount * 100)); // amount in paise

            // Pre-selecting payment method if possible
            if ("phonepe".equals(selectedMethod)) {
                options.put("prefill.method", "upi");
                options.put("prefill.vpa", ""); // Optional: can be prefilled if known
            } else if ("paytm".equals(selectedMethod)) {
                options.put("prefill.method", "wallet");
                options.put("prefill.wallet", "paytm");
            }

            JSONObject retryObj = new JSONObject();
            retryObj.put("enabled", true);
            retryObj.put("max_count", 4);
            options.put("retry", retryObj);

            checkout.open(this, options);

        } catch(Exception e) {
            Log.e(TAG, "Error in starting Razorpay Checkout", e);
            Toast.makeText(this, "Error in payment: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onPaymentSuccess(String razorpayPaymentID) {
        Toast.makeText(this, "Payment Successful: " + razorpayPaymentID, Toast.LENGTH_SHORT).show();
        confirmAndFinish("Razorpay (" + razorpayPaymentID + ") - " + selectedMethod);
    }

    @Override
    public void onPaymentError(int code, String response) {
        Log.e(TAG, "Payment failed: " + code + " " + response);
        Toast.makeText(this, "Payment Failed: " + response, Toast.LENGTH_SHORT).show();
    }

    private void confirmAndFinish(String method) {
        Intent data = new Intent();
        data.putExtra("payment_method", method);
        setResult(RESULT_OK, data);
        finish();
    }

    private void selectPayment(String type) {
        selectedMethod = type;
        rbUpi.setChecked("upi".equals(type));
        rbPhonePe.setChecked("phonepe".equals(type));
        rbPaytm.setChecked("paytm".equals(type));
        rbCreditCard.setChecked("credit".equals(type));
        rbDebitCard.setChecked("debit".equals(type));
        
        cardUpi.setStrokeWidth("upi".equals(type) ? 4 : 0);
        cardPhonePe.setStrokeWidth("phonepe".equals(type) ? 4 : 0);
        cardPaytm.setStrokeWidth("paytm".equals(type) ? 4 : 0);
        cardCreditCard.setStrokeWidth("credit".equals(type) ? 4 : 0);
        cardDebitCard.setStrokeWidth("debit".equals(type) ? 4 : 0);
    }
}
