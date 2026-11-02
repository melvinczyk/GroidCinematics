package com.groid.cinematics.added.stellaria.helper;

/** GROID: the few easing curves they took from Veil, so nothing of Veil is needed. */
public enum Easing {
    LINEAR {
        public float ease(float t) { return t; }
    },
    EASE_IN_QUAD {
        public float ease(float t) { return t * t; }
    },
    EASE_OUT_QUAD {
        public float ease(float t) { return 1 - (1 - t) * (1 - t); }
    },
    EASE_OUT_CUBIC {
        public float ease(float t) { return 1 - (float) Math.pow(1 - t, 3); }
    },
    EASE_IN_SINE {
        public float ease(float t) { return 1 - (float) Math.cos(t * Math.PI / 2); }
    },
    EASE_IN_CIRC {
        public float ease(float t) { return 1 - (float) Math.sqrt(1 - t * t); }
    },
    EASE_OUT_EXPO {
        public float ease(float t) { return t >= 1 ? 1 : 1 - (float) Math.pow(2, -10 * t); }
    },
    EASE_OUT_ELASTIC {
        public float ease(float t) {
            if (t <= 0 || t >= 1) return t;
            return (float) (Math.pow(2, -10 * t) * Math.sin((t * 10 - 0.75) * (2 * Math.PI / 3)) + 1);
        }
    },
    EASE_IN_BOUNCE {
        public float ease(float t) { return 1 - bounceOut(1 - t); }
    };

    public abstract float ease(float t);

    private static float bounceOut(float t) {
        float n = 7.5625F, d = 2.75F;
        if (t < 1 / d) return n * t * t;
        if (t < 2 / d) return n * (t -= 1.5F / d) * t + 0.75F;
        if (t < 2.5 / d) return n * (t -= 2.25F / d) * t + 0.9375F;
        return n * (t -= 2.625F / d) * t + 0.984375F;
    }
}
