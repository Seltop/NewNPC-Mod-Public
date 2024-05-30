package com.nyfaria.newnpcmod;

import com.nyfaria.newnpcmod.api.HypixelItems;
import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.init.BlockInit;
import com.nyfaria.newnpcmod.init.DataSerializerInit;
import com.nyfaria.newnpcmod.init.EntityDataInit;
import com.nyfaria.newnpcmod.init.EntityInit;
import com.nyfaria.newnpcmod.init.ItemInit;
import com.nyfaria.newnpcmod.network.PacketInit;
import com.nyfaria.newnpcmod.network.packets.s2c.SendExistingToPlayerPacketS2C;
import commonnetwork.api.Network;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class CommonClass {
    public static Object2ObjectMap<UUID, Vec3> POSITION_POINTS = new Object2ObjectOpenHashMap<>();
    public static void init() {
        ItemInit.loadClass();
        BlockInit.loadClass();
        EntityInit.loadClass();
        PacketInit.loadClass();
        EntityDataInit.loadClass();
        DataSerializerInit.loadClass();
        HypixelItems.skyblock();
    }


}