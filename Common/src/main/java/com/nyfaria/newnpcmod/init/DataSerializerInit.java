package com.nyfaria.newnpcmod.init;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.registration.EntityDataSerializerHelper;
import com.nyfaria.newnpcmod.registration.RegistrationProvider;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.ResourceLocation;

public class DataSerializerInit {

    public static EntityDataSerializer<NPCData> NPC_DATA = EntityDataSerializerHelper.INSTANCE.register(new ResourceLocation(Constants.MODID,"npc_data"), new EntityDataSerializer<NPCData>(){
        @Override
        public void write(FriendlyByteBuf buffer, NPCData value) {
            buffer.writeNbt(value.serialize());
        }

        @Override
        public NPCData read(FriendlyByteBuf buffer) {
            NPCData npcData = new NPCData();
            npcData.deserialize(buffer.readNbt());
            return npcData;
        }

        @Override
        public NPCData copy(NPCData value) {
            return value;
        }
    });


    public static <E extends Enum<E>> EntityDataSerializer<E> createEnumDataSerializer(Class<E> enumClass) {
        return new EntityDataSerializer<>() {
            @Override
            public void write(FriendlyByteBuf buffer, E value) {
                buffer.writeEnum(value);
            }

            @Override
            public E read(FriendlyByteBuf buffer) {
                return buffer.readEnum(enumClass);
            }

            @Override
            public E copy(E value) {
                return value;
            }
        };
    }
    public static void loadClass() {
    }
}