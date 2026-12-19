package cn.royan.ornithedliteloader.remap;

import cn.royan.ornithedliteloader.util.Log;
import io.github.fabriccompatibilitylayers.modremappingapi.api.v2.*;
import net.fabricmc.api.EnvType;

import java.util.*;
import java.util.function.Supplier;

/**
 * Mod Remapping API context for LiteLoader litemods.
 * <p>
 * Production litemods are obfuscated to official (Notch) names because LiteLoader
 * has no runtime deobfuscation. MRA maps them to the current Fabric runtime
 * namespace (named in development, intermediary in production).
 */
public class LiteLoaderModRemapper implements ModRemapper {
	private final List<LiteLoaderCandidate> candidates = Collections.synchronizedList(new ArrayList<LiteLoaderCandidate>());

	public void track(LiteLoaderCandidate candidate) {
		this.candidates.add(candidate);
	}

	@Override
	public String getContextId() {
		return "liteloader";
	}

	@Override
	public void init(CacheHandler cacheHandler) {
	}

	@Override
	public List<ModDiscovererConfig> getModDiscoverers() {
		return Arrays.asList(
			ModDiscovererConfig.builder("mods")
				.fileNameMatcher("(?i).+\\.(litemod|jar|zip)$")
				.candidateCollector(new LiteLoaderCandidateCollector(this))
				.build(),
			ModDiscovererConfig.builder("mods/1.12.2")
				.fileNameMatcher("(?i).+\\.(litemod|jar|zip)$")
				.candidateCollector(new LiteLoaderCandidateCollector(this))
				.build()
		);
	}

	@Override
	public List<ModRemapper> collectSubRemappers(List<ModCandidate> discoveredMods) {
		return Collections.emptyList();
	}

	@Override
	public MappingsConfig getMappingsConfig() {
		return new MappingsConfig() {
			@Override
			public String getSourceNamespace() {
				return "official";
			}

			@Override
			public Supplier<String> getExtraMappings() {
				return null;
			}

			@Override
			public Map<String, String> getRenamingMap() {
				return Collections.emptyMap();
			}

			@Override
			public String getDefaultPackage() {
				// Match Fabricated-Rift: relocate default-package mod classes so they cannot
				// collide with obfuscated Minecraft classes in the default package.
				return "net/minecraft/unmapped/";
			}
		};
	}

	@Override
	public List<RemappingFlags> getRemappingFlags() {
		return Collections.singletonList(RemappingFlags.MIXIN);
	}

	@Override
	public void afterRemapping() {
		Log.info("LiteLoaderModRemapper remapped %d litemod candidate(s)", this.candidates.size());
	}

	@Override
	public void afterAllRemappings() {
	}

	@Override
	public void addRemappingLibraries(List<RemapLibrary> libraries, EnvType environment) {
	}

	@Override
	public void registerAdditionalMappings(MappingBuilder mappingBuilder) {
	}

	@Override
	public void registerPreVisitors(VisitorInfos visitorInfos) {
	}

	@Override
	public void registerPostVisitors(VisitorInfos visitorInfos) {
		// Reflection compatibility, mirroring Fabricated-Rift.
		visitorInfos.registerMethodInvocation(
			"java/lang/Class", "getDeclaredMethod",
			"(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;",
			VisitorInfos.classMember(
				"cn/royan/ornithedliteloader/remap/ReflectionRemapper", "getDeclaredMethod",
				"(Ljava/lang/Class;Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;", true));
		visitorInfos.registerMethodInvocation(
			"java/lang/Class", "getDeclaredField",
			"(Ljava/lang/String;)Ljava/lang/reflect/Field;",
			VisitorInfos.classMember(
				"cn/royan/ornithedliteloader/remap/ReflectionRemapper", "getDeclaredField",
				"(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/reflect/Field;", true));
		visitorInfos.registerMethodInvocation(
			"java/lang/Class", "getMethod",
			"(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;",
			VisitorInfos.classMember(
				"cn/royan/ornithedliteloader/remap/ReflectionRemapper", "getMethod",
				"(Ljava/lang/Class;Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;", true));
		visitorInfos.registerMethodInvocation(
			"java/lang/Class", "getField",
			"(Ljava/lang/String;)Ljava/lang/reflect/Field;",
			VisitorInfos.classMember(
				"cn/royan/ornithedliteloader/remap/ReflectionRemapper", "getField",
				"(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/reflect/Field;", true));
		visitorInfos.registerMethodInvocation(
			"java/lang/Class", "forName",
			"(Ljava/lang/String;ZLjava/lang/ClassLoader;)Ljava/lang/Class;",
			VisitorInfos.classMember(
				"cn/royan/ornithedliteloader/remap/ReflectionRemapper", "forName",
				"(Ljava/lang/String;ZLjava/lang/ClassLoader;)Ljava/lang/Class;", true));
		visitorInfos.registerMethodInvocation(
			"java/lang/Class", "forName",
			"(Ljava/lang/String;)Ljava/lang/Class;",
			VisitorInfos.classMember(
				"cn/royan/ornithedliteloader/remap/ReflectionRemapper", "forName",
				"(Ljava/lang/String;)Ljava/lang/Class;", true));
	}
}
