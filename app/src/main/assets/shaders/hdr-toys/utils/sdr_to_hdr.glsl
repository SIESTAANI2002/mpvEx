//!HOOK OUTPUT
//!BIND HOOKED
//!DESC sdr to hdr boost

vec3 sdr_linearize(vec3 c) {
    return pow(clamp(c, vec3(0.0), vec3(1.0)), vec3(2.2));
}

vec3 sdr_encode(vec3 c) {
    return pow(clamp(c, vec3(0.0), vec3(1.0)), vec3(1.0 / 2.2));
}

vec4 hook() {
    vec4 color = HOOKED_tex(HOOKED_pos);
    vec3 lin = sdr_linearize(color.rgb);

    float luma = dot(lin, vec3(0.2126, 0.7152, 0.0722));

    // Gentle shadow toe contrast + highlight expansion curve
    float shadowMask = smoothstep(0.0, 0.14, luma);
    float highlightMask = smoothstep(0.16, 0.95, luma);
    float lumaGain = mix(0.90, 1.55, highlightMask) * mix(0.92, 1.0, shadowMask);

    vec3 expanded = lin * lumaGain;
    // Soft Filmic shoulder roll-off to preserve highlight detail
    vec3 mapped = (expanded * 1.18) / (vec3(1.0) + expanded * 0.24);

    // Subtle perceptual color-volume uplift without over-saturating skin tones
    float mappedLuma = dot(mapped, vec3(0.2126, 0.7152, 0.0722));
    mapped = mix(vec3(mappedLuma), mapped, 1.16);

    color.rgb = sdr_encode(mapped);
    return color;
}
