package com.automarket.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.automarket.app.R;
import com.automarket.app.utils.FormatUtils;

import java.util.List;

public class GalleryImageAdapter extends RecyclerView.Adapter<GalleryImageAdapter.SlideViewHolder> {

    private final Context context;
    private final List<String> imageSources;

    public GalleryImageAdapter(Context context, List<String> imageSources) {
        this.context = context;
        this.imageSources = imageSources;
    }

    @NonNull
    @Override
    public SlideViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_gallery_image, parent, false);
        return new SlideViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SlideViewHolder holder, int position) {
        String src = imageSources.get(position);
        if (src.startsWith("URI:")) {
            FormatUtils.loadVehicleImage(context, holder.ivSlide, src.substring(4), "toyota_corolla");
        } else if (src.startsWith("RES:")) {
            FormatUtils.loadVehicleImage(context, holder.ivSlide, "", src.substring(4));
        } else {
            FormatUtils.loadVehicleImage(context, holder.ivSlide, "", src);
        }
    }

    @Override
    public int getItemCount() {
        return imageSources.size();
    }

    static class SlideViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivSlide;

        SlideViewHolder(@NonNull View itemView) {
            super(itemView);
            ivSlide = itemView.findViewById(R.id.ivGallerySlide);
        }
    }
}
