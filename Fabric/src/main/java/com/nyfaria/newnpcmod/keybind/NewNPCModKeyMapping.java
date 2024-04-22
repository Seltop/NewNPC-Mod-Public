//package com.nyfaria.newnpcmod.keybind;
//
//import com.mojang.blaze3d.platform.InputConstants;
//import de.siphalor.amecs.api.AmecsKeyBinding;
//import de.siphalor.amecs.api.KeyModifiers;
//import de.siphalor.amecs.api.PriorityKeyBinding;
//import net.minecraft.resources.ResourceLocation;
//
//import java.util.function.BooleanSupplier;
//
//public class NewNPCModKeyMapping extends AmecsKeyBinding implements PriorityKeyBinding {
//    private final BooleanSupplier action;
//    private final BooleanSupplier releaseAction;
//    public NewNPCModKeyMapping(ResourceLocation id, InputConstants.Type type, int code, String category, KeyModifiers defaultModifiers, BooleanSupplier action, BooleanSupplier releaseAction) {
//        super(id, type, code, category, defaultModifiers);
//        this.action = action;
//        this.releaseAction = releaseAction;
//    }
//    @Override
//    public boolean onPressedPriority() {
//        return action.getAsBoolean();
//    }
//
//    @Override
//    public boolean onReleasedPriority() {
//        return releaseAction.getAsBoolean();
//    }
//}
//
