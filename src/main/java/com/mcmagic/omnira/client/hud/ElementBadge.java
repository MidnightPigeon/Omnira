package com.mcmagic.omnira.client.hud;

import com.mcmagic.omnira.spell.SpellPattern;
import com.mcmagic.omnira.spell.SpellPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FastColor;

/** Three-pixel corner markers, kept inside the selected slot frame. */
enum ElementBadge {
    HARM(0xFFEF8A8F), HEALING(0xFF8EDBA4), DISSOCIATION(0xFFC391FD),
    CONSTRUCTION(0xFF83D9EB), MIST(0xFF937BB7),
    ANNIHILATION(HARM, CONSTRUCTION),
    ASH_CLOUD(CONSTRUCTION, MIST),
    BANISHMENT(DISSOCIATION, MIST),
    BEDROCK_SPELL(CONSTRUCTION, CONSTRUCTION),
    CLEANSE(HEALING, DISSOCIATION),
    CORROSIVE_MIST(MIST, MIST),
    CRYSTALLIZATION(HEALING, CONSTRUCTION),
    DISSECTION(DISSOCIATION, DISSOCIATION),
    DISSIPATION(HEALING, MIST),
    FULL_RESTORE(HEALING, HEALING),
    HEAVY_STRIKE(HARM, HARM),
    INTACT_HARVEST(DISSOCIATION, CONSTRUCTION),
    LIFE_SIPHON(HARM, HEALING),
    SHADOW_EXECUTION(HARM, MIST),
    SHATTER(HARM, DISSOCIATION),    ERROR(0xFFFF82DD,0xFF9EEFFF,"##.",".+#","#.."),
    ROTATION(0xFFE6CCFF,0xFFFFE89F,".#.","#+#",".#."),
    RELOAD(0xFFA7B7FF,0xFFE4FFEC,"###","#..",".++");

    private final int first, second;
    private final String[] pixels;

    ElementBadge(int color) { this(color,color,"###","###","###"); }
    ElementBadge(ElementBadge a, ElementBadge b) {
        this(a.first,a==b?FastColor.ARGB32.lerp(.32F,b.first,0xFFFFFFFF):b.first,"###","##+","#++");
    }
    ElementBadge(int first,int second,String... pixels) {
        this.first=first;
        this.second=second;
        this.pixels=pixels;
    }

    private static final java.util.Map<String,ElementBadge> COMPOUNDS = java.util.Arrays.stream(values())
            .collect(java.util.stream.Collectors.toUnmodifiableMap(
                    badge -> "element_"+badge.name().toLowerCase(java.util.Locale.ROOT), badge -> badge));

    static void draw(GuiGraphics g,int x,int y,SpellPattern pattern,SpellPayload payload) {
        ElementBadge badge=firstElement(pattern,payload);
        if(badge==null)return;
        for(int row=0;row<3;row++)for(int col=0;col<3;col++) {
            char pixel=badge.pixels[row].charAt(col);
            if(pixel!='.')g.fill(x+col,y+row,x+col+1,y+row+1,pixel=='#'?badge.first:badge.second);
        }
    }

    private static ElementBadge firstElement(SpellPattern pattern,SpellPayload payload) {
        if(pattern.worldRotation())return ROTATION;
        if(pattern.chaosTheory())return ERROR;
        if(payload.effects().isEmpty())return payload.damage()>0?HARM:null;
        var effect=payload.effects().getFirst();
        return switch(effect.operation()) {
            case "potion" -> effect.healing()?HEALING:HARM;
            case "construction" -> CONSTRUCTION;
            case "dissociation" -> DISSOCIATION;
            case "dark_breath" -> MIST;
            case "reload" -> RELOAD;
            default -> COMPOUNDS.get(effect.operation());
        };
    }
}
