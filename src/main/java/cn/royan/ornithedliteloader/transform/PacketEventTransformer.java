package cn.royan.ornithedliteloader.transform;

import cn.royan.ornithedliteloader.util.Log;
import cn.royan.ornithedliteloader.util.RuntimeNames;
import com.mumfrey.liteloader.core.runtime.Obf;
import com.mumfrey.liteloader.core.runtime.Packets;
import io.github.fabriccompatibilitylayers.modremappingapi.api.v2.MappingUtils;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

import java.util.HashMap;
import java.util.Map;

/**
 * Injects LiteLoader's packet event dispatch into packet processPacket bridges.
 * This replaces the old LaunchWrapper-based LiteLoaderPacketTransformer while
 * keeping the same PacketEvents/PacketHandler/PluginChannel behaviour.
 */
public final class PacketEventTransformer
{
    private static final String PACKET_EVENTS = "com/mumfrey/liteloader/core/PacketEvents";
    private static final String PACKET_EVENT_INFO = "com/mumfrey/liteloader/common/transformers/PacketEventInfo";
    private static final String PACKET_EVENT_INFO_DESC = "Lcom/mumfrey/liteloader/common/transformers/PacketEventInfo;";
    // 1.12.2 official names: net/minecraft/network/Packet = ht, INetHandler = hb, processPacket = a(Lhb;)V
    private static final String PACKET_OFFICIAL = "ht";
    private static final String PROCESS_PACKET_OFFICIAL = "a";
    private static final String PROCESS_PACKET_OFFICIAL_DESC = "(Lhb;)V";

    private static final Object LOCK = new Object();
    private static volatile boolean initialized;
    private static volatile boolean initializing;
    private static Map<String, PacketNode> packets = new HashMap<String, PacketNode>();
    private static String processPacketName;
    private static String processPacketDesc;
    private static String packetEventsHandleDesc;

    private PacketEventTransformer()
    {
    }

    public static void initialize()
    {
        if (initialized || initializing)
        {
            return;
        }
        synchronized (LOCK)
        {
            if (initialized || initializing)
            {
                return;
            }
            initializing = true;
            try
            {
                MappingUtils.ClassMember bridge = MappingUtils.mapMethod(
                        RuntimeNames.CONTEXT_ID, PACKET_OFFICIAL, PROCESS_PACKET_OFFICIAL, PROCESS_PACKET_OFFICIAL_DESC);
                String handlerInternal = RuntimeNames.fromOfficial(Obf.INetHandler.obf);
                if (bridge == null || bridge.getName() == null || bridge.getDesc() == null || handlerInternal == null)
                {
                    Log.warning("Unable to resolve packet event bridge mapping; packet events are disabled");
                    return;
                }

                Map<String, PacketNode> mapped = new HashMap<String, PacketNode>();
                for (Packets packet : Packets.packets)
                {
                    if (packet == null || packet.obf == null)
                    {
                        continue;
                    }
                    String runtimeName = RuntimeNames.fromOfficial(packet.obf);
                    if (runtimeName == null)
                    {
                        continue;
                    }
                    mapped.put(runtimeName, new PacketNode("on" + packet.getShortName(), packet.getIndex()));
                }

                processPacketName = bridge.getName();
                processPacketDesc = bridge.getDesc();
                packetEventsHandleDesc = "(" + PACKET_EVENT_INFO_DESC + "L" + handlerInternal + ";)V";
                packets = mapped;
                initialized = true;
                Log.info("Packet event hooks initialized for %d packet classes (%s %s)",
                        mapped.size(), processPacketName, processPacketDesc);
            }
            catch (Throwable th)
            {
                Log.severe(th, "Unable to initialize packet event hooks");
            }
            finally
            {
                initializing = false;
            }
        }
    }

    public static byte[] transform(String className, byte[] bytes)
    {
        if (!initialized)
        {
            initialize();
        }
        if (!initialized || bytes == null)
        {
            return null;
        }
        String internalName = className.replace('.', '/');
        PacketNode packet = packets.get(internalName);
        if (packet == null)
        {
            return null;
        }

        try
        {
            ClassNode node = new ClassNode();
            new ClassReader(bytes).accept(node, ClassReader.EXPAND_FRAMES);
            boolean changed = false;
            for (MethodNode method : node.methods)
            {
                if (!processPacketName.equals(method.name) || !processPacketDesc.equals(method.desc))
                {
                    continue;
                }
                int eventLocal = method.maxLocals;
                InsnList injected = new InsnList();
                injected.add(new TypeInsnNode(Opcodes.NEW, PACKET_EVENT_INFO));
                injected.add(new InsnNode(Opcodes.DUP));
                injected.add(new LdcInsnNode(packet.eventName));
                injected.add(new VarInsnNode(Opcodes.ALOAD, 0));
                injected.add(new InsnNode(Opcodes.ICONST_1));
                injected.add(new LdcInsnNode(packet.packetId));
                injected.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, PACKET_EVENT_INFO, "<init>",
                        "(Ljava/lang/String;Ljava/lang/Object;ZI)V", false));
                injected.add(new VarInsnNode(Opcodes.ASTORE, eventLocal));
                injected.add(new VarInsnNode(Opcodes.ALOAD, eventLocal));
                injected.add(new VarInsnNode(Opcodes.ALOAD, 1));
                injected.add(new MethodInsnNode(Opcodes.INVOKESTATIC, PACKET_EVENTS, "handlePacket",
                        packetEventsHandleDesc, false));
                injected.add(new VarInsnNode(Opcodes.ALOAD, eventLocal));
                injected.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, PACKET_EVENT_INFO, "isCancelled", "()Z", false));
                LabelNode continueLabel = new LabelNode();
                injected.add(new JumpInsnNode(Opcodes.IFEQ, continueLabel));
                injected.add(new InsnNode(Opcodes.RETURN));
                injected.add(continueLabel);
                injected.add(new FrameNode(Opcodes.F_SAME, 0, null, 0, null));
                method.instructions.insert(injected);
                changed = true;
            }
            if (!changed)
            {
                return null;
            }
            ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            node.accept(writer);
            return writer.toByteArray();
        }
        catch (Throwable th)
        {
            Log.severe(th, "Unable to inject packet event hooks into %s", internalName);
            return null;
        }
    }

    private static final class PacketNode
    {
        private final String eventName;
        private final int packetId;

        private PacketNode(String eventName, int packetId)
        {
            this.eventName = eventName;
            this.packetId = packetId;
        }
    }
}
