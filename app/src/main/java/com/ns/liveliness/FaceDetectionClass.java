package com.ns.liveliness;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;

import java.util.List;

public class FaceDetectionClass {
    InputImage image;
    int step;
    Requested requested;

    public void detect(InputImage image,Requested requested) {
        FaceDetectorOptions options =
                new FaceDetectorOptions.Builder()
                        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                        .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
                        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                        .enableTracking()
                        .build();

        FaceDetector detector = FaceDetection.getClient(options);

        Task<List<Face>> result =
                detector.process(image)
                        .addOnSuccessListener(
                                new OnSuccessListener<List<Face>>() {
                                    @Override
                                    public void onSuccess(List<Face> faces) {

                                        if(faces.size()==1 && step==0){
                                            System.out.println("Face detected");
                                            step=1;
                                        }
                                        else if(faces.size()!=1)
                                            step=0;
                                        for(Face face : faces){
                                            Boolean statusOfRightCheck = face.getHeadEulerAngleY() < -30;
                                            Boolean statusOfLeftCheck = face.getHeadEulerAngleY() > 30;
                                            Boolean statusOfLeftEyeProbably = face.getLeftEyeOpenProbability() < 0.3;
                                            Boolean statusOfRightEyeProbably = face.getRightEyeOpenProbability() < 0.3;
                                            Boolean statusOfSmile = face.getSmilingProbability() > 0.3;

                                            switch (requested){
                                                case fullPac:
                                                    if(step==1){
                                                        step=2;
                                                    }else if(step==2){
                                                        if(statusOfRightCheck)
                                                            step=3;
                                                    }else if(step==3){
                                                        if(statusOfLeftCheck)
                                                            step=4;
                                                    }else if(step==4){
                                                        if(statusOfLeftEyeProbably && statusOfRightEyeProbably)
                                                            step=5;
                                                    }else if(step==5){
                                                        if(statusOfSmile){
                                                            step=6;
                                                            System.out.println("Human!!");
                                                        }
                                                    }
                                                case headRot:
                                                    if (step == 1) {
                                                        step = 3;
                                                    } else if (step == 3) {
                                                        if (statusOfLeftCheck) {
                                                            step = 4;
                                                        }
                                                    } else if (step == 4) {
                                                        if (statusOfRightCheck) {
                                                            step = 6;
                                                            System.out.println("Human!!");
                                                        }
                                                    }
                                                case blink_HeadRot:
                                                    if (step == 1) {
                                                        step = 2;
                                                    } else if (step == 2) {
                                                        if (statusOfLeftEyeProbably || statusOfRightEyeProbably) {
                                                            step = 3;
                                                        }
                                                    } else if (step == 3) {
                                                        if (statusOfLeftCheck) {
                                                            step = 4;
                                                        }
                                                    } else if (step == 4) {
                                                        if (statusOfRightCheck) {
                                                            step = 6;
                                                            System.out.println("Human!!");
                                                        }
                                                    }
                                                case headRot_Smile:
                                                    if (step == 1) {
                                                        step = 3;
                                                    } else if (step == 3) {
                                                        if (statusOfLeftCheck) {
                                                            step = 4;
                                                        }
                                                    } else if (step == 4) {
                                                        if (statusOfRightCheck) {
                                                            step = 5;
                                                        }
                                                    } else if (step == 5) {
                                                        if (statusOfSmile) {
                                                            step = 6;
                                                            System.out.println("Human!!");
                                                        }
                                                    }



                                            }

                                        }


                                    }
                                })
                        .addOnFailureListener(
                                new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {

                                    }
                                });


    }
    public void setStep(int step1){
        this.step=step1;
    }
    public int getStep(){
        return step;
    }
    public enum Requested{headRot, blink_HeadRot, headRot_Smile, fullPac}
}
