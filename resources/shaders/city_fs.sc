$input v_texcoord0

#include <bgfx_shader.sh>

uniform vec4 iTime;
uniform vec4 iResolution;

// Rotate a 2D vector some angle c in radians
void n(inout vec2 y, float c)
{
	y = vec2(y.y, -y.x) * sin(c) + y * cos(c);
}

// Signed distance field for the city fractal variant
float n(vec3 y, float c, float b, float d, float e, float l, float t)
{
	float m = -y.y - t;
	float x = 32.0;

	for (; x > 0.01;)
		m = max(
				min(
					y.z,
					min(
						y = x * vec3(b, d, e) - abs(mod(y, x + x) - x),
						y.y).x),
				m),
			n(y.xz, c),
			x *= l;

	return m;
}

void main()
{
	vec2 fragCoord = v_texcoord0.xy * iResolution.xy;

	float l = 0.0;
	float x = 0.0;
	float e = 0.0;
	float d;
	float c = iTime.x;

	vec3 y = -.5 - vec3(
		c < 1.0 ? 34.0 : c < 2.0 ? 24.0 : c < 3.0 ? 15.0 : c < 4.0 ? -30.5 : -4.46,
		c < .5 ? 15.0 : c < 1.0 ? 35.0 : c < 2.0 ? 6.0 : c < 3.0 ? 6.8 : c < 4.0 ? 4.9 : 9.1,
		c < .5 ? 0.0 : c < 1.0 ? 370.0 * c : c < 2.0 ? 2.9 * c : c < 3.0 ? 40.0 * c : c < 4.0 ? 90.0 * c : c * 21.4);

	vec3 m = vec3(.0015 * fragCoord.xy - vec2(1.0, .55), .5);

	n(m.yz, c < 1.0 ? 1.5 : c < 2.0 ? -.3 : c < 3.0 ? 0.0 : c < 4.0 ? -.2 : 2.5);
	n(m.xz, .6 * fract(c) + (c < 1.0 ? 0.0 : c < 2.0 ? -.3 : c < 3.0 ? -.7 : c < 4.0 ? .5 : -2.5));

	for (; x++ < 200.0;)
		e += d = c < 1.0 ? n(y, 1.34, .59, .75, c < .5 ? -c * 3.0 : .63, .6, 55.0) :
			 c < 2.0 ? n(y, 3.6, .82, .73, .95, .5, 16.0) :
			 c < 3.0 ? n(y, 1.53, .89, .73, .95, .45, 50.0) :
			 c < 4.0 ? n(y, -.22, .74, .76, .92, .57, 53.0) :
			 n(y, .5, .99, .57, .95, .47, 50.0),

			x == 100.0 ?
				(
					y += m * e * (.04 * n(y * -9e5, 1.0, .82, .73, .95, .5, 50.0) + (c < 2.0 ? -.1 : 0.0)),
					m = vec3(1.0, c < 1.0 ? 1.4 : c < 2.0 ? .1 : c < 3.0 ? .7 : 1.0, 1.0),
					n(m.xy, -mod(c * .5, .5)),
					l = l / e - d * 33.0)
				:
				(
					l += d * (c < .5 ? .5 : .01),
					m /= length(m),
					y -= m * d);

	float finalColor = min(l, 1.0) * min(1.0, 24.6 - c * 5.0);
	gl_FragColor = vec4(finalColor, finalColor, finalColor, 1.0);
}
