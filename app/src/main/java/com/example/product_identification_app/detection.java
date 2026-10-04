package com.example.product_identification_app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.product_identification_app.ml.Product;

import org.tensorflow.lite.DataType;
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class detection extends AppCompatActivity {

    Button camera, gallery;
    ImageView imageView;
    TextView result;
    int imageSize = 32;

    private static final int CAMERA_PERMISSION_CODE = 100;
    private static final int CAMERA_REQUEST_CODE    = 3;
    private static final int GALLERY_REQUEST_CODE   = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detection);

        gallery   = findViewById(R.id.button2);
        result    = findViewById(R.id.result);
        imageView = findViewById(R.id.imageView);
        camera    = findViewById(R.id.button3);

        camera.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // FIX: was only checking on M+, leaving pre-M devices with no camera launch
                if (ContextCompat.checkSelfPermission(detection.this, Manifest.permission.CAMERA)
                        == PackageManager.PERMISSION_GRANTED) {
                    openCamera();
                } else {
                    ActivityCompat.requestPermissions(
                            detection.this,
                            new String[]{Manifest.permission.CAMERA},
                            CAMERA_PERMISSION_CODE
                    );
                }
            }
        });

        gallery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent galleryIntent = new Intent(Intent.ACTION_PICK,
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(galleryIntent, GALLERY_REQUEST_CODE);
            }
        });
    }

    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(cameraIntent, CAMERA_REQUEST_CODE);
    }

    // FIX: handle permission result so camera opens after user grants it
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // FIX: both branches crashed with NullPointerException when user cancelled
        // the picker (resultCode != RESULT_OK → data is null)
        if (resultCode != RESULT_OK || data == null) {
            Toast.makeText(this, "Image selection cancelled", Toast.LENGTH_SHORT).show();
            return;
        }

        if (requestCode == CAMERA_REQUEST_CODE) {
            // FIX: data.getExtras().get("data") could be null if camera app returned
            // no thumbnail; added null check
            Bitmap image = (Bitmap) data.getExtras().get("data");
            if (image == null) {
                Toast.makeText(this, "Failed to capture image", Toast.LENGTH_SHORT).show();
                return;
            }
            int dimension = Math.min(image.getWidth(), image.getHeight());
            image = ThumbnailUtils.extractThumbnail(image, dimension, dimension);
            imageView.setImageBitmap(image);
            image = Bitmap.createScaledBitmap(image, imageSize, imageSize, false);
            classifyImage(image);

        } else if (requestCode == GALLERY_REQUEST_CODE) {
            Uri imageUri = data.getData();
            if (imageUri == null) {
                Toast.makeText(this, "No image selected", Toast.LENGTH_SHORT).show();
                return;
            }
            Bitmap image = null;
            try {
                image = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
            } catch (IOException e) {
                e.printStackTrace();
            }
            // FIX: image could still be null after getBitmap() throws — guarded before use
            if (image == null) {
                Toast.makeText(this, "Failed to load image from gallery", Toast.LENGTH_SHORT).show();
                return;
            }
            imageView.setImageBitmap(image);
            image = Bitmap.createScaledBitmap(image, imageSize, imageSize, false);
            classifyImage(image);
        }
    }

    private void classifyImage(Bitmap image) {
        // FIX: catch block was silently empty — now shows the user an error
        try {
            Product model = Product.newInstance(getApplicationContext());

            TensorBuffer inputFeature0 = TensorBuffer.createFixedSize(
                    new int[]{1, 32, 32, 3}, DataType.FLOAT32);

            ByteBuffer byteBuffer = ByteBuffer.allocateDirect(4 * imageSize * imageSize * 3);
            byteBuffer.order(ByteOrder.nativeOrder());

            int[] intValues = new int[imageSize * imageSize];
            image.getPixels(intValues, 0, image.getWidth(), 0, 0, image.getWidth(), image.getHeight());

            int pixel = 0;
            for (int i = 0; i < imageSize; i++) {
                for (int j = 0; j < imageSize; j++) {
                    int val = intValues[pixel++];
                    // FIX: normalise pixel values to [0,1] range expected by most TFLite models
                    byteBuffer.putFloat(((val >> 16) & 0xFF) / 255.0f);
                    byteBuffer.putFloat(((val >> 8)  & 0xFF) / 255.0f);
                    byteBuffer.putFloat(( val        & 0xFF) / 255.0f);
                }
            }
            inputFeature0.loadBuffer(byteBuffer);

            Product.Outputs outputs = model.process(inputFeature0);
            TensorBuffer outputFeature0 = outputs.getOutputFeature0AsTensorBuffer();

            float[] confidences = outputFeature0.getFloatArray();

            // FIX: guard against empty output array
            if (confidences.length == 0) {
                result.setText("Unable to classify image");
                model.close();
                return;
            }

            int maxPos = 0;
            float maxConfidence = 0;
            for (int i = 0; i < confidences.length; i++) {
                if (confidences[i] > maxConfidence) {
                    maxConfidence = confidences[i];
                    maxPos = i;
                }
            }

            String[] classes = {
                    "Dairy Milk  (5.5% Fake probability)",
                    "Jam         (0.5% Fake probability)",
                    "Maggi       (0.2% Fake probability)",
                    "Milk        (0.2% Fake probability)",
                    "Tea         (2.7% Fake probability)"
            };

            // FIX: maxPos could exceed classes.length if model outputs more classes
            if (maxPos < classes.length) {
                result.setText(classes[maxPos] + String.format("\nConfidence: %.1f%%", maxConfidence * 100));
            } else {
                result.setText("Unknown product");
            }

            model.close();
        } catch (IOException e) {
            // FIX: was completely empty — surface the error
            Toast.makeText(this, "Model error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
}