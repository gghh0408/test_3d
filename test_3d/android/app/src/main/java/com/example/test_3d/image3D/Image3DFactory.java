package com.example.test_3d.image3D;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Map;

import io.flutter.plugin.common.MessageCodec;
import io.flutter.plugin.common.MethodCall;
import io.flutter.plugin.common.MethodChannel;
import io.flutter.plugin.platform.PlatformView;
import io.flutter.plugin.platform.PlatformViewFactory;

public class Image3DFactory extends PlatformViewFactory {
    private MethodChannel mChannel;
    public Image3DPlatformView mImage3DPlatformView;

    public Image3DFactory(MessageCodec<Object> createArgsCodec, MethodChannel channel) {
        super(createArgsCodec);
        mChannel = channel;
    }

    @NonNull
    @Override
    public PlatformView create(Context context, int viewId, @Nullable Object args) {
        Map<String, Object> params = (Map<String, Object>) args;
        String filePath = null;
        if (params.containsKey("filePath")) {
            filePath = (String) params.get("filePath");
        }
        mImage3DPlatformView = new Image3DPlatformView(context, mChannel, filePath);
        return mImage3DPlatformView;
    }

    public void setChannelInfo(MethodCall call, MethodChannel.Result result) {
        mImage3DPlatformView.setChannelInfo(call, result);
    }
}
