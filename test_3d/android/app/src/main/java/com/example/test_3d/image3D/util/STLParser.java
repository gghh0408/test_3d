package com.example.test_3d.image3D.util;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;

public class STLParser {
    // 每个顶点包含：3个坐标 + 3个法向量 = 6个浮点数
    private static final int FLOATS_PER_VERTEX = 6;
    private List<Float> vertexData = new ArrayList<>();
    private int triangleCount = 0;

    /**
     * 解析STL文件（支持InputStream，兼容assets/本地文件）
     */
    public void parse(InputStream inputStream) throws IOException {
        // 先判断是ASCII还是二进制STL
        parseBinarySTL(inputStream);
    }

    /**
     * 判断是否为ASCII格式STL
     */
    private boolean isAsciiSTL(InputStream is) throws IOException {
        is.mark(80); // STL二进制文件前80字节是头部，ASCII以"solid"开头
        byte[] header = new byte[5];
        int read = is.read(header);
        is.reset();
        if (read < 5) return false;
        String headerStr = new String(header);
        return headerStr.startsWith("solid");
    }

    /**
     * 解析ASCII格式STL
     */
    private void parseAsciiSTL(InputStream is) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(is));
        String line;
        float[] normal = new float[3];
        while ((line = br.readLine()) != null) {
            line = line.trim().toLowerCase();
            if (line.startsWith("facet normal")) {
                // 解析法向量：facet normal x y z
                String[] parts = line.split("\\s+");
                normal[0] = Float.parseFloat(parts[2]);
                normal[1] = Float.parseFloat(parts[3]);
                normal[2] = Float.parseFloat(parts[4]);
            } else if (line.startsWith("vertex")) {
                // 解析顶点坐标：vertex x y z
                String[] parts = line.split("\\s+");
                float x = Float.parseFloat(parts[1]);
                float y = Float.parseFloat(parts[2]);
                float z = Float.parseFloat(parts[3]);
                // 存入：法向量 + 顶点坐标
                vertexData.add(normal[0]);
                vertexData.add(normal[1]);
                vertexData.add(normal[2]);
                vertexData.add(x);
                vertexData.add(y);
                vertexData.add(z);
            } else if (line.startsWith("endloop")) {
                triangleCount++;
            }
        }
        br.close();
    }

    /**
     * 解析二进制格式STL
     */
    private void parseBinarySTL(InputStream is) throws IOException {
        FileInputStream fis = (FileInputStream) is;
        // 跳过前80字节头部
        fis.skip(80);
        // 读取三角面片数量（4字节）
        byte[] countBytes = new byte[4];
        fis.read(countBytes);
        triangleCount = ByteBuffer.wrap(countBytes).order(ByteOrder.LITTLE_ENDIAN).getInt();

        // 每个三角面片占50字节：
        // 3*4字节法向量 + 3*3*4字节顶点 + 2字节属性
        byte[] triangleData = new byte[50];
        for (int i = 0; i < triangleCount; i++) {
            fis.read(triangleData);
            ByteBuffer bb = ByteBuffer.wrap(triangleData).order(ByteOrder.LITTLE_ENDIAN);

            // 解析法向量
            float nx = bb.getFloat();
            float ny = bb.getFloat();
            float nz = bb.getFloat();

            // 解析3个顶点
            for (int j = 0; j < 3; j++) {
                float x = bb.getFloat();
                float y = bb.getFloat();
                float z = bb.getFloat();
                // 存入：法向量 + 顶点坐标
                vertexData.add(nx);
                vertexData.add(ny);
                vertexData.add(nz);
                vertexData.add(x);
                vertexData.add(y);
                vertexData.add(z);
            }
            // 跳过2字节属性
            bb.getShort();
        }
        fis.close();
    }

    /**
     * 获取顶点数据的FloatBuffer（供OpenGL使用）
     */
    public FloatBuffer getVertexBuffer() {
        float[] data = new float[vertexData.size()];
        for (int i = 0; i < vertexData.size(); i++) {
            data[i] = vertexData.get(i);
        }
        ByteBuffer bb = ByteBuffer.allocateDirect(data.length * 4);
        bb.order(ByteOrder.nativeOrder());
        FloatBuffer fb = bb.asFloatBuffer();
        fb.put(data);
        fb.position(0);
        return fb;
    }

    public int getVertexCount() {
        return vertexData.size() / FLOATS_PER_VERTEX;
    }

    public int getTriangleCount() {
        return triangleCount;
    }
}