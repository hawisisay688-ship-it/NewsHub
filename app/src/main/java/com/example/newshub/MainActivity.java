
package com.example.newshub;

import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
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

    LinearLayout main, newsContainer, tabs;
    ProgressBar progressBar;
    Button refreshButton;
    TextView ethiopiaTab, internationalTab, themeButton;

    String currentCategory = "Ethiopian News";
    boolean darkMode = false;

    int navy = Color.rgb(23, 43, 77);
    int gold = Color.rgb(214, 166, 75);

    int backgroundColor, cardColor, textColor, mutedColor;

    OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildInterface();
        loadNews();
    }

    private int dp(float value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    private void updateColors() {
        if (darkMode) {
            backgroundColor = Color.rgb(18, 25, 38);
            cardColor = Color.rgb(35, 45, 62);
            textColor = Color.WHITE;
            mutedColor = Color.rgb(190, 200, 215);
        } else {
            backgroundColor = Color.rgb(245, 247, 250);
            cardColor = Color.WHITE;
            textColor = Color.rgb(35, 45, 60);
            mutedColor = Color.rgb(110, 120, 135);
        }
    }

    private void buildInterface() {

        updateColors();

        main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setBackgroundColor(backgroundColor);

        // HEADER

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(20), dp(22), dp(20), dp(22));
        header.setBackgroundColor(navy);

        LinearLayout titleArea = new LinearLayout(this);
        titleArea.setOrientation(LinearLayout.VERTICAL);

        TextView heading = new TextView(this);
        heading.setText("NewsHub");
        heading.setTextSize(27);
        heading.setTextColor(Color.WHITE);
        heading.setTypeface(Typeface.create(
                "sans-serif-medium", Typeface.BOLD));

        TextView subtitle = new TextView(this);
        subtitle.setText("YOUR WORLD. YOUR NEWS.");
        subtitle.setTextSize(11);
        subtitle.setTextColor(Color.rgb(220, 225, 235));

        titleArea.addView(heading);
        titleArea.addView(subtitle);

        themeButton = new TextView(this);
        themeButton.setText(darkMode ? "☀" : "☾");
        themeButton.setTextSize(25);
        themeButton.setTextColor(Color.WHITE);
        themeButton.setGravity(Gravity.CENTER);
        themeButton.setBackground(rounded(
                Color.rgb(48, 68, 98), 30));
        themeButton.setOnClickListener(v -> {
            darkMode = !darkMode;
            buildInterface();
            loadNews();
        });

        header.addView(titleArea,
                new LinearLayout.LayoutParams(0, -2, 1));
        header.addView(themeButton,
                new LinearLayout.LayoutParams(dp(48), dp(48)));

        main.addView(header);

        // SECTION TITLE

        TextView section = new TextView(this);
        section.setText("Discover the latest");
        section.setTextSize(21);
        section.setTextColor(textColor);
        section.setTypeface(Typeface.DEFAULT_BOLD);
        section.setPadding(dp(20), dp(20), dp(20), dp(10));

        main.addView(section);

        // CATEGORY TABS

        tabs = new LinearLayout(this);
        tabs.setPadding(dp(16), dp(5), dp(16), dp(12));

        ethiopiaTab = createTab("Ethiopian News");
        internationalTab = createTab("International");

        tabs.addView(ethiopiaTab,
                new LinearLayout.LayoutParams(0, dp(48), 1));

        tabs.addView(internationalTab,
                new LinearLayout.LayoutParams(0, dp(48), 1));

        main.addView(tabs);
        updateTabs();

        ethiopiaTab.setOnClickListener(v -> {
            currentCategory = "Ethiopian News";
            updateTabs();
            loadNews();
        });

        internationalTab.setOnClickListener(v -> {
            currentCategory = "International News";
            updateTabs();
            loadNews();
        });

        // REFRESH BUTTON

        refreshButton = new Button(this);
        refreshButton.setText("↻   Refresh News");
        refreshButton.setTextColor(navy);
        refreshButton.setTextSize(14);
        refreshButton.setAllCaps(false);
        refreshButton.setBackground(rounded(gold, 12));

        LinearLayout.LayoutParams refreshParams =
                new LinearLayout.LayoutParams(-1, dp(48));

        refreshParams.setMargins(dp(20), dp(4), dp(20), dp(12));

        main.addView(refreshButton, refreshParams);
        refreshButton.setOnClickListener(v -> loadNews());

        // LOADING INDICATOR

        progressBar = new ProgressBar(this);
        progressBar.setVisibility(View.GONE);

        LinearLayout.LayoutParams progressParams =
                new LinearLayout.LayoutParams(-2, -2);

        progressParams.gravity = Gravity.CENTER;
        main.addView(progressBar, progressParams);

        // NEWS LIST

        ScrollView scroll = new ScrollView(this);

        newsContainer = new LinearLayout(this);
        newsContainer.setOrientation(LinearLayout.VERTICAL);
        newsContainer.setPadding(dp(18), dp(10),
                dp(18), dp(20));

        scroll.addView(newsContainer);

        main.addView(scroll,
                new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(main);
    }

    private TextView createTab(String name) {

        TextView tab = new TextView(this);
        tab.setText(name);
        tab.setTextSize(13);
        tab.setGravity(Gravity.CENTER);
        tab.setTypeface(Typeface.DEFAULT_BOLD);
        tab.setAllCaps(false);

        return tab;
    }

    private void updateTabs() {

        if (ethiopiaTab == null) return;

        boolean ethiopia =
                currentCategory.equals("Ethiopian News");

        ethiopiaTab.setBackground(rounded(
                ethiopia ? navy : cardColor, 12));

        ethiopiaTab.setTextColor(
                ethiopia ? Color.WHITE : textColor);

        internationalTab.setBackground(rounded(
                !ethiopia ? navy : cardColor, 12));

        internationalTab.setTextColor(
                !ethiopia ? Color.WHITE : textColor);
    }

    private void loadNews() {

        newsContainer.removeAllViews();

        progressBar.setVisibility(View.VISIBLE);
        refreshButton.setEnabled(false);

        TextView loading = new TextView(this);
        loading.setText("Loading your latest news...");
        loading.setTextSize(16);
        loading.setTextColor(mutedColor);
        loading.setGravity(Gravity.CENTER);
        loading.setPadding(10, dp(25), 10, dp(25));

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
                        showError("No internet connection. Please try again."));
            }

            @Override
            public void onResponse(Call call, Response response)
                    throws IOException {

                try (Response res = response) {

                    String result = res.body() != null
                            ? res.body().string() : "";

                    if (!res.isSuccessful()) {
                        throw new IOException(
                                "Server error: " + res.code());
                    }

                    JSONObject json = new JSONObject(result);

                    if (!"success".equalsIgnoreCase(
                            json.optString("status"))) {
                        throw new IOException(json.optString(
                                "message", "News could not be retrieved."));
                    }

                    JSONArray articles =
                            json.optJSONArray("results");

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
        heading.setTextSize(21);
        heading.setTextColor(textColor);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setPadding(4, dp(12), 4, dp(16));

        newsContainer.addView(heading);

        if (articles == null || articles.length() == 0) {
            showError("No news articles found. Please try again later.");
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

            JSONObject sourceObject =
                    article.optJSONObject("source");

            String source = sourceObject != null
                    ? sourceObject.optString("name", "")
                    : "";

            // ARTICLE CARD

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(18), dp(18), dp(18), dp(18));
            card.setBackground(rounded(cardColor, 16));
            card.setElevation(dp(3));

            TextView categoryLabel = new TextView(this);
            categoryLabel.setText(currentCategory.toUpperCase());
            categoryLabel.setTextSize(10);
            categoryLabel.setTextColor(gold);
            categoryLabel.setTypeface(Typeface.DEFAULT_BOLD);

            TextView storyTitle = new TextView(this);
            storyTitle.setText(title);
            storyTitle.setTextSize(18);
            storyTitle.setTextColor(textColor);
            storyTitle.setTypeface(Typeface.create(
                    "sans-serif-medium", Typeface.BOLD));
            storyTitle.setPadding(0, dp(10), 0, dp(10));

            TextView storyDescription = new TextView(this);
            storyDescription.setText(description);
            storyDescription.setTextSize(14);
            storyDescription.setTextColor(mutedColor);
            storyDescription.setLineSpacing(dp(3), 1);

            TextView storySource = new TextView(this);
            storySource.setText(source.isEmpty()
                    ? "NewsHub" : "Source: " + source);
            storySource.setTextSize(12);
            storySource.setTextColor(mutedColor);
            storySource.setPadding(0, dp(14), 0, dp(8));

            TextView readMore = new TextView(this);
            readMore.setText("READ FULL STORY  →");
            readMore.setTextSize(12);
            readMore.setTextColor(gold);
            readMore.setTypeface(Typeface.DEFAULT_BOLD);

            card.addView(categoryLabel);
            card.addView(storyTitle);
            card.addView(storyDescription);
            card.addView(storySource);
            card.addView(readMore);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(-1, -2);

            params.setMargins(0, 0, 0, dp(16));

            newsContainer.addView(card, params);

            card.setOnClickListener(v -> {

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
        error.setText("Unable to load news\n\n" + message
                + "\n\nPlease check your connection and refresh.");
        error.setTextSize(15);
        error.setTextColor(textColor);
        error.setGravity(Gravity.CENTER);
        error.setPadding(dp(20), dp(30), dp(20), dp(30));
        error.setBackground(rounded(cardColor, 16));

        newsContainer.addView(error);
    }
}
