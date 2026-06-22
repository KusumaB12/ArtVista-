package com.artvista.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.artvista.R;
import com.artvista.SharedPreferencesManager;
import com.artvista.adapter.AddressAdapter;
import com.artvista.adapter.CartAdapter;
import com.artvista.models.Address;
import com.artvista.models.CartItem;
import com.artvista.models.Order;
import com.artvista.network.ApiService;
import com.artvista.network.RetrofitClient;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.razorpay.Checkout;
import com.razorpay.PaymentResultListener;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CheckoutActivity extends AppCompatActivity implements AddressAdapter.OnAddressClickListener, PaymentResultListener {

    private static final String TAG = "CheckoutActivity";

    private RecyclerView rvOrderItems, rvAddresses;
    private CartAdapter cartAdapter;
    private AddressAdapter addressAdapter;
    private TextView tvSubtotal, tvFee, tvTotalAmount, tvAddAddress;
    private Button btnProceed;
    private Toolbar toolbar;

    private MaterialCardView cardPhonePe, cardPaytm, cardOther;
    private RadioButton rbPhonePe, rbPaytm, rbOther;
    private String selectedMethod = "phonepe";

    private List<CartItem> cartItems = new ArrayList<>();
    private SharedPreferencesManager prefManager;
    private double totalAmount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        prefManager = SharedPreferencesManager.getInstance(this);

        // Preload Razorpay
        Checkout.preload(getApplicationContext());

        initializeViews();
        setupToolbar();
        setupRecyclers();
        setupPaymentSelection();
        loadCartData();
        loadAddressData();

        tvAddAddress.setOnClickListener(v -> showAddressDialog(null));

        btnProceed.setOnClickListener(v -> {
            if (prefManager.getSelectedAddressId() == null) {
                Toast.makeText(this, "Please select or add a shipping address", Toast.LENGTH_SHORT).show();
                return;
            }
            if (totalAmount <= 0) {
                Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
                return;
            }
            startPayment();
        });
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        rvOrderItems = findViewById(R.id.rvOrderItems);
        rvAddresses = findViewById(R.id.rvAddresses);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvFee = findViewById(R.id.tvFee);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        tvAddAddress = findViewById(R.id.tvAddAddress);
        btnProceed = findViewById(R.id.btnProceedToPayment);

        cardPhonePe = findViewById(R.id.cardPhonePe);
        cardPaytm = findViewById(R.id.cardPaytm);
        cardOther = findViewById(R.id.cardOther);
        rbPhonePe = findViewById(R.id.rbPhonePe);
        rbPaytm = findViewById(R.id.rbPaytm);
        rbOther = findViewById(R.id.rbOther);
    }

    private void setupPaymentSelection() {
        cardPhonePe.setOnClickListener(v -> updateSelection("phonepe"));
        cardPaytm.setOnClickListener(v -> updateSelection("paytm"));
        cardOther.setOnClickListener(v -> updateSelection("other"));
    }

    private void updateSelection(String method) {
        selectedMethod = method;
        rbPhonePe.setChecked("phonepe".equals(method));
        rbPaytm.setChecked("paytm".equals(method));
        rbOther.setChecked("other".equals(method));

        cardPhonePe.setStrokeWidth("phonepe".equals(method) ? 4 : 0);
        cardPaytm.setStrokeWidth("paytm".equals(method) ? 4 : 0);
        cardOther.setStrokeWidth("other".equals(method) ? 4 : 0);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Checkout");
        }
    }

    private void setupRecyclers() {
        // Cart Recycler
        cartAdapter = new CartAdapter(this);
        rvOrderItems.setLayoutManager(new LinearLayoutManager(this));
        rvOrderItems.setAdapter(cartAdapter);

        // Address Recycler
        addressAdapter = new AddressAdapter(prefManager.getAddresses(), prefManager.getSelectedAddressId(), this);
        rvAddresses.setLayoutManager(new LinearLayoutManager(this));
        rvAddresses.setAdapter(addressAdapter);
    }

    private void loadCartData() {
        String token = prefManager.getToken();
        ApiService apiService = RetrofitClient.getApiService();

        apiService.getCart("Bearer " + token).enqueue(new Callback<ApiService.ApiResponse<ApiService.CartResponse>>() {
            @Override
            public void onResponse(@NonNull Call<ApiService.ApiResponse<ApiService.CartResponse>> call, @NonNull Response<ApiService.ApiResponse<ApiService.CartResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    ApiService.CartResponse cartData = response.body().data;
                    if (cartData != null && cartData.items != null) {
                        cartItems = cartData.items;
                        cartAdapter.setCartItems(cartItems);
                        calculateBill(cartData.total_price);
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiService.ApiResponse<ApiService.CartResponse>> call, @NonNull Throwable t) {
                Toast.makeText(CheckoutActivity.this, "Error loading cart", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadAddressData() {
        List<Address> addresses = prefManager.getAddresses();
        addressAdapter.setAddresses(addresses, prefManager.getSelectedAddressId());
    }

    private void calculateBill(double subtotal) {
        double fee = 50.0; // ₹50 processing fee
        totalAmount = subtotal + fee;

        tvSubtotal.setText(String.format(Locale.US, "₹%.2f", subtotal));
        tvFee.setText(String.format(Locale.US, "₹%.2f", fee));
        tvTotalAmount.setText(String.format(Locale.US, "₹%.2f", totalAmount));
    }

    private void showAddressDialog(@Nullable Address addressToEdit) {
        if (addressToEdit == null && prefManager.getAddresses().size() >= 5) {
            Toast.makeText(this, "Maximum 5 addresses allowed", Toast.LENGTH_SHORT).show();
            return;
        }

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_address, null);
        builder.setView(view);

        TextInputEditText etName = view.findViewById(R.id.etAddressName);
        TextInputEditText etStreet = view.findViewById(R.id.etStreet);
        TextInputEditText etCity = view.findViewById(R.id.etCity);
        TextInputEditText etState = view.findViewById(R.id.etState);
        TextInputEditText etPostalCode = view.findViewById(R.id.etPostalCode);
        TextInputEditText etPhone = view.findViewById(R.id.etAddressPhone);
        Button btnSave = view.findViewById(R.id.btnSaveAddress);
        Button btnCancel = view.findViewById(R.id.btnCancelAddress);
        TextView tvTitle = view.findViewById(R.id.tvDialogTitle);

        AlertDialog dialog = builder.create();

        if (addressToEdit != null) {
            tvTitle.setText("Edit Address");
            etName.setText(addressToEdit.getName());
            etStreet.setText(addressToEdit.getStreet());
            etCity.setText(addressToEdit.getCity());
            etState.setText(addressToEdit.getState());
            etPostalCode.setText(addressToEdit.getPostalCode());
            etPhone.setText(addressToEdit.getPhone());
        }

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String street = etStreet.getText().toString().trim();
            String city = etCity.getText().toString().trim();
            String state = etState.getText().toString().trim();
            String postalCode = etPostalCode.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();

            if (name.isEmpty() || street.isEmpty() || city.isEmpty() || state.isEmpty() || postalCode.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
                return;
            }

            if (addressToEdit == null) {
                Address newAddress = new Address(UUID.randomUUID().toString(), name, street, city, state, postalCode, phone);
                prefManager.addAddress(newAddress);
            } else {
                addressToEdit.setName(name);
                addressToEdit.setStreet(street);
                addressToEdit.setCity(city);
                addressToEdit.setState(state);
                addressToEdit.setPostalCode(postalCode);
                addressToEdit.setPhone(phone);
                prefManager.updateAddress(addressToEdit);
            }

            loadAddressData();
            dialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    @Override
    public void onAddressSelected(Address address) {
        prefManager.setSelectedAddressId(address.getId());
        loadAddressData();
    }

    @Override
    public void onEditAddress(Address address) {
        showAddressDialog(address);
    }

    @Override
    public void onDeleteAddress(Address address) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Address")
                .setMessage("Are you sure you want to delete this address?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    prefManager.deleteAddress(address.getId());
                    loadAddressData();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void startPayment() {
        final Checkout checkout = new Checkout();
        checkout.setKeyID("rzp_test_T3YblkE0yymbxH");

        try {
            JSONObject options = new JSONObject();
            options.put("name", "ArtVista");
            options.put("description", "Art Purchase");
            options.put("image", "https://s3.amazonaws.com/rzp-mobile/images/rzp.png");
            options.put("theme.color", "#FF3B5C"); // primary_pink
            options.put("currency", "INR");
            options.put("amount", (int)(totalAmount * 100)); // amount in paise

            // Pre-select payment method if possible
            if ("phonepe".equals(selectedMethod)) {
                options.put("prefill.method", "upi");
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
        Toast.makeText(this, "Payment Successful", Toast.LENGTH_SHORT).show();
        placeOrder("Razorpay (" + razorpayPaymentID + ") - " + selectedMethod);
    }

    @Override
    public void onPaymentError(int code, String response) {
        Log.e(TAG, "Payment failed: " + code + " " + response);
        Toast.makeText(this, "Payment Failed or Cancelled", Toast.LENGTH_SHORT).show();
    }

    private void placeOrder(String paymentMethod) {
        String token = prefManager.getToken();
        Address selectedAddress = prefManager.getSelectedAddress();

        if (selectedAddress == null) return;

        Map<String, String> shippingAddress = new HashMap<>();
        shippingAddress.put("street", selectedAddress.getStreet());
        shippingAddress.put("city", selectedAddress.getCity());
        shippingAddress.put("state", selectedAddress.getState());
        shippingAddress.put("postal_code", selectedAddress.getPostalCode());
        shippingAddress.put("country", "India");

        List<Map<String, Object>> itemsList = new ArrayList<>();
        for (CartItem item : cartItems) {
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("artwork_id", item.getArtwork_id());
            itemMap.put("quantity", item.getQuantity());
            itemMap.put("price", item.getPrice());
            itemsList.add(itemMap);
        }

        Map<String, Object> body = new HashMap<>();
        body.put("items", itemsList);
        body.put("shipping_address", shippingAddress);
        body.put("payment_method", paymentMethod);

        btnProceed.setEnabled(false);
        btnProceed.setText("Completing Order...");

        ApiService apiService = RetrofitClient.getApiService();
        apiService.createOrder(body, "Bearer " + token).enqueue(new Callback<ApiService.ApiResponse<Order>>() {
            @Override
            public void onResponse(@NonNull Call<ApiService.ApiResponse<Order>> call, @NonNull Response<ApiService.ApiResponse<Order>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    Toast.makeText(CheckoutActivity.this, "Order placed successfully!", Toast.LENGTH_LONG).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    btnProceed.setEnabled(true);
                    btnProceed.setText("Proceed to Payment");
                    Toast.makeText(CheckoutActivity.this, "Order failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiService.ApiResponse<Order>> call, @NonNull Throwable t) {
                btnProceed.setEnabled(true);
                btnProceed.setText("Proceed to Payment");
                Toast.makeText(CheckoutActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
