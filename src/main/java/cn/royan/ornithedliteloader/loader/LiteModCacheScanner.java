package cn.royan.ornithedliteloader.loader;

import cn.royan.ornithedliteloader.transform.LiteLoaderTransformerRegistry;
import cn.royan.ornithedliteloader.transform.PacketEventTransformer;
import cn.royan.ornithedliteloader.util.Log;
import com.mumfrey.liteloader.api.manager.APIProvider;
import com.mumfrey.liteloader.core.EnabledModsList;
import com.mumfrey.liteloader.core.LiteLoaderVersion;
import io.github.fabriccompatibilitylayers.modremappingapi.api.v2.CacheHandler;
import net.fabricmc.loader.impl.launch.FabricLauncherBase;
import org.spongepowered.asm.mixin.Mixins;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;

/**
 * Discovers litemod jars produced by Mod Remapping API and hooks them into Fabric.
 */
public final class LiteModCacheScanner {
	public static final String CONTEXT_ID = "liteloader";
	private static final Set<String> ADDED_CLASSPATH = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
	private static final Set<String> REGISTERED_MIXINS = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());

	private LiteModCacheScanner() {
	}

	public static List<Path> getCacheDirectories() {
		CacheHandler cacheHandler = CacheHandler.getCacheHandler(CONTEXT_ID);
		List<Path> directories = new ArrayList<Path>();
		directories.add(cacheHandler.resolveCache("mods"));
		directories.add(cacheHandler.resolveCache("mods/1.12.2"));
		return directories;
	}

	public static List<FabricLoadableModFile> scanContainers() {
		Map<String, FabricLoadableModFile> containers = new LinkedHashMap<String, FabricLoadableModFile>();
		for (Path directory : getCacheDirectories()) {
			if (!Files.isDirectory(directory)) {
				continue;
			}
			try (java.nio.file.DirectoryStream<Path> stream = Files.newDirectoryStream(directory)) {
				List<Path> paths = new ArrayList<Path>();
				for (Path path : stream) {
					paths.add(path);
				}
				// Keep duplicate-mod resolution deterministic regardless of filesystem enumeration order.
				Collections.sort(paths);
				for (Path path : paths) {
					if (!Files.isRegularFile(path) && !Files.isDirectory(path)) {
						continue;
					}
					File file = path.toFile();
					String metadataJson = LiteModMetadata.read(file);
					if (metadataJson == null) {
						continue;
					}
					Map<String, Object> metadata = LiteModMetadata.parse(metadataJson);
					if (metadata == null) {
						continue;
					}
					String identifier = LiteModMetadata.getIdentifier(metadata, file);
					FabricLoadableModFile candidate = new FabricLoadableModFile(file, metadataJson);
					FabricLoadableModFile existing = containers.get(identifier);
					if (existing == null) {
						containers.put(identifier, candidate);
					} else if (isNewer(candidate, existing)) {
						Log.warning("Duplicate litemod identifier '%s': using newer %s instead of %s",
							identifier, file, existing.toFile());
						containers.put(identifier, candidate);
					} else {
						Log.warning("Duplicate litemod identifier '%s' in %s, ignoring", identifier, file);
					}
				}
			} catch (Exception ex) {
				Log.warning(ex, "Unable to scan remapped litemod directory %s", directory);
			}
		}
		return new ArrayList<FabricLoadableModFile>(containers.values());
	}

	private static boolean isNewer(FabricLoadableModFile candidate, FabricLoadableModFile existing) {
		if (candidate.getRevision() != existing.getRevision()) {
			return candidate.getRevision() > existing.getRevision();
		}
		return candidate.toFile().lastModified() > existing.toFile().lastModified();
	}

	public static void addToClassPath(Path path) {
		if (path == null) {
			return;
		}
		Path absolute = path.toAbsolutePath().normalize();
		String key = absolute.toString();
		if (!ADDED_CLASSPATH.add(key)) {
			return;
		}
		try {
			FabricLauncherBase.getLauncher().addToClassPath(absolute);
			Log.info("Added remapped litemod to Fabric classpath: %s", absolute);
		} catch (Throwable th) {
			ADDED_CLASSPATH.remove(key);
			Log.warning(th, "Unable to add litemod to Fabric classpath: %s", absolute);
		}
	}

	public static void registerMixins(Collection<FabricLoadableModFile> containers) {
		for (FabricLoadableModFile container : containers) {
			for (String config : container.getMixinConfigs()) {
				if (config == null || config.trim().isEmpty()) {
					continue;
				}
				config = config.trim();
				if (!config.endsWith(".json")) {
					Log.warning("Skipping unsupported mixin config '%s' in %s", config, container.getIdentifier());
					continue;
				}
				if (REGISTERED_MIXINS.add(config)) {
					try {
						Mixins.addConfiguration(config);
						Log.info("Registered mixin config %s for litemod %s", config, container.getIdentifier());
					} catch (Throwable th) {
						Log.warning(th, "Error registering mixin config %s for %s", config, container.getIdentifier());
					}
				}
			}
		}
	}

	public static List<FabricLoadableModFile> prepare(File gameDir) {
		List<FabricLoadableModFile> containers = scanContainers();
		List<FabricLoadableModFile> injectionContainers = selectInjectionContainers(containers, gameDir);

		LegacyMixinPatcher.patch(injectionContainers);
		for (FabricLoadableModFile container : injectionContainers) {
			addToClassPath(container.toFile().toPath());
		}
		registerMixins(injectionContainers);
		PacketEventTransformer.initialize();
		LiteLoaderTransformerRegistry.loadTransformers(injectionContainers);
		return injectionContainers;
	}

	/**
	 * Mirrors FabricModEnumerator's enablement/dependency checks before any Mixin
	 * config or class transformer is installed. Without this, a disabled litemod
	 * would still contribute mixins and transformers at preLaunch.
	 */
	private static List<FabricLoadableModFile> selectInjectionContainers(List<FabricLoadableModFile> containers, File gameDir) {
		File configBase = new File(gameDir, "liteconfig");
		EnabledModsList enabledMods = EnabledModsList.createFrom(new File(configBase, "liteloader.profiles.json"));
		String currentVersion = LiteLoaderVersion.CURRENT.getMinecraftVersion();
		int loaderRevision = LiteLoaderVersion.CURRENT.getLoaderRevision();

		Map<String, FabricLoadableModFile> validContainers = new LinkedHashMap<String, FabricLoadableModFile>();
		for (FabricLoadableModFile container : containers) {
			if (!container.hasValidMetaData()) {
				continue;
			}
			String version = container.getTargetVersion();
			if (!"*".equals(version) && !LiteLoaderVersion.CURRENT.isVersionSupported(version)
				&& !currentVersion.equals(version)) {
				continue;
			}
			validContainers.put(container.getIdentifier(), container);
		}

		Set<String> eligibleIds = new LinkedHashSet<String>();
		Set<String> apiOkIds = new HashSet<String>();
		for (Map.Entry<String, FabricLoadableModFile> entry : validContainers.entrySet()) {
			FabricLoadableModFile container = entry.getValue();
			if (!checkRequiredAPIs(container, loaderRevision)) {
				continue;
			}
			apiOkIds.add(entry.getKey());
			if (enabledMods.isEnabled(FabricEnvironment.PROFILE, entry.getKey())) {
				eligibleIds.add(entry.getKey());
			}
		}

		boolean changed = true;
		while (changed) {
			changed = false;
			for (String id : new ArrayList<String>(eligibleIds)) {
				FabricLoadableModFile container = validContainers.get(id);
				boolean satisfied = true;
				for (String dependency : container.getDependencies()) {
					String depId = dependency.toLowerCase(Locale.ENGLISH).trim();
					if (!apiOkIds.contains(depId) || !eligibleIds.contains(depId)) {
						satisfied = false;
						break;
					}
				}
				if (!satisfied) {
					eligibleIds.remove(id);
					changed = true;
				}
			}
		}

		List<FabricLoadableModFile> selected = new ArrayList<FabricLoadableModFile>();
		for (FabricLoadableModFile container : containers) {
			if (eligibleIds.contains(container.getIdentifier())) {
				selected.add(container);
			}
		}
		return selected;
	}

	private static boolean checkRequiredAPIs(FabricLoadableModFile container, int loaderRevision) {
		for (String identifier : container.getRequiredAPIs()) {
			if (identifier == null) {
				return false;
			}
			int minRevision = 0;
			String apiId = identifier;
			if (identifier.contains("@")) {
				Matcher matcher = APIProvider.idAndRevisionPattern.matcher(identifier);
				if (!matcher.matches()) {
					return false;
				}
				apiId = matcher.group(1);
				minRevision = Integer.parseInt(matcher.group(2));
			}
			if (!"liteloader".equals(apiId) || loaderRevision < minRevision) {
				return false;
			}
		}
		return true;
	}
}
