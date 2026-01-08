package com.example.test_3d.image3D;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.util.Log;
import android.view.MotionEvent;

import androidx.annotation.NonNull;

import com.example.test_3d.R;
import com.example.test_3d.image3D.util.STLParser;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import io.flutter.plugin.common.MethodCall;
import io.flutter.plugin.common.MethodChannel;

public class Image3DView extends GLSurfaceView {
    private MethodChannel mMethodChannel;
    private STLRenderer renderer;
    private float previousX, previousY;
    private float rotateX = 0, rotateY = 0;
    private float scale = 1.0f;

    public Image3DView(@NonNull Context context) {
        super(context);
    }

    public void setMethodChannel(MethodChannel channel, String filePath) {
        mMethodChannel = channel;
        if (filePath != null) {
            // 3d file path
            File file = new File(filePath);
            try {
                // OpenGL ES 2.0
                setEGLContextClientVersion(2);
                renderer = new STLRenderer(new FileInputStream(file));
                setRenderer(renderer);
                setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasWindowFocus) {
        super.onWindowFocusChanged(hasWindowFocus);
        if (hasWindowFocus) {
            onResume();
        } else {
            onPause();
        }
    }

    public void setChannelInfo(MethodCall call, MethodChannel.Result result) {
        String method = call.method;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        float x = e.getX();
        float y = e.getY();
        switch (e.getAction()) {
            case MotionEvent.ACTION_DOWN:
                previousX = x;
                previousY = y;
                break;
            case MotionEvent.ACTION_MOVE:
                // 旋转控制
                float dx = x - previousX;
                float dy = y - previousY;
                rotateY += dx * 0.5f;
                rotateX += dy * 0.5f;
                // 缩放控制（双指）
                if (e.getPointerCount() == 2) {
                    float x1 = e.getX(0), y1 = e.getY(0);
                    float x2 = e.getX(1), y2 = e.getY(1);
                    float dist = (float) Math.hypot(x2 - x1, y2 - y1);
                    float prevDist = (float) Math.hypot(
                            previousX - e.getX(1), previousY - e.getY(1)
                    );
                    scale *= dist / prevDist;
                    scale = Math.max(0.1f, Math.min(scale, 5.0f)); // 限制缩放范围
                }
                previousX = x;
                previousY = y;
                // 更新矩阵并触发渲染
                renderer.updateMatrix(rotateX, rotateY, scale);
                requestRender();
                break;
        }
        return true;
    }

    /**
     * OpenGL渲染器
     */
    private class STLRenderer implements Renderer {
        private final InputStream stlInputStream;
        private STLParser stlParser;
        private FloatBuffer vertexBuffer;
        private int vertexCount;

        // OpenGL程序和句柄
        private int program;
        private int aPositionLoc;
        private int aNormalLoc;
        private int uMVPMatrixLoc;
        private int uModelMatrixLoc;
        private int uLightPosLoc;

        // 矩阵
        private final float[] mvpMatrix = new float[16];
        private final float[] projectionMatrix = new float[16];
        private final float[] viewMatrix = new float[16];
        private final float[] modelMatrix = new float[16];

        public STLRenderer(InputStream stlInputStream) {
            this.stlInputStream = stlInputStream;
        }

        @Override
        public void onSurfaceCreated(GL10 gl, EGLConfig config) {
            Log.e("-->","--> run this onSurfaceCreated");
            // 初始化解析器
            stlParser = new STLParser();
            try {
                stlParser.parse(stlInputStream);
                vertexBuffer = stlParser.getVertexBuffer();
                vertexCount = stlParser.getVertexCount();
            } catch (IOException e) {
                e.printStackTrace();
                return;
            }

            // 编译着色器
            int vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, readShaderRaw(getContext(), R.raw.vertex_shader));
            int fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, readShaderRaw(getContext(), R.raw.fragment_shader));

            // 创建程序
            program = GLES20.glCreateProgram();
            GLES20.glAttachShader(program, vertexShader);
            GLES20.glAttachShader(program, fragmentShader);
            GLES20.glLinkProgram(program);

            // 获取句柄
            aPositionLoc = GLES20.glGetAttribLocation(program, "aPosition");
            aNormalLoc = GLES20.glGetAttribLocation(program, "aNormal");
            uMVPMatrixLoc = GLES20.glGetUniformLocation(program, "uMVPMatrix");
            uModelMatrixLoc = GLES20.glGetUniformLocation(program, "uModelMatrix");
            uLightPosLoc = GLES20.glGetUniformLocation(program, "uLightPos");

            // 初始化矩阵
            Matrix.setIdentityM(modelMatrix, 0);
            Matrix.setLookAtM(viewMatrix, 0, 0, 0, 5, 0, 0, 0, 0, 1, 0); // 摄像机位置

            // 设置背景色和开启深度测试
            GLES20.glClearColor(0.1f, 0.1f, 0.1f, 1.0f);
            GLES20.glEnable(GLES20.GL_DEPTH_TEST); // 启用深度测试，避免遮挡错误
            GLES20.glEnable(GLES20.GL_CULL_FACE); // 剔除背面，优化性能
        }

        @Override
        public void onSurfaceChanged(GL10 gl, int width, int height) {
            Log.e("-->","--> run this onSurfaceChanged");
            // 设置视口
            GLES20.glViewport(0, 0, width, height);
            // 计算投影矩阵（透视投影）
            float ratio = (float) width / height;
            Matrix.frustumM(projectionMatrix, 0, -ratio, ratio, -1, 1, 3, 100);
        }

        @Override
        public void onDrawFrame(GL10 gl) {
            // 清屏
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);

            if (vertexCount == 0) return;

            // 使用程序
            GLES20.glUseProgram(program);

            // 传递光源位置
            GLES20.glUniform3f(uLightPosLoc, 5.0f, 5.0f, 5.0f);

            // 计算MVP矩阵
            Matrix.multiplyMM(mvpMatrix, 0, viewMatrix, 0, modelMatrix, 0);
            Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, mvpMatrix, 0);
            GLES20.glUniformMatrix4fv(uMVPMatrixLoc, 1, false, mvpMatrix, 0);
            GLES20.glUniformMatrix4fv(uModelMatrixLoc, 1, false, modelMatrix, 0);

