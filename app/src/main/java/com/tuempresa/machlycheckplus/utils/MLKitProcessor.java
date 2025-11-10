package com.tuempresa.machlycheckplus.utils;

import android.graphics.Bitmap;

import com.google.android.gms.tasks.Task;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.objects.DetectedObject;
import com.google.mlkit.vision.objects.ObjectDetection;
import com.google.mlkit.vision.objects.ObjectDetector;
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.util.List;

public class MLKitProcessor {

    public static Task<Text> runTextRecognition(Bitmap bitmap) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        return TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).process(image);
    }

    public static Task<List<DetectedObject>> runObjectDetection(Bitmap bitmap) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);

        ObjectDetectorOptions options =
                new ObjectDetectorOptions.Builder()
                        .setDetectorMode(ObjectDetectorOptions.SINGLE_IMAGE_MODE)
                        .enableMultipleObjects()
                        .enableClassification()
                        .build();

        ObjectDetector detector = ObjectDetection.getClient(options);
        return detector.process(image);
    }
}
