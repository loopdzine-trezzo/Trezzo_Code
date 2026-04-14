package com.trezzo.giveaway.views.activity;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.leocardz.link.preview.library.LinkPreviewCallback;
import com.leocardz.link.preview.library.SourceContent;
import com.leocardz.link.preview.library.TextCrawler;
import com.trezzo.giveaway.R;

import org.json.JSONException;
import org.json.JSONObject;

public class LinkPreview extends AppCompatActivity {

    private EditText etUrl;
    private Button btnGenerate;
    private ProgressBar progress;

    private View previewContainer;
    private TextView tvTitle, tvDescription, tvUrl;
    private ImageView ivPreviewImage;

    private TextCrawler textCrawler;

    private static final String TAG = "YouTubeAPI";
    // Replace with your API Key
    private static final String API_KEY = "AIzaSyDJ3PwTtbaqBhKONvrhdL1JW-nqWNA5nr8";

    // Channel ID for Sun News
    private static final String CHANNEL_ID = "xCayGTj74duyuerD";
    String handle = "polimernews";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_link_preview);

        textCrawler = new TextCrawler();

        etUrl = findViewById(R.id.etUrl);
        btnGenerate = findViewById(R.id.btnGenerate);
        progress = findViewById(R.id.progress);

        previewContainer = findViewById(R.id.previewContainer);
        tvTitle = findViewById(R.id.tvPreviewTitle);
        tvDescription = findViewById(R.id.tvPreviewDescription);
        tvUrl = findViewById(R.id.tvPreviewUrl);
        ivPreviewImage = findViewById(R.id.ivPreviewImage);

        btnGenerate.setOnClickListener(v ->
                startPreview()
        );

      //  fetchSubscriberCount();

    }

    private void fetchSubscriberCount() {
        String url = "https://www.googleapis.com/youtube/v3/channels"
                + "?part=statistics"
                + "&forHandle=" + handle
                + "&key=" + API_KEY;

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            JSONObject channel = response.getJSONArray("items")
                                    .getJSONObject(0);
                            JSONObject stats = channel.getJSONObject("statistics");
                            String subCount = stats.getString("subscriberCount");

                            Log.d(TAG, "Subscribers: " + subCount);
                            // You can update UI with subCount here

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e(TAG, "API Error: " + error.getMessage());
                    }
                });

        queue.add(request);
    }

    private void startPreview() {





        String url = etUrl.getText().toString().trim();
        if (url.isEmpty()) {
            etUrl.setError("Please enter a URL");
            return;
        }

        progress.setVisibility(View.VISIBLE);
 //       previewContainer.setVisibility(View.GONE);

        LinkPreviewCallback callback = new LinkPreviewCallback() {
            @Override
            public void onPre() {
                // Already showing progress; nothing extra here
            }

            @Override
            public void onPos(final SourceContent sourceContent, boolean isNull) {
                // This callback runs on a background thread – switch to UI thread
                runOnUiThread(() -> {
                    progress.setVisibility(View.GONE);

                    if (isNull || sourceContent == null || sourceContent.getFinalUrl() == null) {
                        Toast.makeText(LinkPreview.this,
                                "Unable to load preview", Toast.LENGTH_SHORT).show();
                        return;
                    }

          //          previewContainer.setVisibility(View.VISIBLE);

                    tvTitle.setText(sourceContent.getTitle());
                    tvDescription.setText(sourceContent.getDescription());
                    tvUrl.setText(sourceContent.getFinalUrl());


                    if (sourceContent.getImages() != null
                            && !sourceContent.getImages().isEmpty()) {
                        String imageUrl = sourceContent.getImages().get(0);
                        Glide.with(LinkPreview.this)
                                .load(imageUrl)
                                .into(ivPreviewImage);
                        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        ClipData clip = ClipData.newPlainText("copy", imageUrl);
                        clipboard.setPrimaryClip(clip);

                        Toast.makeText(LinkPreview.this, "Link Copied", Toast.LENGTH_SHORT).show();

                    } else {
                        ivPreviewImage.setImageResource(R.drawable.ic_launcher_foreground);
                    }
                });
            }
        };

        // This does the network work in background for you:
        textCrawler.makePreview(callback, url);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
//        if (textCrawler != null) {
//            textCrawler.cancel();  // cancel unfinished preview tasks
//        }
    }
}