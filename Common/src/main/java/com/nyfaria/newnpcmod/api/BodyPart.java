package com.nyfaria.newnpcmod.api;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum BodyPart implements StringRepresentable {
    HEAD("head"),
    LEFT_ARM("left_arm"),
    RIGHT_ARM("right_arm"),
    LEFT_LEG("left_leg"),
    RIGHT_LEG("right_leg"),
    BODY("body"),
    CAPE("cape");
    private final String name;

    private static final EnumCodec<BodyPart> CODEC = StringRepresentable.fromEnum(BodyPart::values);

    BodyPart(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
    public static Codec<BodyPart> codec() {
        return CODEC;
    }
    public static BodyPart byName(String name) {
        return CODEC.byName(name);
    }
}
