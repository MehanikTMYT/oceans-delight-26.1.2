package com.scouter.oceansdelight.items;


import com.scouter.oceansdelight.OceansDelight;
import com.scouter.oceansdelight.blocks.ODBlocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;


public class ODItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(OceansDelight.MODID);

    //From Blocks

    public static final DeferredItem<Item> TENTACLES = food("tentacles", ODFoods.TENTACLES);

    public static final DeferredItem<Item> CUT_TENTACLES = food("cut_tentacles", ODFoods.CUT_TENTACLES);

    public static final DeferredItem<Item> SQUID_RINGS = food("squid_rings", ODFoods.SQUID_RINGS, Items.BOWL);

    public static final DeferredItem<Item> TENTACLE_ON_A_STICK = food("tentacle_on_a_stick", ODFoods.TENTACLE_ON_A_STICK);

    public static final DeferredItem<Item> BAKED_TENTACLE_ON_A_STICK = food("baked_tentacle_on_a_stick", ODFoods.BAKED_TENTACLE_ON_A_STICK);

    public static final DeferredItem<Item> STUFFED_SQUID = food("stuffed_squid", ODFoods.STUFFED_SQUID);

    public static final DeferredItem<Item> COOKED_STUFFED_SQUID = food("cooked_stuffed_squid", ODFoods.COOKED_STUFFED_SQUID);



    public static final DeferredItem<Item> GUARDIAN = ITEMS.registerItem("guardian", Item::new, Item.Properties::new);
    public static final DeferredItem<Item> GUARDIAN_SOUP = fromBlock(ODBlocks.GUARDIAN_SOUP);
    public static final DeferredItem<Item> GUARDIAN_TAIL = food("guardian_tail", ODFoods.GUARDIAN_TAIL);

    public static final DeferredItem<Item> COOKED_GUARDIAN_TAIL = food("cooked_guardian_tail", ODFoods.COOKED_GUARDIAN_TAIL);


    public static final DeferredItem<Item> BOWL_OF_GUARDIAN_SOUP = food("bowl_of_guardian_soup", ODFoods.BOWL_OF_GUARDIAN_SOUP, Items.BOWL);

    public static final DeferredItem<Item> ELDER_GUARDIAN_SLAB = food("elder_guardian_slab", ODFoods.ELDER_GUARDIAN_SLAB);

    public static final DeferredItem<Item> ELDER_GUARDIAN_SLICE = food("elder_guardian_slice", ODFoods.ELDER_GUARDIAN_SLICE);

    public static final DeferredItem<Item> COOKED_ELDER_GUARDIAN_SLICE = food("cooked_elder_guardian_slice", ODFoods.COOKED_ELDER_GUARDIAN_SLICE);

    public static final DeferredItem<Item> ELDER_GUARDIAN_ROLL = food("elder_guardian_roll", ODFoods.ELDER_GUARDIAN_ROLL);

    public static final DeferredItem<Item> CABBAGE_WRAPPED_ELDER_GUARDIAN = food("cabbage_wrapped_elder_guardian", ODFoods.CABBAGE_WRAPPED_ELDER_GUARDIAN);

    public static final DeferredItem<Item> FUGU_SLICE = food("fugu_slice", ODFoods.FUGU_SLICE);

    public static final DeferredItem<Item> FUGU_ROLL = food("fugu_roll", ODFoods.FUGU_ROLL);

    public static final DeferredItem<Item> BRAISED_SEA_PICKLE = food("braised_sea_pickle", ODFoods.BRAISED_SEA_PICKLE, Items.BOWL);

    public static final DeferredItem<Item> STUFFED_COD = food("stuffed_cod", ODFoods.STUFFED_COD);

    public static final DeferredItem<Item> KELP_ENCRUSTED_COD = food("kelp_encrusted_cod", ODFoods.KELP_CRUSTED_COD);

    public static final DeferredItem<Item> COOKED_STUFFED_COD = food("cooked_stuffed_cod", ODFoods.COOKED_STUFFED_COD);

    public static final DeferredItem<Item> HONEY_FRIED_KELP = food("honey_fried_kelp", ODFoods.HONEY_FRIED_KELP);

    public static final DeferredItem<Item> SEAGRASS_SALAD = food("seagrass_salad", ODFoods.SEAGRASS_SALAD, Items.BOWL);

    /**
     * PORT(26.1): Item's constructor resolves descriptionId/model from Properties.id, which only
     * {@code registerItem} sets - the plain register(Supplier) overload throws "Item id not set".
     * The function form receives Properties with the id already applied.
     */
    private static DeferredItem<Item> food(String name, ODFoods.ODFood food, Item craftRemainder) {
        return ITEMS.registerItem(name,
                properties -> new Item(properties.food(food.food(), food.consumable()).craftRemainder(craftRemainder)),
                Item.Properties::new);
    }

    private static DeferredItem<Item> food(String name, ODFoods.ODFood food) {
        return ITEMS.registerItem(name,
                properties -> new Item(properties.food(food.food(), food.consumable())),
                Item.Properties::new);
    }

    public static <B extends Block> DeferredItem<Item> fromBlock(DeferredBlock<B> block) {
        return ITEMS.registerItem(block.getId().getPath(),
                properties -> new BlockItem(block.get(), properties),
                Item.Properties::new);
    }
}
