
package com.example.newshub;

import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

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
        main.addView(scroll);

        ethiopia.setOnClickListener(v ->
                showCategory("Ethiopian News"));

        international.setOnClickListener(v ->
                showCategory("International News"));

        showCategory("Latest News");

        setContentView(main);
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

        TextView message = new TextView(this);
        message.setText(
                "Welcome to NewsHub!\n\n" +
                "Your news articles will appear here.\n\n" +
                "Stay informed with Ethiopian and " +
                "international news."
        );
        message.setTextSize(17);
        message.setTextColor(Color.DKGRAY);
        message.setPadding(18, 24, 18, 24);
        message.setBackgroundColor(Color.WHITE);

        newsContainer.addView(message);
    }
}
