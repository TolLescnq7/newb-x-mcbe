$input v_texcoord0, v_position

#include <bgfx_shader.sh>
#include <MinecraftRenderer.Materials/ActorUtil.dragonh>

uniform vec4 ColorBased;
uniform vec4 ChangeColor;
uniform vec4 UseAlphaRewrite;
uniform vec4 TintedAlphaTestEnabled;
uniform vec4 MatColor;
uniform vec4 OverlayColor;
uniform vec4 MultiplicativeTintColor;
uniform vec4 ActorFPEpsilon;
uniform vec4 HudOpacity;

SAMPLER2D_AUTOREG(s_MatTexture);
SAMPLER2D_AUTOREG(s_MatTexture1);

void main() {
  #if defined(DEPTH_ONLY) || defined(INSTANCING)
    gl_FragColor = vec4(0.0, 0.0, 0.0, 0.0);
    return;
  #elif defined(DEPTH_ONLY_OPAQUE)
    gl_FragColor = vec4(1.0, 1.0, 1.0, 1.0);
    return;
  #endif

  vec4 albedo = getActorAlbedoNoColorChange(v_texcoord0, s_MatTexture, s_MatTexture1, MatColor);

  #ifdef ALPHA_TEST
    float alpha = mix(albedo.a, (albedo.a * OverlayColor.a), TintedAlphaTestEnabled.x);
    if (shouldDiscard(albedo.rgb, alpha, ActorFPEpsilon.x)) {
      discard;
    }
  #endif

  vec3 n = normalize(cross(dFdx(v_position), dFdy(v_position)));
  vec2 uv = v_texcoord0;
  bool overlay =
  (uv.y < 0.25 && uv.x >= 0.5) ||                     // hat
  (uv.y >= 0.5 && uv.y < 0.75 && uv.x < 0.875) ||     // right pants, jacket, right sleeve
  (uv.y >= 0.75 && (uv.x < 0.25 || uv.x >= 0.75));    // left pants, left sleeve

  vec3 col = n * 0.5 + 0.5;
  if (overlay) col = mix(col, vec3(1.0, 1.0, 1.0), 0.5);
  gl_FragColor = vec4(col, 1.0);
}