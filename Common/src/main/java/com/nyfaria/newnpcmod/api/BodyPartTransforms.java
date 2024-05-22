package com.nyfaria.newnpcmod.api;

import net.minecraft.nbt.CompoundTag;

public class BodyPartTransforms {
    public String boneName;
    public double x;
    public double y;
    public double z;
    public double xRot;
    public double yRot;
    public double zRot;


    public BodyPartTransforms(String boneName, double x, double y, double z, double xRot, double yRot, double zRot) {
        this.boneName = boneName;
        this.x = x;
        this.y = y;
        this.z = z;
        this.xRot = xRot;
        this.yRot = yRot;
        this.zRot = zRot;
    }

    public CompoundTag serialize() {
        CompoundTag tag = new CompoundTag();
        tag.putString("boneName", boneName);
        tag.putDouble("x", x);
        tag.putDouble("y", y);
        tag.putDouble("z", z);
        tag.putDouble("xRot", xRot);
        tag.putDouble("yRot", yRot);
        tag.putDouble("zRot", zRot);
        return tag;
    }

    public static BodyPartTransforms deserialize(CompoundTag tag) {
        return new BodyPartTransforms(
                tag.getString("boneName"),
                tag.getDouble("x"),
                tag.getDouble("y"),
                tag.getDouble("z"),
                tag.getDouble("xRot"),
                tag.getDouble("yRot"),
                tag.getDouble("zRot")
        );
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getZ() {
        return z;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public double getxRot() {
        return xRot;
    }

    public void setxRot(double xRot) {
        this.xRot = xRot;
    }

    public double getyRot() {
        return yRot;
    }

    public void setyRot(double yRot) {
        this.yRot = yRot;
    }

    public double getzRot() {
        return zRot;
    }

    public void setzRot(double zRot) {
        this.zRot = zRot;
    }

    public BodyPartTransforms copy() {
        return new BodyPartTransforms(boneName, x, y, z, xRot, yRot, zRot);
    }
}
