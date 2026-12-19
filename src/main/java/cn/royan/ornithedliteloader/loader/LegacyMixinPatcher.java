package cn.royan.ornithedliteloader.loader;

import cn.royan.ornithedliteloader.util.Log;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * Compatibility shim for litemods built against old Mixin versions (0.7.x).
 * Newer Mixin rejects @Overwrite methods whose visibility is lower than the target method;
 * widening those methods to public preserves the original behaviour.
 */
public final class LegacyMixinPatcher
{
    private static final String MIXIN_ANNOTATION = "Lorg/spongepowered/asm/mixin/Mixin;";
    private static final String OVERWRITE_ANNOTATION = "Lorg/spongepowered/asm/mixin/injection/Overwrite;";
    private static final String LEGACY_OVERWRITE_ANNOTATION = "Lorg/spongepowered/asm/mixin/Overwrite;";

    private LegacyMixinPatcher()
    {
    }

    public static void patch(Collection<FabricLoadableModFile> containers)
    {
        for (FabricLoadableModFile container : containers)
        {
            if (!container.hasMixins() || !container.toFile().isFile())
            {
                continue;
            }
            try
            {
                if (patchJar(container.toFile()))
                {
                    Log.info("Applied legacy mixin visibility compatibility patch to %s", container.getName());
                }
            }
            catch (Throwable th)
            {
                Log.warning(th, "Unable to apply legacy mixin compatibility patch to %s", container.getName());
            }
        }
    }

    private static boolean patchJar(File jar) throws IOException
    {
        Path source = jar.toPath();
        Path temp = Files.createTempFile("ornithedliteloader-mixin-", ".jar");
        boolean changed = false;
        try (ZipFile zip = new ZipFile(jar); ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(temp)))
        {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements())
            {
                ZipEntry entry = entries.nextElement();
                byte[] data = null;
                if (!entry.isDirectory())
                {
                    try (InputStream stream = zip.getInputStream(entry))
                    {
                        data = readBytes(stream);
                    }
                    if (entry.getName().endsWith(".class"))
                    {
                        byte[] patched = patchClass(data);
                        if (patched != null)
                        {
                            data = patched;
                            changed = true;
                        }
                    }
                }

                ZipEntry copy = new ZipEntry(entry.getName());
                if (entry.getTime() >= 0)
                {
                    copy.setTime(entry.getTime());
                }
                out.putNextEntry(copy);
                if (data != null)
                {
                    out.write(data);
                }
                out.closeEntry();
            }
        }

        if (changed)
        {
            Files.move(temp, source, StandardCopyOption.REPLACE_EXISTING);
        }
        else
        {
            Files.deleteIfExists(temp);
        }
        return changed;
    }

    private static byte[] patchClass(byte[] basicClass)
    {
        ClassNode node = new ClassNode();
        new ClassReader(basicClass).accept(node, 0);
        if (!hasAnnotation(node.visibleAnnotations, MIXIN_ANNOTATION)
                && !hasAnnotation(node.invisibleAnnotations, MIXIN_ANNOTATION))
        {
            return null;
        }

        boolean changed = false;
        for (MethodNode method : node.methods)
        {
            if ((method.access & Opcodes.ACC_ABSTRACT) != 0)
            {
                continue;
            }
            if (!hasAnnotation(method.visibleAnnotations, OVERWRITE_ANNOTATION)
                    && !hasAnnotation(method.invisibleAnnotations, OVERWRITE_ANNOTATION)
                    && !hasAnnotation(method.visibleAnnotations, LEGACY_OVERWRITE_ANNOTATION)
                    && !hasAnnotation(method.invisibleAnnotations, LEGACY_OVERWRITE_ANNOTATION))
            {
                continue;
            }
            int visibility = method.access & (Opcodes.ACC_PUBLIC | Opcodes.ACC_PROTECTED | Opcodes.ACC_PRIVATE);
            if (visibility != Opcodes.ACC_PUBLIC)
            {
                method.access &= ~(Opcodes.ACC_PUBLIC | Opcodes.ACC_PROTECTED | Opcodes.ACC_PRIVATE);
                method.access |= Opcodes.ACC_PUBLIC;
                changed = true;
            }
        }

        if (!changed)
        {
            return null;
        }
        ClassWriter writer = new ClassWriter(0);
        node.accept(writer);
        return writer.toByteArray();
    }

    private static boolean hasAnnotation(List<AnnotationNode> annotations, String descriptor)
    {
        if (annotations == null)
        {
            return false;
        }
        for (AnnotationNode annotation : annotations)
        {
            if (descriptor.equals(annotation.desc))
            {
                return true;
            }
        }
        return false;
    }

    private static byte[] readBytes(InputStream stream) throws IOException
    {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int read;
        while ((read = stream.read(buffer)) != -1)
        {
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }
}
