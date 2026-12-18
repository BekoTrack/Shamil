package com.bekotrack.kirkpuan;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends Activity {
    private static final int[] VALUES = {5, 5, 5, 5, 15, 15, 10};
    private static final String[] NAMES = {
            "Sarı", "Sarı", "Sarı", "Sarı", "Kırmızı", "Kırmızı", "Mavi"
    };
    private static final int[] BALL_COLORS = {
            0xFFFFD166, 0xFFFFD166, 0xFFFFD166, 0xFFFFD166,
            0xFFFF647C, 0xFFFF647C, 0xFF55C7F3
    };
    private static final int BACKGROUND = 0xFF101A2B;
    private static final int SURFACE = 0xFF1A2940;
    private static final int MUTED = 0xFF9BAAC0;
    private static final int LIME = 0xFFB8F36B;

    private final Random random = new Random();
    private final List<BallChip> chips = new ArrayList<>();
    private boolean[] used = new boolean[VALUES.length];
    private int selectedBall = -1;
    private int score;
    private int shotsTaken;

    private TextView scoreView;
    private TextView shotsView;
    private TextView messageView;
    private TextView statusView;
    private Button shootButton;
    private LinearLayout ballRow;
    private LinearLayout resultCard;
    private boolean gameFinished;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);
        buildScreen();
        updateScreen();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BACKGROUND);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(18), dp(22), dp(26));
        scroll.addView(page);

        TextView eyebrow = text("PENALTI • HEDEF 40", 12, LIME, true);
        eyebrow.setLetterSpacing(0.12f);
        page.addView(eyebrow);

        TextView title = text("40 Puan", 34, Color.WHITE, true);
        title.setPadding(0, dp(5), 0, 0);
        page.addView(title);

        TextView intro = text("Topları kaleye gönder, tam 40 puanı yakala!", 15, MUTED, false);
        intro.setPadding(0, dp(3), 0, dp(20));
        page.addView(intro);

        LinearLayout scoreCard = column(SURFACE);
        scoreCard.setPadding(dp(18), dp(16), dp(18), dp(16));
        page.addView(scoreCard, matchWrap());

        LinearLayout scoreLine = new LinearLayout(this);
        scoreLine.setGravity(Gravity.CENTER_VERTICAL);
        scoreCard.addView(scoreLine);

        LinearLayout scoreCopy = column(Color.TRANSPARENT);
        scoreLine.addView(scoreCopy, new LinearLayout.LayoutParams(0, -2, 1));
        scoreCopy.addView(text("GÜNCEL SKOR", 11, MUTED, true));
        scoreView = text("0", 42, Color.WHITE, true);
        scoreView.setPadding(0, dp(2), 0, 0);
        scoreCopy.addView(scoreView);

        TextView target = text("40", 27, LIME, true);
        target.setGravity(Gravity.CENTER);
        target.setBackground(rounded(0xFF2C3B4D, dp(18)));
        scoreLine.addView(target, new LinearLayout.LayoutParams(dp(64), dp(64)));

        shotsView = text("Kalan top: 7", 13, MUTED, false);
        shotsView.setPadding(0, dp(8), 0, 0);
        scoreCard.addView(shotsView);

        TextView chooseTitle = text("Bir top seç", 19, Color.WHITE, true);
        chooseTitle.setPadding(0, dp(23), 0, dp(10));
        page.addView(chooseTitle);

        TextView chooseHint = text("Her topu bir kez kullanabilirsin.", 13, MUTED, false);
        chooseHint.setPadding(0, 0, 0, dp(11));
        page.addView(chooseHint);

        HorizontalScrollView horizontal = new HorizontalScrollView(this);
        horizontal.setHorizontalScrollBarEnabled(false);
        page.addView(horizontal, matchWrap());

        ballRow = new LinearLayout(this);
        ballRow.setOrientation(LinearLayout.HORIZONTAL);
        horizontal.addView(ballRow);
        createBallChips();

        shootButton = new Button(this);
        shootButton.setAllCaps(false);
        shootButton.setText("Önce bir top seç");
        shootButton.setTextSize(16);
        shootButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        shootButton.setTextColor(BACKGROUND);
        shootButton.setBackground(rounded(LIME, dp(14)));
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(-1, dp(56));
        buttonParams.topMargin = dp(18);
        page.addView(shootButton, buttonParams);
        shootButton.setOnClickListener(v -> takeShot());

        resultCard = column(SURFACE);
        resultCard.setPadding(dp(15), dp(13), dp(15), dp(13));
        LinearLayout.LayoutParams resultParams = matchWrap();
        resultParams.topMargin = dp(16);
        page.addView(resultCard, resultParams);

        statusView = text("KALEDE", 11, LIME, true);
        resultCard.addView(statusView);
        messageView = text("Şansını denemeye hazır mısın?", 14, Color.WHITE, false);
        messageView.setPadding(0, dp(5), 0, 0);
        resultCard.addView(messageView);

        setContentView(scroll);
    }

    private void createBallChips() {
        ballRow.removeAllViews();
        chips.clear();
        for (int i = 0; i < VALUES.length; i++) {
            final int index = i;
            LinearLayout chip = new LinearLayout(this);
            chip.setOrientation(LinearLayout.VERTICAL);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(14), dp(10), dp(14), dp(10));

            TextView name = text(NAMES[i].toUpperCase(), 11, BALL_COLORS[i], true);
            TextView value = text("+" + VALUES[i], 20, Color.WHITE, true);
            chip.addView(name);
            chip.addView(value);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(91), dp(78));
            params.rightMargin = dp(8);
            ballRow.addView(chip, params);
            chips.add(new BallChip(chip, name, value));
            chip.setOnClickListener(v -> selectBall(index));
        }
    }

    private void selectBall(int index) {
        if (gameFinished || used[index]) {
            return;
        }
        selectedBall = index;
        updateScreen();
    }

    private void takeShot() {
        if (gameFinished || selectedBall < 0 || used[selectedBall]) {
            return;
        }

        int ball = selectedBall;
        used[ball] = true;
        selectedBall = -1;
        shotsTaken++;

        boolean goal = random.nextInt(100) < 70;
        int change = goal ? VALUES[ball] : -VALUES[ball];
        score += change;

        if (score == 40) {
            gameFinished = true;
            statusView.setText("ŞAMPİYON!");
            statusView.setTextColor(LIME);
            messageView.setText("Gol! Tam 40 puan — kupayı kaldırdın! 🏆");
        } else if (shotsTaken == VALUES.length) {
            gameFinished = true;
            statusView.setText("MAÇ BİTTİ");
            statusView.setTextColor(0xFFFF9A9A);
            messageView.setText("Skorun " + score + ". Tam 40 için tekrar dene!");
        } else if (goal) {
            statusView.setText("GOOOL!");
            statusView.setTextColor(LIME);
            messageView.setText(NAMES[ball] + " top ile +" + VALUES[ball] + " puan kazandın.");
        } else {
            statusView.setText("KALECİ KURTARDI");
            statusView.setTextColor(0xFFFF9A9A);
            messageView.setText(NAMES[ball] + " top kaçtı: −" + VALUES[ball] + " puan.");
        }
        updateScreen();
    }

    private void updateScreen() {
        scoreView.setText(String.valueOf(score));
        shotsView.setText("Kalan top: " + (VALUES.length - shotsTaken));

        for (int i = 0; i < chips.size(); i++) {
            BallChip chip = chips.get(i);
            if (used[i]) {
                chip.container.setBackground(rounded(0xFF172235, dp(12)));
                chip.container.setAlpha(0.42f);
            } else {
                chip.container.setAlpha(1f);
                chip.container.setBackground(rounded(
                        i == selectedBall ? 0xFF34465E : 0xFF23334A, dp(12)));
            }
        }

        if (gameFinished) {
            shootButton.setText("Yeniden oyna");
            shootButton.setOnClickListener(v -> restartGame());
            return;
        }
        shootButton.setOnClickListener(v -> takeShot());
        shootButton.setEnabled(selectedBall >= 0);
        shootButton.setAlpha(selectedBall >= 0 ? 1f : 0.55f);
        shootButton.setText(selectedBall >= 0
                ? NAMES[selectedBall] + " topla şut çek"
                : "Önce bir top seç");
    }

    private void restartGame() {
        used = new boolean[VALUES.length];
        selectedBall = -1;
        score = 0;
        shotsTaken = 0;
        gameFinished = false;
        statusView.setText("KALEDE");
        statusView.setTextColor(LIME);
        messageView.setText("Şansını denemeye hazır mısın?");
        updateScreen();
    }

    private LinearLayout column(int color) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        if (color != Color.TRANSPARENT) {
            layout.setBackground(rounded(color, dp(16)));
        }
        return layout;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return view;
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static final class BallChip {
        final LinearLayout container;
        final TextView name;
        final TextView value;

        BallChip(LinearLayout container, TextView name, TextView value) {
            this.container = container;
            this.name = name;
            this.value = value;
        }
    }
}
