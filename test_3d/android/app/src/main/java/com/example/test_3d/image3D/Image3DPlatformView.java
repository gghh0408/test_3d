package com.example.test_3d.image3D;

import android.content.Context;
import android.view.View;

import io.flutter.plugin.common.MethodCall;
import io.flutter.plugin.common.MethodChannel;
import io.flutter.plugin.platform.PlatformView;

/**
 * 原生控件流程控件
 */
public class Image3DPlatformView implements PlatformView {
    private Image3DView mImage3DView;

    public Image3DPlatformView(Context context, MethodChannel channel,String filePath) {
        mImage3DView = new Image3DView(context);
        //设置数据
        mImage3DView.setMethodChannel(channel,filePath);
    }

    @Override
    public View getView() {
        return mImage3DView;
    }

    public void setChannelInfo(MethodCall call, MethodChannel.Result result) {
        if (mImage3DView != null) {
            mImage3DView.setChannelInfo(call, result);
        }
    }

    @Override
    public void dispose() {

    }
}
