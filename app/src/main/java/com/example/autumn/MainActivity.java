package com.example.autumn;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.os.Bundle;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.graphics.Point;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Button;
import android.widget.ViewFlipper;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private ViewFlipper viewFlipper;
    private FrameLayout leafContainer;
    private final Random random = new Random();
    private int screenWidth, screenHeight;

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

        // Setup first fragment if already displayed
        setupFragmentTap(viewFlipper.getCurrentView());
    }

    /** Floating animation for an ImageView */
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

    /** Spawn a leaf falling in a wavy/diagonal path */
    private void spawnLeaf() {
        ImageView leaf = new ImageView(this);
        leaf.setImageResource(R.drawable.leaf);

        int size = random.nextInt(50) + 30; // leaf size 30-80px
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size);
        params.leftMargin = random.nextInt(screenWidth);
        leaf.setLayoutParams(params);

        leaf.setRotation(random.nextInt(360));
        leafContainer.addView(leaf);

        // Falling down Y
        int duration = random.nextInt(4000) + 4000; // 4-8 seconds
        ObjectAnimator fall = ObjectAnimator.ofFloat(leaf, "translationY", -100, screenHeight + 100);
        fall.setDuration(duration);
        fall.setRepeatCount(ValueAnimator.INFINITE);
        fall.setRepeatMode(ValueAnimator.RESTART);
        fall.start();

        // Wavy horizontal X movement
        int amplitude = random.nextInt(100) + 50; // horizontal range
        ObjectAnimator wave = ObjectAnimator.ofFloat(leaf, "translationX",
                leaf.getX(), leaf.getX() + (random.nextBoolean() ? amplitude : -amplitude),
                leaf.getX(), leaf.getX() - (random.nextBoolean() ? amplitude : -amplitude));
        wave.setDuration(duration * 2);
        wave.setRepeatCount(ValueAnimator.INFINITE);
        wave.setRepeatMode(ValueAnimator.REVERSE);
        wave.start();

        // Slow rotation
        ObjectAnimator rotate = ObjectAnimator.ofFloat(leaf, "rotation", leaf.getRotation(), leaf.getRotation() + 360f);
        rotate.setDuration(duration * 2);
        rotate.setRepeatCount(ValueAnimator.INFINITE);
        rotate.start();
    }

    /** Setup tap listener on center image in fragment */
    private void setupFragmentTap(View fragmentView) {
        if (fragmentView == null) return;

        ImageView frameImage = fragmentView.findViewById(R.id.frameImage);
        if (frameImage != null) {
            startFloating(frameImage, 0);
            frameImage.setOnClickListener(v -> onCenterImageTapped(frameImage));
        }
    }

    /** Called when user taps the center image */
    private void onCenterImageTapped(ImageView image){
        if(image==null) return;

        // Rotate image 180 degrees flat (not flip)
        image.animate().rotationBy(180f).setDuration(800).start();

        // Blink animation
        image.animate()
                .alpha(0f)
                .setDuration(300)
                .withEndAction(() -> image.animate().alpha(1f).setDuration(300).start())
                .start();

        // Shift to next fragment after short delay
        image.postDelayed(this::shiftToNextFragment, 500);
    }


    /** Shift to next fragment (stops at last fragment) */
    private void shiftToNextFragment() {
        int lastIndex = viewFlipper.getChildCount() - 1;
        int currentIndex = viewFlipper.getDisplayedChild();

        if (currentIndex < lastIndex) {
            viewFlipper.showNext();
            setupFragmentTap(viewFlipper.getCurrentView());
        }
        // Last fragment → do nothing
    }
}
