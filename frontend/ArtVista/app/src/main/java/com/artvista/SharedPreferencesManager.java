package com.artvista;

import android.content.Context;
import android.content.SharedPreferences;

import com.artvista.models.Address;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class SharedPreferencesManager {
    private static final String PREF_NAME = "artvista_prefs";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_TYPE = "user_type";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_ADDRESSES = "user_addresses";
    private static final String KEY_SELECTED_ADDRESS_ID = "selected_address_id";

    private static SharedPreferences sharedPreferences;
    private static SharedPreferencesManager instance;
    private final Gson gson;

    private SharedPreferencesManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
    }

    public static SharedPreferencesManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPreferencesManager(context);
        }
        return instance;
    }

    public void saveToken(String token) {
        sharedPreferences.edit().putString(KEY_TOKEN, token).apply();
    }

    public String getToken() {
        return sharedPreferences.getString(KEY_TOKEN, null);
    }

    public void saveUserData(String userId, String name, String email, String userType) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_USER_ID, userId);
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putString(KEY_USER_TYPE, userType);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    public String getUserId() {
        return sharedPreferences.getString(KEY_USER_ID, null);
    }

    public String getUserName() {
        return sharedPreferences.getString(KEY_USER_NAME, null);
    }

    public String getUserEmail() {
        return sharedPreferences.getString(KEY_USER_EMAIL, null);
    }

    public String getUserType() {
        return sharedPreferences.getString(KEY_USER_TYPE, null);
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public void clearAll() {
        sharedPreferences.edit().clear().apply();
    }

    // Address Management
    public List<Address> getAddresses() {
        String json = sharedPreferences.getString(KEY_ADDRESSES, null);
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<List<Address>>() {}.getType();
        return gson.fromJson(json, type);
    }

    public void saveAddresses(List<Address> addresses) {
        String json = gson.toJson(addresses);
        sharedPreferences.edit().putString(KEY_ADDRESSES, json).apply();
    }

    public void addAddress(Address address) {
        List<Address> addresses = getAddresses();
        if (addresses.size() >= 5) {
            // Logic to handle limit should be in UI, but here we can just not add
            return;
        }
        addresses.add(address);
        saveAddresses(addresses);
        if (addresses.size() == 1) {
            setSelectedAddressId(address.getId());
        }
    }

    public void updateAddress(Address updatedAddress) {
        List<Address> addresses = getAddresses();
        for (int i = 0; i < addresses.size(); i++) {
            if (addresses.get(i).getId().equals(updatedAddress.getId())) {
                addresses.set(i, updatedAddress);
                break;
            }
        }
        saveAddresses(addresses);
    }

    public void deleteAddress(String addressId) {
        List<Address> addresses = getAddresses();
        Address toRemove = null;
        for (Address a : addresses) {
            if (a.getId().equals(addressId)) {
                toRemove = a;
                break;
            }
        }
        if (toRemove != null) {
            addresses.remove(toRemove);
            saveAddresses(addresses);
            if (getSelectedAddressId() != null && getSelectedAddressId().equals(addressId)) {
                if (!addresses.isEmpty()) {
                    setSelectedAddressId(addresses.get(0).getId());
                } else {
                    setSelectedAddressId(null);
                }
            }
        }
    }

    public String getSelectedAddressId() {
        return sharedPreferences.getString(KEY_SELECTED_ADDRESS_ID, null);
    }

    public void setSelectedAddressId(String addressId) {
        sharedPreferences.edit().putString(KEY_SELECTED_ADDRESS_ID, addressId).apply();
    }

    public Address getSelectedAddress() {
        String id = getSelectedAddressId();
        if (id == null) return null;
        List<Address> addresses = getAddresses();
        for (Address a : addresses) {
            if (a.getId().equals(id)) return a;
        }
        return null;
    }
}
