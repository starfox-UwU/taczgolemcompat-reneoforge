package dev.xkmc.taczgolemcompat.util;

import com.mojang.logging.LogUtils;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.lang.reflect.Method;

/**
 * The clock TaCZ uses for gun timestamps.
 * <p>
 * Since TaCZ 1.2.0 (the official NeoForge 1.21.1 release) every timestamp stored in
 * {@code ShooterDataHolder} comes from TaCZ's own monotonic clock
 * ({@link System#currentTimeMillis()} was replaced by
 * {@code com.tacz.guns.util.time.GunTime}). That clock starts near zero instead of
 * using the Unix epoch, so writing a wall-clock timestamp into the holder (or
 * comparing one against it) silently breaks all cooldown math: e.g. setting
 * {@code drawTimestamp} to {@code System.currentTimeMillis() - 10000} makes TaCZ
 * believe the shooter is still drawing for the next ~55 years and it refuses to
 * shoot or reload.
 * <p>
 * Older TaCZ builds, such as the unofficial NeoForge 1.1.8 port this mod was
 * originally written for, do not ship {@code GunTime} and still use wall clock
 * milliseconds, so the clock is resolved once through reflection and degrades to
 * {@link System#currentTimeMillis()} on those versions.
 */
public final class GunClock {

	private static final Logger LOGGER = LogUtils.getLogger();
	private static final String GUN_TIME_CLASS = "com.tacz.guns.util.time.GunTime";

	@Nullable
	private static final Method NOW_MILLIS = findNowMillis();

	private GunClock() {
	}

	private static @Nullable Method findNowMillis() {
		try {
			Class<?> cls = Class.forName(GUN_TIME_CLASS);
			Method method = cls.getMethod("nowMillis");
			if (method.getReturnType() != long.class) {
				throw new NoSuchMethodException(GUN_TIME_CLASS + "#nowMillis does not return long");
			}
			return method;
		} catch (Throwable e) {
			LOGGER.debug("TaCZ GunTime clock is not available, using wall clock milliseconds instead", e);
			return null;
		}
	}

	/**
	 * Current time in milliseconds on the same clock TaCZ uses for its gun timestamps.
	 */
	public static long nowMillis() {
		Method method = NOW_MILLIS;
		if (method != null) {
			try {
				return (Long) method.invoke(null);
			} catch (Throwable e) {
				LOGGER.warn("Failed to read the TaCZ GunTime clock, using wall clock milliseconds instead", e);
			}
		}
		return System.currentTimeMillis();
	}

}
