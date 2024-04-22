package com.nyfaria.newnpcmod.mixin;

import com.google.common.collect.ImmutableMap;
import com.nyfaria.newnpcmod.platform.Services;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public class ConfigPlugin implements IMixinConfigPlugin {

    private static final Supplier<Boolean> TRUE = () -> true;

    private static final Map<String, Supplier<Boolean>> CONDITIONS = ImmutableMap.of(
            "com.nyfaria.newnpcmod.mixin.NPCEntityMixin", () -> {
                if(FabricLoader.getInstance() ==null){
                    return false;
                }
                return FabricLoader.getInstance().isModLoaded("skinlayers3d");
            },
            "com.nyfaria.newnpcmod.mixin.CustomPlayerRendererMixin", () -> {
                if(FabricLoader.getInstance() ==null){
                    return false;
                }
                return FabricLoader.getInstance().isModLoaded("skinlayers3d");
            }
    );
    private static final List<String> MIXINS = List.of(
      "NPCEntityMixin"
    );

    @Override
    public void onLoad(String mixinPackage) {

    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return CONDITIONS.getOrDefault(mixinClassName, TRUE).get();
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {

    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }


}