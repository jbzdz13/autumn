package com.example.autumn;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.graphics.Point;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.ViewFlipper;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private ViewFlipper viewFlipper;
    private FrameLayout leafContainer;
    private final Random random = new Random();
    private int screenWidth, screenHeight;

    private View quoteContainer1, quoteContainer2, buttonLayout;
    private TextView quoteText1, quoteText2;
    private final List<ImageView> activeLeaves = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Screen dimensions
        Display display = getWindowManager().getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);
        screenWidth = size.x;
        screenHeight = size.y;

        viewFlipper = findViewById(R.id.viewFlipper);
        leafContainer = findViewById(R.id.leafContainer);

        quoteContainer1 = findViewById(R.id.quoteContainer1);
        quoteContainer2 = findViewById(R.id.quoteContainer2);
        buttonLayout = findViewById(R.id.buttonLayout);
        quoteText1 = findViewById(R.id.quoteText1);
        quoteText2 = findViewById(R.id.quoteText2);

        // Spawn multiple leaves
        for (int i = 0; i < 15; i++) {
            spawnLeaf();
        }

        // Floating home page dog/cat
        ImageView dog = findViewById(R.id.quoteDog);
        ImageView cat = findViewById(R.id.quoteCat);
        startFloating(dog, 0);
        startFloating(cat, 600);

        // Buttons on home page → go to first fragment
        Button btn1 = findViewById(R.id.btnChoice1);
        Button btn2 = findViewById(R.id.btnChoice2);
        Button btn3 = findViewById(R.id.btnChoice3);

        View.OnClickListener goToFirstFragment = v -> shiftToNextFragment();
        btn1.setOnClickListener(goToFirstFragment);
        btn2.setOnClickListener(goToFirstFragment);
        btn3.setOnClickListener(goToFirstFragment);

        // Start messaging transition
        startMessagingSequence();
    }

    private void startMessagingSequence() {
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (quoteContainer1 != null) {
                quoteContainer1.setVisibility(View.VISIBLE);
                typeText(quoteText1, getString(R.string.quote_1), () -> {
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        if (quoteContainer2 != null) {
                            quoteContainer2.setVisibility(View.VISIBLE);
                            typeText(quoteText2, getString(R.string.quote_2), () -> {
                                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                                    if (buttonLayout != null) {
                                        buttonLayout.setVisibility(View.VISIBLE);
                                    }
                                }, 500);
                            });
                        }
                    }, 800);
                });
            }
        }, 500);
    }

    private void typeText(TextView textView, String fullText, Runnable onFinish) {
        if (textView == null) return;
        final int[] index = {0};
        Handler handler = new Handler(Looper.getMainLooper());
        Runnable typingRunnable = new Runnable() {
            @Override
            public void run() {
                if (index[0] <= fullText.length()) {
                    textView.setText(fullText.substring(0, index[0]));
                    index[0]++;
                    handler.postDelayed(this, 50);
                } else {
                    if (onFinish != null) onFinish.run();
                }
            }
        };
        handler.post(typingRunnable);
    }

    private void startFloating(ImageView image, int delayMs) {
        if (image == null) return;
        image.postDelayed(() -> {
            ObjectAnimator floatAnim = ObjectAnimator.ofFloat(image, "translationY", 0f, -20f);
            floatAnim.setDuration(1000);
            floatAnim.setRepeatCount(ValueAnimator.INFINITE);
            floatAnim.setRepeatMode(ValueAnimator.REVERSE);
            floatAnim.start();
        }, delayMs);
    }

    private void spawnLeaf() {
        ImageView leaf = new ImageView(this);
        leaf.setImageResource(R.drawable.leaf);
        int size = random.nextInt(50) + 30;
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size);
        params.leftMargin = random.nextInt(screenWidth);
        leaf.setLayoutParams(params);
        leaf.setRotation(random.nextInt(360));
        leafContainer.addView(leaf);
        activeLeaves.add(leaf);

        int duration = random.nextInt(4000) + 4000;
        ObjectAnimator fall = ObjectAnimator.ofFloat(leaf, "translationY", -100, screenHeight + 100);
        fall.setDuration(duration);
        fall.setRepeatCount(ValueAnimator.INFINITE);
        fall.setRepeatMode(ValueAnimator.RESTART);
        fall.start();

        int amplitude = random.nextInt(100) + 50;
        ObjectAnimator wave = ObjectAnimator.ofFloat(leaf, "translationX",
                leaf.getX(), leaf.getX() + (random.nextBoolean() ? amplitude : -amplitude),
                leaf.getX(), leaf.getX() - (random.nextBoolean() ? amplitude : -amplitude));
        wave.setDuration(duration * 2);
        wave.setRepeatCount(ValueAnimator.INFINITE);
        wave.setRepeatMode(ValueAnimator.REVERSE);
        wave.start();

        ObjectAnimator rotate = ObjectAnimator.ofFloat(leaf, "rotation", leaf.getRotation(), leaf.getRotation() + 360f);
        rotate.setDuration(duration * 2);
        rotate.setRepeatCount(ValueAnimator.INFINITE);
        rotate.start();
    }

    private void setupFragmentTap(View fragmentView) {
        if (fragmentView == null) return;
        ImageView frameImage = fragmentView.findViewById(R.id.frameImage);
        if (frameImage != null) {
            frameImage.setOnClickListener(v -> onCenterImageTapped(frameImage));
        }
        TextView tvCounter = fragmentView.findViewById(R.id.tvCounter);
        if (tvCounter != null) {
            String fullText = tvCounter.getText().toString();
            tvCounter.setText("");
            new Handler(Looper.getMainLooper()).postDelayed(() -> typeText(tvCounter, fullText, null), 300);
        }
    }

    private void setupRestoredAnimation(View restoredView) {
        if (restoredView == null) return;
        ImageView leaf = restoredView.findViewById(R.id.leafIcon);
        if (leaf != null) {
            float scale = getResources().getDisplayMetrics().density;
            leaf.setCameraDistance(8000 * scale);
            ObjectAnimator animator = ObjectAnimator.ofFloat(leaf, "rotationY", 0f, 360f);
            animator.setDuration(3000);
            animator.setInterpolator(new LinearInterpolator());
            animator.setRepeatCount(ObjectAnimator.INFINITE);
            animator.start();
        }
    }

    private void onCenterImageTapped(ImageView image){
        if(image==null) return;
        int currentIndex = viewFlipper.getDisplayedChild();
        if (currentIndex == 1 || currentIndex >= 6) {
            shiftToNextFragment();
        } else {
            image.animate().rotationBy(90f).setDuration(400).start();
            image.postDelayed(this::shiftToNextFragment, 500);
        }
    }

    private void shiftToNextFragment() {
        int lastIndex = viewFlipper.getChildCount() - 1;
        int currentIndex = viewFlipper.getDisplayedChild();

        if (currentIndex < lastIndex) {
            viewFlipper.showNext();
            View currentView = viewFlipper.getCurrentView();
            if (viewFlipper.getDisplayedChild() == lastIndex) {
                setupRestoredAnimation(currentView);
            } else {
                setupFragmentTap(currentView);
            }
        }
    }
}
