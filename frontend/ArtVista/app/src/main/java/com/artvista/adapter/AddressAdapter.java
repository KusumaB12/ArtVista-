package com.artvista.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.artvista.R;
import com.artvista.models.Address;

import java.util.List;

public class AddressAdapter extends RecyclerView.Adapter<AddressAdapter.AddressViewHolder> {

    private List<Address> addresses;
    private String selectedAddressId;
    private OnAddressClickListener listener;

    public interface OnAddressClickListener {
        void onAddressSelected(Address address);
        void onEditAddress(Address address);
        void onDeleteAddress(Address address);
    }

    public AddressAdapter(List<Address> addresses, String selectedAddressId, OnAddressClickListener listener) {
        this.addresses = addresses;
        this.selectedAddressId = selectedAddressId;
        this.listener = listener;
    }

    public void setAddresses(List<Address> addresses, String selectedAddressId) {
        this.addresses = addresses;
        this.selectedAddressId = selectedAddressId;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AddressViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_address, parent, false);
        return new AddressViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AddressViewHolder holder, int position) {
        Address address = addresses.get(position);
        holder.tvName.setText(address.getName());
        holder.tvFullAddress.setText(address.getFullAddress());
        holder.tvPhone.setText(address.getPhone());

        holder.rbSelected.setChecked(address.getId().equals(selectedAddressId));

        holder.itemView.setOnClickListener(v -> listener.onAddressSelected(address));
        holder.rbSelected.setOnClickListener(v -> listener.onAddressSelected(address));

        holder.ivEdit.setOnClickListener(v -> listener.onEditAddress(address));
        holder.ivDelete.setOnClickListener(v -> listener.onDeleteAddress(address));
    }

    @Override
    public int getItemCount() {
        return addresses.size();
    }

    static class AddressViewHolder extends RecyclerView.ViewHolder {
        RadioButton rbSelected;
        TextView tvName, tvFullAddress, tvPhone;
        ImageView ivEdit, ivDelete;

        public AddressViewHolder(@NonNull View itemView) {
            super(itemView);
            rbSelected = itemView.findViewById(R.id.rbSelected);
            tvName = itemView.findViewById(R.id.tvAddressName);
            tvFullAddress = itemView.findViewById(R.id.tvFullAddress);
            tvPhone = itemView.findViewById(R.id.tvAddressPhone);
            ivEdit = itemView.findViewById(R.id.ivEditAddress);
            ivDelete = itemView.findViewById(R.id.ivDeleteAddress);
        }
    }
}
