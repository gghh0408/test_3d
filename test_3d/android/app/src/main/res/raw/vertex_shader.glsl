attribute vec3 aPosition;
attribute vec3 aNormal;

uniform mat4 uMVPMatrix; // 模型视图投影矩阵
uniform mat4 uModelMatrix; // 模型矩阵（用于计算法向量）
uniform vec3 uLightPos; // 光源位置

varying vec3 vNormal;
varying vec3 vLightDir;

void main() {
    gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
    // 转换法向量到世界空间
    vNormal = mat3(uModelMatrix) * aNormal;
    // 计算光源方向
    vec3 worldPos = (uModelMatrix * vec4(aPosition, 1.0)).xyz;
    vLightDir = normalize(uLightPos - worldPos);
}