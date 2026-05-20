package com.example.kidslearningapp;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AnimalsActivity extends AppCompatActivity {

    ImageView dog, cat, lion, elephant;

    Button favoriteBtn;

    DatabaseHelper myDb;

    String selectedAnimal = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_animals);

        dog = findViewById(R.id.dog);
        cat = findViewById(R.id.cat);
        lion = findViewById(R.id.lion);
        elephant = findViewById(R.id.elephant);

        favoriteBtn = findViewById(R.id.btnFavorite);

        myDb = new DatabaseHelper(this);

        // DOG
        dog.setOnClickListener(v -> {

            selectedAnimal = "Dog";

            MediaPlayer.create(this,
                    R.raw.bark).start();

            Toast.makeText(this,
                    "Dog Selected",
                    Toast.LENGTH_SHORT).show();
        });

        // CAT
        cat.setOnClickListener(v -> {

            selectedAnimal = "Cat";

            MediaPlayer.create(this,
                    R.raw.meow).start();

            Toast.makeText(this,
                    "Cat Selected",
                    Toast.LENGTH_SHORT).show();
        });

        // LION
        lion.setOnClickListener(v -> {

            selectedAnimal = "Lion";

            MediaPlayer.create(this,
                    R.raw.lion).start();

            Toast.makeText(this,
                    "Lion Selected",
                    Toast.LENGTH_SHORT).show();
        });

        // ELEPHANT
        elephant.setOnClickListener(v -> {

            selectedAnimal = "Elephant";

            MediaPlayer.create(this,
                    R.raw.elephant).start();

            Toast.makeText(this,
                    "Elephant Selected",
                    Toast.LENGTH_SHORT).show();
        });

        // FAVORITE BUTTON
        favoriteBtn.setOnClickListener(v -> {

            if (!selectedAnimal.equals("")) {

                boolean inserted =
                        myDb.insertAnimal(selectedAnimal);

                if (inserted) {

                    Toast.makeText(this,
                            selectedAnimal +
                                    " Added To Favorites ⭐",
                            Toast.LENGTH_SHORT).show();

                } else {

                    Toast.makeText(this,
                            "Failed",
                            Toast.LENGTH_SHORT).show();
                }

            } else {

                Toast.makeText(this,
                        "Select an animal first",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // BACK BUTTON
        Button backBtn = findViewById(R.id.btnBack);

        backBtn.setOnClickListener(v -> finish());
    }
}