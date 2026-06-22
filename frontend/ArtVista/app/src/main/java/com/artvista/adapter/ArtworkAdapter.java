package com.artvista.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.artvista.R;
import com.artvista.models.Artwork;
import com.artvista.network.RetrofitClient;
import com.artvista.ui.artworks.ArtworkDetailActivity;
import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class ArtworkAdapter extends RecyclerView.Adapter<ArtworkAdapter.ArtworkViewHolder> {

    private final Context context;
    private List<Artwork> artworks;

    public ArtworkAdapter(Context context) {
        this.context = context;
        this.artworks = new ArrayList<>();
    }

    public void setArtworks(List<Artwork> artworks) {
        this.artworks = artworks;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ArtworkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_artwork_card, parent, false);
        return new ArtworkViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ArtworkViewHolder holder, int position) {
        Artwork artwork = artworks.get(position);

        holder.tvArtistName.setText(artwork.getArtist_info() != null ? artwork.getArtist_info().getName() : "Unknown Artist");
        holder.tvCategory.setText(artwork.getCategory());
        holder.tvLikesCount.setText(String.valueOf(artwork.getLikes()));
        // Comments count is not in Artwork model, maybe a placeholder or another field
        holder.tvCommentsCount.setText("0"); 

        if (artwork.getImage_urls() != null && artwork.getImage_urls().length > 0) {
            String imageUrl = RetrofitClient.getSafeImageUrl(artwork.getImage_urls()[0]);
            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_placeholder)
                    .centerCrop()
                    .into(holder.ivArtwork);
        }

        if (artwork.getArtist_info() != null && artwork.getArtist_info().getProfile_image() != null) {
            String profileUrl = RetrofitClient.getSafeImageUrl(artwork.getArtist_info().getProfile_image());
            Glide.with(context)
                    .load(profileUrl)
                    .placeholder(R.drawable.ic_placeholder)
                    .circleCrop()
                    .into(holder.ivArtistProfile);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ArtworkDetailActivity.class);
            intent.putExtra("artwork_id", artwork.get_id());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return artworks.size();
    }

    public static class ArtworkViewHolder extends RecyclerView.ViewHolder {
        ImageView ivArtwork, ivArtistProfile, ivLike, ivComment, ivBookmark;
        TextView tvArtistName, tvCategory, tvLikesCount, tvCommentsCount;

        public ArtworkViewHolder(@NonNull View itemView) {
            super(itemView);
            ivArtwork = itemView.findViewById(R.id.ivArtwork);
            ivArtistProfile = itemView.findViewById(R.id.ivArtistProfile);
            tvArtistName = itemView.findViewById(R.id.tvArtistName);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            ivLike = itemView.findViewById(R.id.ivLike);
            tvLikesCount = itemView.findViewById(R.id.tvLikesCount);
            ivComment = itemView.findViewById(R.id.ivComment);
            tvCommentsCount = itemView.findViewById(R.id.tvCommentsCount);
            ivBookmark = itemView.findViewById(R.id.ivBookmark);
        }
    }
}
