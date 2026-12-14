
package com.example.newshub;

import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    LinearLayout newsContainer;

    int navy = Color.rgb(23, 59, 101);
    int gold = Color.rgb(229, 169, 61);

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
        tabs.setPadding(10, 12, 10, 12);

        Button ethiopia = new Button(this);
        ethiopia.setText("Ethiopian News");

        Button international = new Button(this);
        international.setText("International");

        tabs.addView(ethiopia,
                new LinearLayout.LayoutParams(0, -2, 1));

        tabs.addView(international,
                new LinearLayout.LayoutParams(0, -2, 1));

        main.addView(tabs);

        ScrollView scroll = new ScrollView(this);

        newsContainer = new LinearLayout(this);
        newsContainer.setOrientation(LinearLayout.VERTICAL);
        newsContainer.setPadding(16, 12, 16, 16);

        scroll.addView(newsContainer);

        main.addView(scroll,
                new LinearLayout.LayoutParams(
                        -1, 0, 1));

        ethiopia.setOnClickListener(v ->
                showCategory("Ethiopian News"));

        international.setOnClickListener(v ->
                showCategory("International News"));

        setContentView(main);

        showCategory("Latest News");
    }

    private void showCategory(String category) {

        newsContainer.removeAllViews();

        TextView title = new TextView(this);
        title.setText(category);
        title.setTextSize(22);
        title.setTextColor(navy);
        title.setTypeface(null, 1);
        title.setPadding(8, 12, 8, 16);

        newsContainer.addView(title);

        TextView notice = new TextView(this);
        notice.setText("DEMO CONTENT - Sample stories");
        notice.setTextSize(12);
        notice.setTextColor(Color.GRAY);
        notice.setPadding(8, 0, 8, 12);

        newsContainer.addView(notice);

        if (category.equals("Ethiopian News")) {

            addStory("Community Development",
                    "A sample story about community development and local information in Ethiopia.");

            addStory("Education Updates",
                    "A sample story about education, learning opportunities and schools.");

            addStory("Technology in Ethiopia",
                    "A sample story about technology and digital innovation.");

        } else if (category.equals("International News")) {

            addStory("World Updates",
                    "A sample story about international events and global developments.");

            addStory("Science and Technology",
                    "A sample story about scientific discoveries and technology.");

            addStory("Global Environment",
                    "A sample story about environmental awareness around the world.");

        } else {

            addStory("Ethiopian Headlines",
                    "Explore sample local news and information from Ethiopia.");

            addStory("International Headlines",
                    "Explore sample news topics from around the world.");
        }
    }

    private void addStory(String headline, String description) {

        TextView story = new TextView(this);

        story.setText(headline + "\n\n" +
                description + "\n\nTap to read more");

        story.setTextSize(16);
        story.setTextColor(Color.DKGRAY);
        story.setPadding(18, 20, 18, 20);
        story.setBackgroundColor(Color.WHITE);
        story.setElevation(3);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        -1, -2);

        params.setMargins(0, 0, 0, 16);

        newsContainer.addView(story, params);

        story.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle(headline)
                    .setMessage(description +
                            "\n\nThis is demonstration content. Live article content will be added when the news API is connected.")
                    .setPositiveButton("Close", null)
                    .show();

        });
    }
}
