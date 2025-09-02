package com.ami.customui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.io.File;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

import sim.ami.com.myapplication.Constant;
import sim.ami.com.myapplication.R;



public class GalleryAdapter extends RecyclerView.Adapter<GalleryAdapter.MyViewHolder> {

    private final ArrayList<File> moviesList;
    private final Context context;

    public static class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView name, duration, size;
        public ImageView thumbnail, playVideo, shareAction, deleteButton;

        public MyViewHolder(View view) {
            super(view);
            name = view.findViewById(R.id.textViewName);
            duration = view.findViewById(R.id.textViewDuration);
            size = view.findViewById(R.id.textViewSize);
            thumbnail = view.findViewById(R.id.imageViewThumbanail);
            playVideo = view.findViewById(R.id.imageViewPlay);
            shareAction = view.findViewById(R.id.imageButtonShare);
            deleteButton = view.findViewById(R.id.imageButtonDelete);
        }
    }

    public GalleryAdapter(ArrayList<File> moviesList, Context context) {
        this.moviesList = moviesList;
        this.context = context;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.gallery_item_layout, parent, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        File movie = moviesList.get(position);

        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        retriever.setDataSource(context, Uri.fromFile(movie));
        String time = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
        long timeInMillisec = Long.parseLong(time);
        String timeFormat = String.format("%d min : %d sec",
                TimeUnit.MILLISECONDS.toMinutes(timeInMillisec),
                TimeUnit.MILLISECONDS.toSeconds(timeInMillisec) -
                        TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(timeInMillisec)));

        holder.name.setText(movie.getName());
        holder.duration.setText(timeFormat);
        holder.size.setText(String.format("%d Mb", movie.length() / (1024 * 1024)));
        Glide.with(context).load(movie).into(holder.thumbnail);

        holder.playVideo.setOnClickListener(v -> playResult(holder.getAdapterPosition()));
        holder.shareAction.setOnClickListener(v -> shareVideo(holder.getAdapterPosition()));
        holder.deleteButton.setOnClickListener(v -> confirmDeleteVideo(holder.getAdapterPosition()));
    }

    @Override
    public int getItemCount() {
        return moviesList.size();
    }

    private void deleteVideo(int index) {
        moviesList.remove(index);
        notifyDataSetChanged();
    }

    private void confirmDeleteVideo(final int index) {
        new AlertDialog.Builder(context)
                .setMessage(R.string.dialog_confirm_delete)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    new VideoDelete(moviesList.get(index)).run();
                    deleteVideo(index);
                    dialog.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }

    private static class VideoDelete implements Runnable {
        private final File mFile;

        private VideoDelete(File file) {
            this.mFile = file;
        }

        @Override
        public void run() {
            try {
                if (mFile.exists()) {
                    mFile.delete();
                }
            } catch (Exception e) {
                Log.e("DeleteFile Exception", e.toString());
            }
        }
    }

    private void shareVideo(int index) {
        Intent sharingIntent = new Intent(Intent.ACTION_SEND);
        Uri screenshotUri = Uri.fromFile(moviesList.get(index));
        sharingIntent.setType("video/*");
        sharingIntent.putExtra(Intent.EXTRA_STREAM, screenshotUri);
        context.startActivity(Intent.createChooser(sharingIntent, "Share Video"));
    }

    private void playResult(int index) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        Uri screenshotUri = Uri.fromFile(moviesList.get(index));
        intent.setDataAndType(screenshotUri, "video/mp4");
        context.startActivity(intent);
    }
}
