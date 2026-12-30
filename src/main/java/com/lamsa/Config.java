package com.lamsa;

// عدّل الأرقام هنا. الألوان والظلال في ملف shaders/post/lamsa_color.json
public final class Config {
    // عدد المحاولات في كل لحظة (0 يطفي التأثير)
    public static final int LEAVES = 12;
    public static final int FIREFLIES = 2;
    public static final int DUST = 4;

    // الضباب: رقم أصغر = ضباب أكثف (1 = بدون تغيير)
    public static final float FOG_SWAMP = 0.45f;
    public static final float FOG_FOREST = 0.75f;
    public static final float FOG_DESERT = 0.80f;
}
