package com.mcmagic.omnira.client;

/** Clockwise from the back left, matching ForgeLayout.TOOLS. */
public final class ForgeSeals {
    private static final int[] COLORS={0xFF76DAFF,0xFF80F5C6,0xFFC3A0FF,0xFFFFCF82};
    public static int color(int corner){return COLORS[corner];}
    private ForgeSeals(){}
}
