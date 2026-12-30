package com.vibes;

// عدّل الأرقام هنا ثم ابنِ المود من جديد
public final class Settings {
    // الكمية (0 = إيقاف)
    public static final int LEAVES = 6;
    public static final int FIREFLIES = 3;
    public static final int DUST = 12;

    // لون الغبار: أحمر، أخضر، أزرق (من 0 إلى 1)
    public static final float DUST_R = 0.85f, DUST_G = 0.70f, DUST_B = 0.45f;

    // الضباب: كل ما صغر الرقم زاد الضباب (1 = بدون)
    public static final float FOG_SWAMP = 0.45f;
    public static final float FOG_FOREST = 0.75f;
    public static final float FOG_DESERT = 0.70f;

    // تشغيل تعديل الألوان
    public static final boolean COLORS = true;
}
