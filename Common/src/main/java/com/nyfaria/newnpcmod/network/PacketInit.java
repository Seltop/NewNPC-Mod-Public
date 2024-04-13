package com.nyfaria.newnpcmod.network;

import com.nyfaria.newnpcmod.network.packets.c2s.DeleteNPCC2S;
import com.nyfaria.newnpcmod.network.packets.c2s.SetSlotOnStackC2S;
import com.nyfaria.newnpcmod.network.packets.c2s.SetTPToPointC2S;
import com.nyfaria.newnpcmod.network.packets.c2s.SpawnNPCC2S;
import com.nyfaria.newnpcmod.network.packets.c2s.SkinFromPlayerPacketC2S;
import com.nyfaria.newnpcmod.network.packets.c2s.TPToNPCC2S;
import com.nyfaria.newnpcmod.network.packets.c2s.TPToPointC2S;
import com.nyfaria.newnpcmod.network.packets.c2s.UpdateNPCC2S;
import com.nyfaria.newnpcmod.network.packets.s2c.SendExistingToPlayerPacketS2C;
import com.nyfaria.newnpcmod.network.packets.s2c.SendPremadesToPlayerPacketS2C;
import com.nyfaria.newnpcmod.network.packets.s2c.SkinFromPlayerPacketS2C;
import commonnetwork.api.Network;

public class PacketInit {
    public static void loadClass() {
        Network.registerPacket(SkinFromPlayerPacketC2S.LOCATION, SkinFromPlayerPacketC2S.class, SkinFromPlayerPacketC2S::encode, SkinFromPlayerPacketC2S::decode, SkinFromPlayerPacketC2S::handle);
        Network.registerPacket(SkinFromPlayerPacketS2C.LOCATION, SkinFromPlayerPacketS2C.class, SkinFromPlayerPacketS2C::encode, SkinFromPlayerPacketS2C::decode, SkinFromPlayerPacketS2C::handle);
        Network.registerPacket(SpawnNPCC2S.LOCATION, SpawnNPCC2S.class, SpawnNPCC2S::encode, SpawnNPCC2S::decode, SpawnNPCC2S::handle);
        Network.registerPacket(SetSlotOnStackC2S.LOCATION, SetSlotOnStackC2S.class, SetSlotOnStackC2S::encode, SetSlotOnStackC2S::decode, SetSlotOnStackC2S::handle);
        Network.registerPacket(SendPremadesToPlayerPacketS2C.LOCATION, SendPremadesToPlayerPacketS2C.class, SendPremadesToPlayerPacketS2C::encode, SendPremadesToPlayerPacketS2C::decode, SendPremadesToPlayerPacketS2C::handle);
        Network.registerPacket(TPToNPCC2S.LOCATION, TPToNPCC2S.class, TPToNPCC2S::encode, TPToNPCC2S::decode, TPToNPCC2S::handle);
        Network.registerPacket(SendExistingToPlayerPacketS2C.LOCATION, SendExistingToPlayerPacketS2C.class, SendExistingToPlayerPacketS2C::encode, SendExistingToPlayerPacketS2C::decode, SendExistingToPlayerPacketS2C::handle);
        Network.registerPacket(UpdateNPCC2S.LOCATION, UpdateNPCC2S.class, UpdateNPCC2S::encode, UpdateNPCC2S::decode, UpdateNPCC2S::handle);
        Network.registerPacket(DeleteNPCC2S.LOCATION, DeleteNPCC2S.class, DeleteNPCC2S::encode, DeleteNPCC2S::decode, DeleteNPCC2S::handle);
        Network.registerPacket(SetTPToPointC2S.LOCATION, SetTPToPointC2S.class, SetTPToPointC2S::encode, SetTPToPointC2S::decode, SetTPToPointC2S::handle);
        Network.registerPacket(TPToPointC2S.LOCATION, TPToPointC2S.class, TPToPointC2S::encode, TPToPointC2S::decode, TPToPointC2S::handle);

    }

}
