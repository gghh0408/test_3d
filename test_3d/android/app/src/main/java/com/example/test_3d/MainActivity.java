package com.example.test_3d;

import android.os.Bundle;

import androidx.annotation.Nullable;

import com.example.test_3d.image3D.Image3DViewPlugin;

import io.flutter.embedding.android.FlutterActivity;
import io.flutter.embedding.engine.FlutterEngine;
import io.flutter.plugins.GeneratedPluginRegistrant;

public class MainActivity extends FlutterActivity {
    private FlutterEngine curEngine;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        curEngine = getFlutterEngine();
        GeneratedPluginRegistrant.registerWith(curEngine);
        curEngine.getPlugins().add(new Image3DViewPlugin());
    }

}
