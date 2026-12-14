
package com.example.newshub;

import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.content.Intent;
import android.net.Uri;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    LinearLayout newsContainer;
    ProgressBar progressBar;
    Button refreshButton;

    String currentCategory = "Ethiopian News";

    int navy = Color.rgb(23, 59, 101);
    int gold = Color.rgb(229, 169, 61);

    OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setBackgroundColor(Color.rgb(245, 247, 250));

        TextView heading = new TextView(this);
        heading.setText("NewsHub");
        heading.setTextSize(28);
        heading.setTextColor(Color.WHITE);
        heading.setTypeface(null, 1);
        heading.setPadding(20, 25, 20, 8);
        heading.setBackgroundColor(navy);

        TextView subtitle = new TextView(this);
        subtitle.setText("Your world. Your news.");
        subtitle.setTextSize(14);
        subtitle.setTextColor(Color.WHITE);
        subtitle.setPadding(20, 0, 20, 20);
        subtitle.setBackgroundColor(navy);

        main.addView(heading);
        main.addView(subtitle);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setPadding(8, 8, 8, 8);

        Button ethiopia = new Button(this);
        ethiopia.setText("Ethiopian News");

        Button international = new Button(this);
        international.setText("International");

        tabs.addView(ethiopia,
                new LinearLayout.LayoutParams(0, -2, 1));

        tabs.addView(international,
                new LinearLayout.LayoutParams(0, -2, 1));

        main.addView(tabs);

        refreshButton = new Button(this);
        refreshButton.setText("Refresh News");
        main.addView(refreshButton);

        progressBar = new ProgressBar(this);
        progressBar.setVisibility(View.GONE);
        main.addView(progressBar);

        ScrollView scroll = new ScrollView(this);

        newsContainer = new LinearLayout(this);
        newsContainer.setOrientation(LinearLayout.VERTICAL);
        newsContainer.setPadding(16, 12, 16, 16);

        scroll.addView(newsContainer);

        main.addView(scroll,
                new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(main);

        ethiopia.setOnClickListener(v -> {
            currentCategory = "Ethiopian News";
            loadNews();
        });

        international.setOnClickListener(v -> {
            currentCategory = "International News";
            loadNews();
        });

        refreshButton.setOnClickListener(v -> loadNews());

        loadNews();
    }

    private void loadNews() {

        newsContainer.removeAllViews();

        progressBar.setVisibility(View.VISIBLE);
        refreshButton.setEnabled(false);

        TextView loading = new TextView(this);
        loading.setText("Loading news... Please wait.");
        loading.setTextSize(17);
        loading.setPadding(10, 20, 10, 20);

        newsContainer.addView(loading);

        String apiKey = BuildConfig.NEWSDATA_API_KEY;

        if (apiKey == null || apiKey.trim().isEmpty()) {
            showError("API key is missing. Check your GitHub build secret.");
            return;
        }

        String url;

        if (currentCategory.equals("Ethiopian News")) {
            url = "https://newsdata.io/api/2/news"
                    + "?country=et&language=en&size=10";
        } else {
            url = "https://newsdata.io/api/2/news"
                    + "?exclude_country=et&language=en&size=10";
        }

        Request request = new Request.Builder()
                .url(url)
                .addHeader("X-ACCESS-KEY", apiKey)
                .build();

        client.newCall(request).enqueue(new Callback() {

            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        showError("No internet connection. Please check your internet and try again."));
            }

            @Override
            public void onResponse(Call call, Response response)
                    throws IOException {

                try (Response res = response) {

                    String result = res.body() != null
                            ? res.body().string() : "";

                    if (!res.isSuccessful()) {
                        throw new IOException("Server error: " + res.code());
                    }

                    JSONObject json = new JSONObject(result);

                    if (!"success".equalsIgnoreCase(
                            json.optString("status"))) {
                        String message = json.optString(
                                "message", "News could not be retrieved.");
                        throw new IOException(message);
                    }

                    JSONArray articles = json.optJSONArray("results");

                    runOnUiThread(() -> displayNews(articles));

                } catch (Exception e) {
                    runOnUiThread(() ->
                            showError("Unable to retrieve news: "
                                    + e.getMessage()));
                }
            }
        });
    }

    private void displayNews(JSONArray articles) {

        progressBar.setVisibility(View.GONE);
        refreshButton.setEnabled(true);
        newsContainer.removeAllViews();

        TextView heading = new TextView(this);
        heading.setText(currentCategory);
        heading.setTextSize(22);
        heading.setTextColor(navy);
        heading.setTypeface(null, 1);
        heading.setPadding(8, 12, 8, 16);

        newsContainer.addView(heading);

        if (articles == null || articles.length() == 0) {
            showError("No news articles were found. Try refreshing later.");
            return;
        }

        for (int i = 0; i < articles.length(); i++) {

            JSONObject article = articles.optJSONObject(i);

            if (article == null) continue;

            String title = article.optString(
                    "title", "Untitled article");

            String description = article.optString(
                    "meta_description",
                    "No description available.");

            String articleUrl = article.optString("url", "");

            JSONObject sourceObject = article.optJSONObject("source");

            String source = sourceObject != null
                    ? sourceObject.optString("name", "")
                    : "";

            TextView story = new TextView(this);

            story.setText(title
                    + "\n\n" + description
                    + (source.isEmpty() ? "" : "\n\nSource: " + source)
                    + "\n\nTap to read article");

            story.setTextSize(16);
            story.setTextColor(Color.DKGRAY);
            story.setPadding(18, 20, 18, 20);
            story.setBackgroundColor(Color.WHITE);
            story.setElevation(3);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(-1, -2);

            params.setMargins(0, 0, 0, 16);

            newsContainer.addView(story, params);

            story.setOnClickListener(v -> {

                if (!articleUrl.isEmpty()) {
                    Intent intent = new Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(articleUrl));
                    startActivity(intent);
                } else {
                    Toast.makeText(this,
                            "Article link unavailable.",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void showError(String message) {

        progressBar.setVisibility(View.GONE);
        refreshButton.setEnabled(true);
        newsContainer.removeAllViews();

        TextView error = new TextView(this);
        error.setText("Connection Error\n\n" + message
                + "\n\nPlease check your internet connection "
                + "and tap Refresh News.");

        error.setTextSize(17);
        error.setTextColor(Color.RED);
        error.setPadding(20, 25, 20, 25);
        error.setBackgroundColor(Color.WHITE);

        newsContainer.addView(error);
    }
}
