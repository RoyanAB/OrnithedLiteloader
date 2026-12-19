package cn.royan.ornithedliteloader.remap;

import io.github.fabriccompatibilitylayers.modremappingapi.api.v2.MappingUtils;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Reflection compatibility bridge for litemods, mirroring Fabricated-Rift's
 * RemapAwareClass. Litemods use official names in reflection strings; these
 * wrappers retry failed lookups through Mod Remapping API mappings.
 */
public final class ReflectionRemapper {
	private static final String CONTEXT_ID = "liteloader";

	private ReflectionRemapper() {
	}

	private static String mapClassName(String className) {
		String mapped = MappingUtils.mapClass(CONTEXT_ID, className.replace('.', '/'));
		return mapped == null ? null : mapped.replace('/', '.');
	}

	public static Class<?> forName(String className) throws ClassNotFoundException {
		try {
			return Class.forName(className);
		} catch (ClassNotFoundException original) {
			String mapped = mapClassName(className);
			if (mapped == null || mapped.equals(className)) {
				throw original;
			}
			return Class.forName(mapped);
		}
	}

	public static Class<?> forName(String className, boolean initialize, ClassLoader loader) throws ClassNotFoundException {
		try {
			return Class.forName(className, initialize, loader);
		} catch (ClassNotFoundException original) {
			String mapped = mapClassName(className);
			if (mapped == null || mapped.equals(className)) {
				throw original;
			}
			return Class.forName(mapped, initialize, loader);
		}
	}

	public static Method getDeclaredMethod(Class<?> clazz, String name, Class<?>... parameterTypes) throws NoSuchMethodException {
		try {
			return clazz.getDeclaredMethod(name, parameterTypes);
		} catch (NoSuchMethodException original) {
			String mapped = mapMethodName(clazz, name, parameterTypes);
			if (mapped == null || mapped.equals(name)) {
				throw original;
			}
			try {
				return clazz.getDeclaredMethod(mapped, parameterTypes);
			} catch (NoSuchMethodException ignored) {
				throw original;
			}
		}
	}

	public static Method getMethod(Class<?> clazz, String name, Class<?>... parameterTypes) throws NoSuchMethodException {
		try {
			return clazz.getMethod(name, parameterTypes);
		} catch (NoSuchMethodException original) {
			String mapped = mapMethodName(clazz, name, parameterTypes);
			if (mapped != null && !mapped.equals(name)) {
				try {
					return clazz.getMethod(mapped, parameterTypes);
				} catch (NoSuchMethodException ignored) {
				}
			}
			try {
				return clazz.getDeclaredMethod(name, parameterTypes);
			} catch (NoSuchMethodException ignored) {
				throw original;
			}
		}
	}

	public static Field getDeclaredField(Class<?> clazz, String name) throws NoSuchFieldException {
		try {
			return clazz.getDeclaredField(name);
		} catch (NoSuchFieldException original) {
			String mapped = mapFieldName(clazz, name);
			if (mapped == null || mapped.equals(name)) {
				throw original;
			}
			try {
				return clazz.getDeclaredField(mapped);
			} catch (NoSuchFieldException ignored) {
				throw original;
			}
		}
	}

	public static Field getField(Class<?> clazz, String name) throws NoSuchFieldException {
		try {
			return clazz.getField(name);
		} catch (NoSuchFieldException original) {
			String mapped = mapFieldName(clazz, name);
			if (mapped != null && !mapped.equals(name)) {
				try {
					return clazz.getField(mapped);
				} catch (NoSuchFieldException ignored) {
				}
			}
			try {
				return clazz.getDeclaredField(name);
			} catch (NoSuchFieldException ignored) {
				throw original;
			}
		}
	}

	private static String mapMethodName(Class<?> clazz, String name, Class<?>[] parameterTypes) {
		try {
			MappingUtils.ClassMember member = MappingUtils.mapMethod(CONTEXT_ID, clazz, name, parameterTypes);
			return member == null ? null : member.getName();
		} catch (Throwable th) {
			return null;
		}
	}

	private static String mapFieldName(Class<?> clazz, String name) {
		try {
			MappingUtils.ClassMember member = MappingUtils.mapField(CONTEXT_ID, clazz, name);
			return member == null ? null : member.getName();
		} catch (Throwable th) {
			return null;
		}
	}
}
