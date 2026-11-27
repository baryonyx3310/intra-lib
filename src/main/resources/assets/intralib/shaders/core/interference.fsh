#version 150
// Screen interference: the finished frame (Sampler0 = copy of the screen) is re-drawn with horizontal tearing in
// bands, block glitches, a chromatic RGB split and scanlines. Everything scales with Intensity (0..1); at 0 the
// output equals the input. Offsets are quantised to whole pixels to stay in the pixel-art look.

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform vec2 ScreenSize;
uniform float GameTime;
uniform float Intensity;
uniform float Seed;

in vec2 texCoord;
in vec4 vertexColor;

out vec4 fragColor;

float hash(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

void main() {
    float I = clamp(Intensity, 0.0, 1.0);
    vec2 px = 1.0 / max(ScreenSize, vec2(1.0));
    float frame = floor(GameTime * 24000.0 * 1.5 + Seed * 17.0);

    // Horizontal tearing in bands of ~24 px: a fraction of the bands slides sideways each frame.
    float band = floor(gl_FragCoord.y / 24.0);
    float tear = step(1.0 - 0.4 * I, hash(vec2(band, frame)));
    float shift = (hash(vec2(band + 7.0, frame)) - 0.5) * 0.09 * I * tear;
    // Fine per-line jitter.
    shift += (hash(vec2(floor(gl_FragCoord.y / 3.0), frame)) - 0.5) * 0.004 * I;

    // Block glitches: a few rectangles pull their content from elsewhere.
    vec2 block = floor(gl_FragCoord.xy / vec2(48.0, 16.0));
    float blk = step(1.0 - 0.1 * I, hash(block + frame * 0.37));
    vec2 jump = (vec2(hash(block + 1.3), hash(block + 2.1)) - 0.5) * 0.06 * I * blk;

    vec2 uv = texCoord + vec2(shift, 0.0) + jump;
    uv = (floor(uv / px) + 0.5) * px;

    float ca = (0.002 + 0.01 * I) * I;
    vec3 col = vec3(texture(Sampler0, uv + vec2(ca, 0.0)).r,
                    texture(Sampler0, uv).g,
                    texture(Sampler0, uv - vec2(ca, 0.0)).b);
    // Scanlines.
    col *= 1.0 - 0.16 * I * step(0.5, fract(gl_FragCoord.y * 0.5));
    fragColor = vec4(col, 1.0) * ColorModulator;
}
