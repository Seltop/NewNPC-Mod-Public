package com.nyfaria.newnpcmod.datagen;

import com.google.common.collect.ImmutableMap;
import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.init.BlockInit;
import com.nyfaria.newnpcmod.init.EntityInit;
import com.nyfaria.newnpcmod.init.ItemInit;
import com.nyfaria.newnpcmod.registration.RegistryObject;
import net.minecraft.data.PackOutput;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.LanguageProvider;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public class ModLangProvider extends LanguageProvider {
    protected static final Map<String, String> REPLACE_LIST = ImmutableMap.of(
            "tnt", "TNT",
            "sus", ""
    );

    public ModLangProvider(PackOutput gen) {
        super(gen, Constants.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        ItemInit.ITEMS.getEntries().forEach(this::itemLang);
        EntityInit.ENTITIES.getEntries().forEach(this::entityLang);
        BlockInit.BLOCKS.getEntries().forEach(this::blockLang);
        add("itemGroup." + Constants.MODID + ".tab", Constants.MOD_NAME);
        add(Constants.MODID + ".button.slot1", "1");
        add(Constants.MODID + ".button.slot2", "2");
        add(Constants.MODID + ".button.slot3", "3");
        add(Constants.MODID + ".button.slot4", "4");
        add(Constants.MODID + ".button.slot5", "5");
        add(Constants.MODID + ".button.slot6", "6");
        add(Constants.MODID + ".button.slot7", "7");
        add(Constants.MODID + ".button.slot8", "8");
        add(Constants.MODID + ".button.slot9", "9");
        add(Constants.MODID + ".button.yes", "Yes");
        add(Constants.MODID + ".button.no", "No");
        add("message." + Constants.MODID + ".set_tp_point", "Position Point Set");
        add("slot."+ Constants.MODID + ".1", "Slot 1: %s");
        add("slot."+ Constants.MODID + ".2", "Slot 2: %s");
        add("slot."+ Constants.MODID + ".3", "Slot 3: %s");
        add("slot."+ Constants.MODID + ".4", "Slot 4: %s");
        add("slot."+ Constants.MODID + ".5", "Slot 5: %s");
        add("slot."+ Constants.MODID + ".6", "Slot 6: %s");
        add("slot."+ Constants.MODID + ".7", "Slot 7: %s");
        add("slot."+ Constants.MODID + ".8", "Slot 8: %s");
        add("slot."+ Constants.MODID + ".9", "Slot 9: %s");
        add("gui."+Constants.MODID + ".wish_to_save", "Do you wish to save your changes?");
        add("tooltip." + Constants.MODID + ".empty", "Empty!");
        add("tooltip." + Constants.MODID + ".selected", "%s/%s %s");
    }

    protected void itemLang(RegistryObject<Item> entry) {
        if (!(entry.get() instanceof BlockItem) || entry.get() instanceof ItemNameBlockItem) {
            addItem(entry, checkReplace(entry));
        }
    }

    protected void blockLang(RegistryObject<Block> entry) {
        addBlock(entry, checkReplace(entry));
    }

    protected void entityLang(RegistryObject<EntityType<?>> entry) {
        addEntityType(entry, checkReplace(entry));
    }

    protected String checkReplace(RegistryObject<?> registryObject) {
        return Arrays.stream(registryObject.getId().getPath().split("_"))
                .map(this::checkReplace)
                .filter(s -> !s.isBlank())
                .collect(Collectors.joining(" "))
                .trim();
    }

    protected String checkReplace(String string) {
        return REPLACE_LIST.containsKey(string) ? REPLACE_LIST.get(string) : StringUtils.capitalize(string);
    }
}
