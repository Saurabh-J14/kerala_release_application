package com.techlabs.apdcl.view.LayerInfo.DeviceInfo;

import android.os.Bundle;
;
import androidx.appcompat.app.AppCompatActivity;

import com.techlabs.apdcl.databinding.ActivityPhotoVoltaicSystemDialogBinding;


public class PhotoVoltaicSystemDialog extends AppCompatActivity {

    private ActivityPhotoVoltaicSystemDialogBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
     binding = ActivityPhotoVoltaicSystemDialogBinding.inflate(getLayoutInflater());
     setContentView(binding.getRoot());





    }



}