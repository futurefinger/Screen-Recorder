package sim.ami.com.myapplication;

import android.content.Intent;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ami.com.ami.utils.Utils;
import com.ami.customui.GalleryAdapter;
import com.bumptech.glide.Glide;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

import java.io.File;
import java.util.ArrayList;

import static android.os.Environment.DIRECTORY_MOVIES;

public class gallery extends AppCompatActivity {

    private RecyclerView recyclerView;
    private GalleryAdapter galleryAdapter;
    private InterstitialAd mInterstitialAd;
    private AdView mAdView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        // Banner Ad
        mAdView = findViewById(R.id.adView);
        AdRequest adRequest = new AdRequest.Builder().build();
        mAdView.loadAd(adRequest);

        // ActionBar back button
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        // RecyclerView setup
        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setHasFixedSize(true);
        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(mLayoutManager);

        // Load Interstitial Ad
        loadInterstitialAd();
    }

    private void loadInterstitialAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(this,
                getResources().getString(R.string.instertitial_ad_unit_id),
                adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        mInterstitialAd = interstitialAd;
                        mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override
                            public void onAdDismissedFullScreenContent() {
                                loadInterstitialAd(); // reload after dismiss
                            }
                        });
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();

        File folder = new File(Environment.getExternalStoragePublicDirectory(DIRECTORY_MOVIES) + "/VIDRecorder");
        ArrayList<File> listVideo = Utils.getAllFile(folder,"video");
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();

        int size = listVideo.size();
        for (int i = 0; i < size; i++) {
            try {
                retriever.setDataSource(this, Uri.fromFile(listVideo.get(i)));
            } catch (Exception e) {
                Log.e("Exception", "Remove video i = " + i + " - " + listVideo.get(i).getName());
                File file = listVideo.get(i);
                listVideo.remove(i);
                file.delete();
                size--;
                i--;
            }
        }

        galleryAdapter = new GalleryAdapter(listVideo, this);
        recyclerView.setAdapter(galleryAdapter);
    }

    @Override
    public void onBackPressed() {
        if (mInterstitialAd != null) {
            mInterstitialAd.show(this);
        }
        sendCommandToService();
        super.onBackPressed();
    }

    private void sendCommandToService() {
        Intent intent = new Intent(this, ChatHeadService.class);
        intent.putExtra(Constant.COMMAND, Constant.CMD_UPDATE_CONFIG);
        startService(intent);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
