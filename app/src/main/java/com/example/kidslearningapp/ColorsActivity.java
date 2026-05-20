package com.example.kidslearningapp;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class ColorsActivity extends AppCompatActivity {

    Button red, blue, green, yellow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_colors);

        red = findViewById(R.id.red);
        blue = findViewById(R.id.blue);
        green = findViewById(R.id.green);
        yellow = findViewById(R.id.yellow);

        // RED
        red.setOnClickListener(v -> {

            MediaPlayer.create(this, R.raw.red).start();

            Intent intent = new Intent(
                    ColorsActivity.this,
                    CameraActivity.class);

            intent.putExtra("color", "RED");

            startActivity(intent);
        });

        blue.setOnClickListener(v -> {

            MediaPlayer.create(this, R.raw.blue).start();

            Intent intent = new Intent(
                    ColorsActivity.this,
                    CameraActivity.class);

            intent.putExtra("color", "BLUE");

            startActivity(intent);
        });

        green.setOnClickListener(v -> {

            MediaPlayer.create(this, R.raw.green).start();

            Intent intent = new Intent(
                    ColorsActivity.this,
                    CameraActivity.class);

            intent.putExtra("color", "GREEN");

            startActivity(intent);
        });

        yellow.setOnClickListener(v -> {

            MediaPlayer.create(this, R.raw.yellow).start();

            Intent intent = new Intent(
                    ColorsActivity.this,
                    CameraActivity.class);

            intent.putExtra("color", "YELLOW");

            startActivity(intent);
        });

        Button backBtn = findViewById(R.id.btnBack);

        backBtn.setOnClickListener(v -> finish());
    }
}