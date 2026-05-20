package com.example.kidslearningapp;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import android.content.Intent;
import android.net.Uri;

public class MainActivity extends AppCompatActivity {

    Button animalsBtn, colorsBtn, battleButton, btnZoo;

    MediaPlayer welcome;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnZoo = findViewById(R.id.btnZoo);


        battleButton = findViewById(R.id.bluetoothBattleButton);
        battleButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BluetoothBattleActivity.class);
            startActivity(intent);
        });

        // Connect buttons
        animalsBtn = findViewById(R.id.btnAnimals);
        colorsBtn = findViewById(R.id.btnColors);

        // Play welcome sound
        welcome = MediaPlayer.create(this, R.raw.background);
        welcome.start();

        // Open Animals activity
        animalsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AnimalsActivity.class);
            startActivity(intent);
        });

        // Open Colors activity
        colorsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ColorsActivity.class);
            startActivity(intent);
        });
        ImageView animation = findViewById(R.id.animation);
        Glide.with(this)
                .asGif()
                .load(R.drawable.animation) // your gif in res/drawable
                .into(animation);


    }
}