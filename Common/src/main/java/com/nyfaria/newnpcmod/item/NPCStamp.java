package com.nyfaria.newnpcmod.item;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.api.NPCManager;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import com.nyfaria.newnpcmod.init.EntityInit;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class NPCStamp extends Item {
    public NPCStamp(Properties properties) {
        super(properties);
    }

    protected static final String LIST_KEY = "npcData";
    protected static final String INDEX_KEY = "npcDataIndex";

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if(context.getLevel().isClientSide)
            return InteractionResult.SUCCESS;
        if(context.getHand()!=InteractionHand.MAIN_HAND)
            return InteractionResult.SUCCESS;

        ItemStack stack = context.getItemInHand();
        Vec3 pos = context.getClickLocation();

        if (!context.getPlayer().isShiftKeyDown()) {
            Vec3 containing = BlockPos.containing(pos).getCenter();

            pos = new Vec3(containing.x(), pos.y(), containing.z());
        }

        NPCEntity entity = spawnEntity(stack, (ServerLevel) context.getLevel(), pos);

        if (entity != null) {
            // success!
            return InteractionResult.SUCCESS;
        }

        return super.useOn(context);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if(player.level().isClientSide)
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        if(hand!=InteractionHand.MAIN_HAND)
            return InteractionResult.PASS;

        stack = player.getItemInHand(hand); // why mojang

        if(target instanceof NPCEntity entity){
            boolean shifting = player.isShiftKeyDown();

            // add the npc to the list of npcs if not shifting, otherwise replace with the new npc
            if (!shifting) {
                addNpc(stack, entity.getNpcData());
            } else {
                clearNpcData(stack);
                addNpc(stack, entity.getNpcData());
            }

            return InteractionResult.SUCCESS;
        }
        return super.interactLivingEntity(stack, player, target, hand);
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        super.appendHoverText(pStack, pLevel, pTooltipComponents, pIsAdvanced);

        List<NPCData> data = getNpcData(pStack);

        if (data.isEmpty()) {
            pTooltipComponents.add(Component.translatable("tooltip." + Constants.MODID + ".empty"));
        } else {
            pTooltipComponents.add(Component.translatable("tooltip." + Constants.MODID + ".selected", getCurrentIndex(pStack) + 1, data.size(), data.get(getCurrentIndex(pStack)).getName()));
        }
    }

    /**
     * Get the NPCData from the item stack
     * @param stack The item stack
     * @return A list of all npcdatas on the item stack
     * @author duzo
     */
    protected List<NPCData> getNpcData(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();

        if (!tag.contains(LIST_KEY)) {
            return List.of();
        }

        List<NPCData> result = new ArrayList<>();

        ListTag data = tag.getList(LIST_KEY, 10);
        for (int i = 0; i < data.size(); i++) {
            result.add(new NPCData().deserialize(data.getCompound(i)));
        }

        return result;
    }

    /**
     * Add an NPCData to the item stack
     * @param stack The item stack
     * @param data The NPCData to add
     * @author duzo
     */
    protected void addNpc(ItemStack stack, NPCData data) {
        CompoundTag tag = stack.getOrCreateTag();

        ListTag dataList = tag.contains(LIST_KEY) ? tag.getList(LIST_KEY, 10) : new ListTag();
        dataList.add(data.serialize());
        tag.put(LIST_KEY, dataList);
    }

    /**
     * Removes all NPCData from an ItemStack, and resets the current index
     * @param stack The item stack
     * @return The list of NPCData that was removed from the stack
     * @author duzo
     */
    private List<NPCData> clearNpcData(ItemStack stack){
        CompoundTag tag = stack.getOrCreateTag();
        List<NPCData> result = getNpcData(stack);
        tag.remove(LIST_KEY);

        setIndex(stack, 0, false); // reset index

        return result;
    }

    /**
     * Gets the current index of the selected NPCData in the list
     * @param stack The item stack
     * @return integer index
     * @author duzo
     */
    protected int getCurrentIndex(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        return tag.getInt(INDEX_KEY);
    }

    /**
     * Sets the index of the selected NPCData in the list
     * @param stack The item stack
     * @param index The index to set to
     * @param loops If true, loops the index back around the list instead of throwing an exception
     * @author duzo
     */
    protected void setIndex(ItemStack stack, int index, boolean loops) {
        List<NPCData> data = getNpcData(stack);
        if (loops) {
            index = (index % data.size() + data.size()) % data.size();
        } else if (index < 0 || (index >= data.size() && !data.isEmpty())) {
            throw new IndexOutOfBoundsException("Index out of bounds");
        }

        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt(INDEX_KEY, index);
    }

    /**
     * Gets the NPCData at the specified index
     * @param stack The item stack
     * @param index The index to get
     * @return The NPCData, or empty if the index is erroneous.
     * @see #getCurrentIndex(ItemStack)
     * @author duzo
     */
    protected Optional<NPCData> getNpcData(ItemStack stack, int index) {
        List<NPCData> data = getNpcData(stack);
        if (index < 0 || index >= data.size()) {
            return Optional.empty();
        }

        return Optional.ofNullable(data.get(index));
    }

    /**
     * Spawns a new NPC entity at the given position, using the NPCData at the current index, and then increments the index
     * @param stack The item stack
     * @param level The level to spawn the entity in
     * @param pos The position to spawn the entity at
     * @return The spawned entity, or null
     * @author duzo
     */
    protected NPCEntity spawnEntity(ItemStack stack, ServerLevel level, Vec3 pos) {
        NPCData data = getNpcData(stack, getCurrentIndex(stack)).orElse(null);
        if (data == null) {
            return null;
        }

        // Set translations
        data.setxTrans(pos.x);
        data.setyTrans(pos.y);
        data.setzTrans(pos.z);

        // Create entity
        NPCEntity entity = EntityInit.NPC.get().create(level);
        entity.getEntityData().set(NPCEntity.NPC_DATA, data);
        entity.setPos(pos.x, pos.y, pos.z);
        entity.setNpcId(NPCManager.getNextId());
        NPCManager.addExisting(entity.getNpcId(), entity.blockPosition(), data, level);
        level.addFreshEntity(entity);

        // next index
        setIndex(stack, getCurrentIndex(stack) + 1, true);

        return entity;
    }
}
