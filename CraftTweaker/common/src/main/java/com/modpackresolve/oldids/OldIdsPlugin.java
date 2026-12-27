package com.modpackresolve.oldids;

import org.apache.logging.log4j.LogManager;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Adds the hooks to the ID class of the game, but only while there are IDs to replace. The hooks are found by their
 * shape instead of their names, which differ between Minecraft versions and mod loaders.
 */
public class OldIdsPlugin implements IMixinConfigPlugin {

    private static final String OLD_IDS = "com/modpackresolve/oldids/OldIds";
    private static final String STRING = "Ljava/lang/String;";

    @Override
    public void onLoad(final String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {

        return null;
    }

    @Override
    public boolean shouldApplyMixin(final String targetClassName, final String mixinClassName) {

        return OldIds.active();
    }

    @Override
    public void acceptTargets(final Set<String> myTargets, final Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {

        return null;
    }

    @Override
    public void preApply(final String targetClassName, final ClassNode target, final String mixinClassName, final IMixinInfo mixinInfo) {

        int hooks = 0;
        for(final Object it : target.methods) {
            final MethodNode method = (MethodNode) it;
            for(final AbstractInsnNode node : method.instructions.toArray()) {
                if(node.getOpcode() != Opcodes.INVOKESPECIAL || !((MethodInsnNode) node).owner.equals(target.name)) {
                    continue;
                }
                final MethodInsnNode call = (MethodInsnNode) node;
                final InsnList hook = new InsnList();
                if(method.name.equals("<init>") && method.desc.equals("(" + STRING + ")V") && call.desc.equals("([" + STRING + ")V")) {
                    hook.add(new MethodInsnNode(Opcodes.INVOKESTATIC, OLD_IDS, "replace", "([" + STRING + ")[" + STRING, false));
                } else if((method.access & Opcodes.ACC_STATIC) != 0 && call.name.equals("<init>") && call.desc.equals("(" + STRING + STRING + ")V")) {
                    hook.add(new MethodInsnNode(Opcodes.INVOKESTATIC, OLD_IDS, "replace", "(" + STRING + STRING + ")[" + STRING, false));
                    hook.add(new InsnNode(Opcodes.DUP));
                    hook.add(new InsnNode(Opcodes.ICONST_0));
                    hook.add(new InsnNode(Opcodes.AALOAD));
                    hook.add(new InsnNode(Opcodes.SWAP));
                    hook.add(new InsnNode(Opcodes.ICONST_1));
                    hook.add(new InsnNode(Opcodes.AALOAD));
                } else {
                    continue;
                }
                method.instructions.insertBefore(call, hook);
                method.maxStack += 2;
                hooks++;
            }
        }
        if(hooks == 0) {
            LogManager.getLogger("OldIds").error("Found no place to replace old IDs in {}", targetClassName);
        } else {
            LogManager.getLogger("OldIds").info("Old IDs are replaced in {} places", hooks);
        }
    }

    @Override
    public void postApply(final String targetClassName, final ClassNode targetClass, final String mixinClassName, final IMixinInfo mixinInfo) {}

}
