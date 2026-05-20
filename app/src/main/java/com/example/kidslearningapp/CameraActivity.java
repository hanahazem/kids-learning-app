package com.example.kidslearningapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;

import java.nio.ByteBuffer;

public class CameraActivity extends AppCompatActivity {

    PreviewView previewView;
    TextView resultText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_camera);

        previewView = findViewById(R.id.previewView);
        resultText = findViewById(R.id.resultText);

    //does user allow camera?(permission)
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
        //shows a popup saying allow?
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    100);

        } else {

            startCamera();
        }
    }

    private void startCamera() {
    //gets access to the phone camera
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {

            try {

                ProcessCameraProvider cameraProvider =
                        cameraProviderFuture.get();

                Preview preview =
                        new Preview.Builder().build();
                 //without this it shows a black screeen
                preview.setSurfaceProvider(
                        previewView.getSurfaceProvider());

                ImageAnalysis imageAnalysis =
                        new ImageAnalysis.Builder().build();

                imageAnalysis.setAnalyzer(
                        ContextCompat.getMainExecutor(this),

                        imageProxy -> {

                            detectRedColor(imageProxy);

                        });

                CameraSelector cameraSelector =
                        CameraSelector.DEFAULT_BACK_CAMERA;

                cameraProvider.unbindAll();

                cameraProvider.bindToLifecycle(
                        this,
                        cameraSelector,
                        preview,
                        imageAnalysis);

            } catch (Exception e) {

                e.printStackTrace();
            }

        }, ContextCompat.getMainExecutor(this));
    }
    @androidx.camera.core.ExperimentalGetImage
    private void detectRedColor(ImageProxy imageProxy) {
//image proxy represents one image
        if (imageProxy.getImage() == null) {
            imageProxy.close();
            return;
        }

        ByteBuffer buffer =
                imageProxy.getPlanes()[0].getBuffer();

        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);

        int redPixels = 0;

        for (byte b : bytes) {

            int value = b & 0xFF;

            if (value > 150) {
                redPixels++;
            }
        }

        if (redPixels > 50000) {

            String selectedColor =
                    getIntent().getStringExtra("color");

            resultText.setText(
                    "Correct! " + selectedColor + " detected ❤️");

        } else {

            String selectedColor =
                    getIntent().getStringExtra("color");

            resultText.setText(
                    "Show color");
        }

        imageProxy.close();
    }
}