package com.example.product_identification_app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.media.ThumbnailUtils;
import android.net.Uri;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.product_identification_app.ml.Product;

import org.tensorflow.lite.DataType;
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class detection extends LabelLensActivity {

    Button camera, gallery;
    ImageView imageView;
    TextView result;
    private static final int PRODUCT_IMAGE_SIZE = 32;
    private final ExecutorService classification = Executors.newSingleThreadExecutor();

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
            Bitmap image = data.getParcelableExtra("data");
            if (image == null) {
                Toast.makeText(this, "Failed to capture image", Toast.LENGTH_SHORT).show();
                return;
            }
            int dimension = Math.min(image.getWidth(), image.getHeight());
            image = ThumbnailUtils.extractThumbnail(image, dimension, dimension);
            imageView.setImageBitmap(image);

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

            classifyImage(image);
        }
    }

    private void classifyImage(Bitmap image) {
        result.setText("Classifying photo...");
        camera.setEnabled(false);
        gallery.setEnabled(false);
        classification.execute(() -> {
            try {
                int side = Math.min(image.getWidth(), image.getHeight());
                Bitmap crop = Bitmap.createBitmap(image, (image.getWidth() - side) / 2,
                        (image.getHeight() - side) / 2, side, side);
                String packagedProduct = classifyPackagedProduct(crop);
                String category = new MobileNetClassifier(getApplicationContext()).classify(crop);
                showClassification(getString(R.string.photo_predictions, packagedProduct, category));
            } catch (IOException | RuntimeException error) {
                android.util.Log.e("LabelLens", "Photo classification failed", error);
                showClassification(getString(R.string.photo_classification_failed));
            }
        });
    }

    private String classifyPackagedProduct(Bitmap image) throws IOException {
        Bitmap bitmap = Bitmap.createScaledBitmap(image, PRODUCT_IMAGE_SIZE, PRODUCT_IMAGE_SIZE, true);
        int[] pixels = new int[PRODUCT_IMAGE_SIZE * PRODUCT_IMAGE_SIZE];
        bitmap.getPixels(pixels, 0, PRODUCT_IMAGE_SIZE, 0, 0, PRODUCT_IMAGE_SIZE, PRODUCT_IMAGE_SIZE);
        ByteBuffer input = ByteBuffer.allocateDirect(Float.BYTES * pixels.length * 3)
                .order(ByteOrder.nativeOrder());
        for (int pixel : pixels) {
            input.putFloat(((pixel >> 16) & 255) / 255f);
            input.putFloat(((pixel >> 8) & 255) / 255f);
            input.putFloat((pixel & 255) / 255f);
        }
        input.rewind();

        TensorBuffer tensor = TensorBuffer.createFixedSize(
                new int[]{1, PRODUCT_IMAGE_SIZE, PRODUCT_IMAGE_SIZE, 3}, DataType.FLOAT32);
        tensor.loadBuffer(input);

        Product model = Product.newInstance(getApplicationContext());
        try {
            float[] scores = model.process(tensor).getOutputFeature0AsTensorBuffer().getFloatArray();
            String[] products = {"Dairy Milk", "Jam", "Maggi", "Milk", "Tea"};
            if (scores.length != products.length) return "No prediction";

            int best = 0;
            for (int i = 1; i < scores.length; i++) {
                if (scores[i] > scores[best]) best = i;
            }
            return products[best];
        } finally {
            model.close();
        }
    }

    private void showClassification(String message) {
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            result.setText(message);
            UiMotion.reveal(result, 6f);
            camera.setEnabled(true);
            gallery.setEnabled(true);
        });
    }

    @Override
    protected void onDestroy() {
        classification.shutdownNow();
        super.onDestroy();
    }
}
