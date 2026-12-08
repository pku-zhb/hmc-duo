package com.zhuhuibin.hypermusiccover.duo;

import org.junit.Test;
import static org.junit.Assert.*;

public class WallpaperHandoffPolicyTest {
    @Test public void squareCoverCannotForceTheNativeWallpapersUnlockAnimation() {
        assertFalse(WallpaperHandoffPolicy.fadeCoverWallpaper(true, true));
        assertFalse(WallpaperHandoffPolicy.fadeCoverWallpaper(false, false));
        assertTrue(WallpaperHandoffPolicy.fadeCoverWallpaper(true, false));
    }
    @Test public void delayedAodCallbacksCannotRedimAnAwakeOrUnlockedWallpaper() {
        assertTrue(WallpaperHandoffPolicy.reassertAodDim(true, false, true, false, true));
        assertFalse(WallpaperHandoffPolicy.reassertAodDim(true, false, true, false, false));
        assertFalse(WallpaperHandoffPolicy.reassertAodDim(true, false, true, true, true));
        assertFalse(WallpaperHandoffPolicy.reassertAodDim(true, false, false, false, true));
        assertFalse(WallpaperHandoffPolicy.reassertAodDim(true, true, true, false, true));
    }
    @Test public void unlockedOrLeavingKeyguardDoesNotSpringClockOrFadeInvisibleWallpaper() {
        assertTrue(WallpaperHandoffPolicy.animateLockClock(true, true, true, false, true));
        assertFalse(WallpaperHandoffPolicy.animateLockClock(true, true, false, false, true));
        assertFalse(WallpaperHandoffPolicy.animateLockClock(true, true, true, true, true));
        assertFalse(WallpaperHandoffPolicy.animateLockClock(true, true, true, false, false));
        assertFalse(WallpaperHandoffPolicy.animateLockClock(true, false, true, false, true));
        assertFalse(WallpaperHandoffPolicy.animateLockClock(false, true, true, false, true));

        assertTrue(WallpaperHandoffPolicy.fadeWallpaperPush(true, true, true, false));
        assertFalse(WallpaperHandoffPolicy.fadeWallpaperPush(true, true, false, false));
        assertFalse(WallpaperHandoffPolicy.fadeWallpaperPush(true, true, true, true));
        assertFalse(WallpaperHandoffPolicy.fadeWallpaperPush(true, false, true, false));
        assertFalse(WallpaperHandoffPolicy.fadeWallpaperPush(false, true, true, false));
    }
}
