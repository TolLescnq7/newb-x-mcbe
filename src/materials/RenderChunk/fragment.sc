$input v_color0, v_color1, v_fog, v_refl, v_texcoord0, v_lightmapUV, v_extra, v_position

#include <bgfx_shader.sh>

SAMPLER2D_AUTOREG(s_MatTexture);

void main() {
  #if defined(DEPTH_ONLY_OPAQUE) || defined(DEPTH_ONLY) || defined(INSTANCING)
    gl_FragColor = vec4(1.0,1.0,1.0,1.0);
    return;
  #endif

  #ifdef ALPHA_TEST
    if (texture2D(s_MatTexture, v_texcoord0).a < 0.6) {
      discard;
    }
  #endif

  vec3 n = normalize(cross(dFdx(v_position), dFdy(v_position)));
  gl_FragColor = vec4(n * 0.5 + 0.5, 1.0);
}