            // 传递顶点数据
            // 法向量：3个浮点数，步长6*4字节
            vertexBuffer.position(0);
            GLES20.glVertexAttribPointer(aNormalLoc, 3, GLES20.GL_FLOAT, false, 24, vertexBuffer);
            GLES20.glEnableVertexAttribArray(aNormalLoc);

            // 顶点坐标：偏移3个浮点数，步长6*4字节
            vertexBuffer.position(3);
            GLES20.glVertexAttribPointer(aPositionLoc, 3, GLES20.GL_FLOAT, false, 24, vertexBuffer);
            GLES20.glEnableVertexAttribArray(aPositionLoc);

            // 绘制三角面片
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount);

            // 禁用顶点数组
            GLES20.glDisableVertexAttribArray(aPositionLoc);
            GLES20.glDisableVertexAttribArray(aNormalLoc);
        }

        /**
         * 更新模型矩阵（旋转+缩放）
         */
        public void updateMatrix(float rotateX, float rotateY, float scale) {
            Matrix.setIdentityM(modelMatrix, 0);
            Matrix.scaleM(modelMatrix, 0, scale, scale, scale); // 缩放
            Matrix.rotateM(modelMatrix, 0, rotateX, 1, 0, 0); // X轴旋转
            Matrix.rotateM(modelMatrix, 0, rotateY, 0, 1, 0); // Y轴旋转
        }

        /**
         * 加载着色器
         */
        private int loadShader(int type, String shaderCode) {
            int shader = GLES20.glCreateShader(type);
            GLES20.glShaderSource(shader, shaderCode);
            GLES20.glCompileShader(shader);
            // 检查编译错误（可选）
            int[] compileStatus = new int[1];
            GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compileStatus, 0);
            if (compileStatus[0] == 0) {
                GLES20.glDeleteShader(shader);
                throw new RuntimeException("Shader compile failed: " + GLES20.glGetShaderInfoLog(shader));
            }
            return shader;
        }

        /**
         * 读取raw目录下的着色器文件
         */
        private String readShaderRaw(Context context, int resId) {
            InputStream is = context.getResources().openRawResource(resId);
            try {
                byte[] buffer = new byte[is.available()];
                is.read(buffer);
                is.close();
                return new String(buffer);
            } catch (IOException e) {
                e.printStackTrace();
                return "";
            }
        }
    }
}
