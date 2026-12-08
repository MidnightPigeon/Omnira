package com.mcmagic.omnira.client.hud;

import com.mcmagic.omnira.spell.SpellPattern;
import com.mcmagic.omnira.spell.ElementType;
import net.minecraft.util.FastColor;
import net.minecraft.client.gui.GuiGraphics;

/** Seven-pixel silhouettes remain legible at the smallest lattice HUD scale. */
enum SpellGlyph {
    EARTH_DIRECT("...#...", "...#...", ".#.#.#.", "..###..", ".......", "#######", ".#...#."),
    WATER_DIRECT("..###..", "..###..", "...#...", ".#####.", ".#.#.#.", "...#...", "..#.#.."),
    FIRE_DIRECT("###.###", "#.....#", "#..#..#", "..###..", "#..#..#", "#.....#", "###.###"),
    AIR_DIRECT("...#...", "..#.#..", ".#.#.#.", "#.###.#", ".#.#.#.", "..#.#..", "...#..."),
    EARTH_EARTH(".#.#.#.", ".#.#.#.", ".#####.", ".#.#.#.", ".#.#.#.", "#######", ".#...#."),
    EARTH_WATER("..###..", ".#...#.", "#.....#", ".#...#.", "..###..", ".......", "+++++++"),
    EARTH_FIRE(".#...#.", "...#...", "#..#..#", ".#.#.#.", "..###..", ".++.++.", "+++++++"),
    EARTH_AIR("...#...", "..###..", "...#...", "..+++..", "..+.+..", "..+++..", ".+...+."),
    WATER_EARTH(".#####.", "#.....#", "#..+..#", "#.+++.#", "#..+..#", ".#...#.", "..###.."),
    WATER_WATER("..###..", ".#...##", "#..#..#", "#.....#", "#..#..#", "##...#.", "..###.."),
    WATER_FIRE("...#...", "#.....#", ".#.+.#.", "..+++..", "##.+.##", "..#.#..", "...#..."),
    WATER_AIR(".....##", "...+..#", "..+++..", "..+....", ".#####.", "##..#..", "...#..."),
    FIRE_EARTH(".#####.", "#.....#", "#.+++.#", "#.+.+.#", "#.+++.#", "#.....#", ".#####."),
    FIRE_WATER("..##...", ".#..##.", "#..+.##", "#.+++.#", "##.+..#", ".##..#.", "...##.."),
    FIRE_FIRE("#..#..#", ".#...#.", "..###..", "#.#.#.#", "..###..", ".#...#.", "#..#..#"),
    FIRE_AIR("....+.+", ".....+.", "....+.+", "..##...", ".#.....", ".#.....", "##....."),
    AIR_EARTH("..#####", "..#....", "..#....", "+++....", "..#....", "..#....", "..#####"),
    AIR_WATER("....#..", "..##.#.", ".#....#", "#..+..#", ".#...#.", "..+++..", "++....."),
    AIR_FIRE("....+..", "..+...#", "...++#.", ".+++.##", "...###.", ".+#...#", "+...#.."),
    AIR_AIR(".....##", "....###", "...###.", "..#....", ".#.#...", "#.#....", ".#....."),
    UNORDERED_COMBINATION("..####.", ".#...##", ".....#.", "....#..", "...#...", ".......", "...#..."),
    CHAOS_THEORY("...##..", "..#..#.", "..#..#.", "+++++++", "..#..#.", "..#..#.", "...##.."),
    CONVERGENCE("##...##", ".##.##.", "..#.#..", "...+...", ".......", "...#...", "..###.."),
    AEGIS("##...##", "#######", "#.....#", "#..+..#", ".#.+.#.", "..#.#..", "...+..."),
    SANCTUARY("...#...", "..#.#..", ".#...#.", "#.....#", "#.....#", ".+++++.", "..+++.."),
    ETCHING("#..#..#", ".#.#.#.", "..#+#..", "##+.+##", "..#+#..", ".#.#.#.", "#..#..#"),
    REVERSE_TIMEFLOW("#######", ".#...#.", "..#.#..", "...+...", "..###..", ".#####.", "#######"),
    SPATIAL_BLADE("......+", "....++.", "...###.", "..###..", ".###...", "..#....", "##....."),
    WORLD_ROTATION("..####.", ".#....#", "#..+..#", "#.+++.#", "#..+..#", "#....#.", ".####..");

    private final String[] rows;
    SpellGlyph(String... rows) { this.rows = rows; }

    private static final java.util.Map<String, SpellGlyph> BY_KEY = java.util.Arrays.stream(values())
            .collect(java.util.stream.Collectors.toUnmodifiableMap(
                    glyph -> glyph.name().toLowerCase(java.util.Locale.ROOT), glyph -> glyph));

    static SpellGlyph of(SpellPattern pattern) {
        return BY_KEY.get(pattern.serializedName());
    }

    private static final ElementType[] CHAOS_COLORS = {ElementType.EARTH, ElementType.WATER, ElementType.FIRE, ElementType.AIR};

    private int bodyColor(SpellPattern pattern, float ticks) {
        return switch (this) {
            case UNORDERED_COMBINATION -> {
                float phase = ticks / 30F;
                int segment = (int)phase;
                yield FastColor.ARGB32.lerp(phase - segment, CHAOS_COLORS[segment & 3].tooltipColor(),
                        CHAOS_COLORS[(segment + 1) & 3].tooltipColor());
            }
            case CHAOS_THEORY -> 0xD6BEFF;
            case CONVERGENCE -> 0xF39080;
            case AEGIS -> 0xE8AB52;
            case SANCTUARY -> 0xE7CD91;
            case ETCHING -> 0xAEA0C9;
            default -> pattern.shapeElement() == null ? pattern.tooltipColor() : pattern.shapeElement().tooltipColor();
        };
    }

    void draw(GuiGraphics graphics, int x, int y, SpellPattern pattern, int alpha, float ticks) {
        int body = bodyColor(pattern, ticks);
        int accent = switch (this) {
            case CONVERGENCE, AEGIS, SANCTUARY -> 0xFFF3CF;
            case ETCHING, REVERSE_TIMEFLOW, SPATIAL_BLADE, WORLD_ROTATION -> 0xEEF5FF;
            default -> pattern.tooltipColor();
        };
        int pulse = (int)(ticks % 20 * 7 / 20);
        for (int row = 0; row < rows.length; row++) {
            for (int col = 0; col < rows[row].length(); col++) {
                char pixel = rows[row].charAt(col);
                if (pixel == '.') continue;
                int tint = pixel == '+' ? accent : body;
                if (this == CHAOS_THEORY && pixel == '+')
                    tint = col == pulse ? 0xFFFFFF : 0xA3A2FF;
                graphics.fill(x + col, y + row, x + col + 1, y + row + 1, (alpha << 24) | tint);
            }
        }
    }
}
