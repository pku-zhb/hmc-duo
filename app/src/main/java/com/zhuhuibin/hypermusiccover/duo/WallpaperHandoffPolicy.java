package com.zhuhuibin.hypermusiccover.duo;

/** Native square artwork does not own the wallpaper engine or its unlock animation. */
final class WallpaperHandoffPolicy {
    static boolean fadeCoverWallpaper(boolean cover, boolean nativeBackdrop) {
        return cover && !nativeBackdrop;
    }
    static boolean reassertAodDim(boolean cover, boolean nativeBackdrop, boolean locked,
                                  boolean goingAway, boolean aod) {
        return fadeCoverWallpaper(cover, nativeBackdrop) && locked && !goingAway && aod;
    }
    static boolean animateLockClock(boolean requested, boolean screenOn, boolean locked,
                                    boolean goingAway, boolean containerShown) {
        return requested && screenOn && locked && !goingAway && containerShown;
    }
    static boolean fadeWallpaperPush(boolean fadeEnabled, boolean screenOn, boolean locked,
                                     boolean goingAway) {
        return fadeEnabled && screenOn && locked && !goingAway;
    }
    private WallpaperHandoffPolicy() {}
}
