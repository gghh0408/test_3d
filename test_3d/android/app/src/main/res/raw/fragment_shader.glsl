precision mediump float;

varying vec3 vNormal;
varying vec3 vLightDir;

void main() {
    // 漫反射光照计算
    vec3 normal = normalize(vNormal);
    float diff = max(dot(normal, vLightDir), 0.0);
    vec3 diffuse = diff * vec3(0.8, 0.8, 0.8); // 物体颜色
    gl_FragColor = vec4(diffuse, 1.0);
}