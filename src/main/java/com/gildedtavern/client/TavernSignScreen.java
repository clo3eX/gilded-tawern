package com.gildedtavern.client;

import com.gildedtavern.blockentity.TavernEventType;
import com.gildedtavern.blockentity.TavernSignBlockEntity;
import com.gildedtavern.menu.TavernSignMenu;
import com.gildedtavern.network.TavernPayloads;
import com.gildedtavern.recipe.CuttingBoardRecipe;
import com.gildedtavern.recipe.KegRecipe;
import com.gildedtavern.recipe.StoveRecipe;
import com.gildedtavern.registry.ModItems;
import com.gildedtavern.registry.ModRecipes;
import dev.elifian.chaoslib.common.client.render.ChaosGuiBlurRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class TavernSignScreen extends AbstractContainerScreen<TavernSignMenu> {
    private static final int GUI_WIDTH = 232;
    private static final int GUI_HEIGHT = 216;
    private static final int RECIPES_PER_PAGE = 4;

    private static final int COLOR_OAK_BORDER = 0xFF24140B;
    private static final int COLOR_OAK_FRAME = 0xFF4A2B18;
    private static final int COLOR_OAK_BEVEL = 0xFF6B4423;
    private static final int COLOR_PARCHMENT = 0xFFF2E2C4;
    private static final int COLOR_PARCHMENT_DARK = 0xFFE2CCA5;
    private static final int COLOR_DIVIDER = 0xFF8C6239;
    private static final int COLOR_TEXT_DARK = 0xFF332012;
    private static final int COLOR_TEXT_MUTED = 0xFF6B4E35;

    private int activeTab = 0;
    private int recipePage = 0;

    private Button toggleButton;
    private Button withdrawButton;
    private Button upgradesTabButton;
    private Button recipesTabButton;
    private Button autoWasherButton;
    private Button fastStoveButton;
    private Button cozyDecorButton;
    private Button vipReceptionButton;
    private Button prevPageButton;
    private Button nextPageButton;

    private final List<RecipeDisplayEntry> recipeEntries = new ArrayList<>();
    private ItemStack hoveredStack = ItemStack.EMPTY;

    public TavernSignScreen(TavernSignMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = GUI_WIDTH;
        this.imageHeight = GUI_HEIGHT;
    }

    @Override
    protected void init() {
        super.init();
        loadRecipes();

        int x = this.leftPos;
        int y = this.topPos;

        this.toggleButton = addRenderableWidget(Button.builder(Component.empty(), btn ->
                        PacketDistributor.sendToServer(new TavernPayloads.ToggleTavernPayload(this.menu.getSignPos())))
                .bounds(x + 158, y + 10, 62, 18)
                .build());

        this.withdrawButton = addRenderableWidget(Button.builder(
                        Component.translatable("screen.gilded_tavern.tavern_sign.withdraw"),
                        btn -> PacketDistributor.sendToServer(new TavernPayloads.WithdrawCoinsPayload(this.menu.getSignPos(), 0)))
                .bounds(x + 148, y + 51, 72, 18)
                .build());

        this.upgradesTabButton = addRenderableWidget(Button.builder(
                        Component.translatable("screen.gilded_tavern.tab.upgrades"),
                        btn -> selectTab(0))
                .bounds(x + 12, y + 77, 102, 18)
                .build());

        this.recipesTabButton = addRenderableWidget(Button.builder(
                        Component.translatable("screen.gilded_tavern.tab.recipes"),
                        btn -> selectTab(1))
                .bounds(x + 118, y + 77, 102, 18)
                .build());

        this.autoWasherButton = addRenderableWidget(Button.builder(Component.empty(), btn ->
                        purchaseUpgrade(TavernSignBlockEntity.UPGRADE_AUTO_WASHER))
                .bounds(x + 152, y + 102, 64, 16)
                .build());

        this.fastStoveButton = addRenderableWidget(Button.builder(Component.empty(), btn ->
                        purchaseUpgrade(TavernSignBlockEntity.UPGRADE_FAST_STOVE))
                .bounds(x + 152, y + 128, 64, 16)
                .build());

        this.cozyDecorButton = addRenderableWidget(Button.builder(Component.empty(), btn ->
                        purchaseUpgrade(TavernSignBlockEntity.UPGRADE_COZY_DECOR))
                .bounds(x + 152, y + 154, 64, 16)
                .build());

        this.vipReceptionButton = addRenderableWidget(Button.builder(Component.empty(), btn ->
                        purchaseUpgrade(TavernSignBlockEntity.UPGRADE_VIP_RECEPTION))
                .bounds(x + 152, y + 180, 64, 16)
                .build());

        this.prevPageButton = addRenderableWidget(Button.builder(
                        Component.translatable("screen.gilded_tavern.recipe.prev"), btn -> changePage(-1))
                .bounds(x + 14, y + 188, 24, 16)
                .build());

        this.nextPageButton = addRenderableWidget(Button.builder(
                        Component.translatable("screen.gilded_tavern.recipe.next"), btn -> changePage(1))
                .bounds(x + 194, y + 188, 24, 16)
                .build());

        refreshWidgetState();
    }

    private void loadRecipes() {
        recipeEntries.clear();
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        RecipeManager manager = mc.level.getRecipeManager();
        ItemStack cuttingIcon = new ItemStack(ModItems.CUTTING_BOARD.get());
        ItemStack stoveIcon = new ItemStack(ModItems.STOVE.get());
        ItemStack kegIcon = new ItemStack(ModItems.KEG.get());

        List<RecipeHolder<CuttingBoardRecipe>> cutting = new ArrayList<>(manager.getAllRecipesFor(ModRecipes.CUTTING_TYPE.get()));
        cutting.sort(Comparator.comparing(h -> h.id().getPath()));
        for (RecipeHolder<CuttingBoardRecipe> holder : cutting) {
            CuttingBoardRecipe r = holder.value();
            recipeEntries.add(new RecipeDisplayEntry(
                    cuttingIcon,
                    Component.translatable("screen.gilded_tavern.recipe.cutting", r.chops()),
                    r.getIngredients(),
                    r.getResultItem(mc.level.registryAccess())
            ));
        }

        List<RecipeHolder<StoveRecipe>> stove = new ArrayList<>(manager.getAllRecipesFor(ModRecipes.STOVE_TYPE.get()));
        stove.sort(Comparator.comparing(h -> h.id().getPath()));
        for (RecipeHolder<StoveRecipe> holder : stove) {
            StoveRecipe r = holder.value();
            recipeEntries.add(new RecipeDisplayEntry(
                    stoveIcon,
                    Component.translatable("screen.gilded_tavern.recipe.stove", r.cookTime() / 20),
                    r.getIngredients(),
                    r.getResultItem(mc.level.registryAccess())
            ));
        }

        List<RecipeHolder<KegRecipe>> keg = new ArrayList<>(manager.getAllRecipesFor(ModRecipes.KEG_TYPE.get()));
        keg.sort(Comparator.comparing(h -> h.id().getPath()));
        for (RecipeHolder<KegRecipe> holder : keg) {
            KegRecipe r = holder.value();
            recipeEntries.add(new RecipeDisplayEntry(
                    kegIcon,
                    Component.translatable("screen.gilded_tavern.recipe.keg", r.servings()),
                    r.getIngredients(),
                    r.getResultItem(mc.level.registryAccess())
            ));
        }

        int totalPages = Math.max(1, (recipeEntries.size() + RECIPES_PER_PAGE - 1) / RECIPES_PER_PAGE);
        if (recipePage >= totalPages) {
            recipePage = totalPages - 1;
        }
    }

    private void purchaseUpgrade(int upgradeBit) {
        PacketDistributor.sendToServer(new TavernPayloads.PurchaseUpgradePayload(this.menu.getSignPos(), upgradeBit));
    }

    private void selectTab(int tab) {
        this.activeTab = tab;
        refreshWidgetState();
    }

    private void changePage(int delta) {
        int totalPages = Math.max(1, (recipeEntries.size() + RECIPES_PER_PAGE - 1) / RECIPES_PER_PAGE);
        this.recipePage = Math.clamp(this.recipePage + delta, 0, totalPages - 1);
        refreshWidgetState();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        refreshWidgetState();
    }

    private void refreshWidgetState() {
        if (toggleButton == null) {
            return;
        }

        boolean open = this.menu.isOpen();
        toggleButton.setMessage(Component.translatable(open
                ? "screen.gilded_tavern.tavern_sign.action.close"
                : "screen.gilded_tavern.tavern_sign.action.open"));

        int treasury = this.menu.getTreasury();
        withdrawButton.active = treasury > 0;

        upgradesTabButton.active = activeTab != 0;
        recipesTabButton.active = activeTab != 1;

        boolean upgradesVisible = activeTab == 0;
        autoWasherButton.visible = upgradesVisible;
        fastStoveButton.visible = upgradesVisible;
        cozyDecorButton.visible = upgradesVisible;
        vipReceptionButton.visible = upgradesVisible;

        updateUpgradeButton(autoWasherButton, TavernSignBlockEntity.UPGRADE_AUTO_WASHER, TavernSignBlockEntity.COST_AUTO_WASHER, treasury);
        updateUpgradeButton(fastStoveButton, TavernSignBlockEntity.UPGRADE_FAST_STOVE, TavernSignBlockEntity.COST_FAST_STOVE, treasury);
        updateUpgradeButton(cozyDecorButton, TavernSignBlockEntity.UPGRADE_COZY_DECOR, TavernSignBlockEntity.COST_COZY_DECOR, treasury);
        updateUpgradeButton(vipReceptionButton, TavernSignBlockEntity.UPGRADE_VIP_RECEPTION, TavernSignBlockEntity.COST_VIP_RECEPTION, treasury);

        boolean recipesVisible = activeTab == 1;
        int totalPages = Math.max(1, (recipeEntries.size() + RECIPES_PER_PAGE - 1) / RECIPES_PER_PAGE);
        prevPageButton.visible = recipesVisible;
        nextPageButton.visible = recipesVisible;
        prevPageButton.active = recipesVisible && recipePage > 0;
        nextPageButton.active = recipesVisible && recipePage < totalPages - 1;
    }

    private void updateUpgradeButton(Button button, int upgradeBit, int cost, int treasury) {
        boolean owned = this.menu.hasUpgrade(upgradeBit);
        if (owned) {
            button.setMessage(Component.translatable("screen.gilded_tavern.upgrade.owned"));
            button.active = false;
        } else {
            button.setMessage(Component.translatable("screen.gilded_tavern.upgrade.buy", cost));
            button.active = treasury >= cost;
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (activeTab == 1 && isHovering(12, 98, 208, 76, mouseX, mouseY)) {
            if (scrollY > 0) {
                changePage(-1);
                return true;
            }
            if (scrollY < 0) {
                changePage(1);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        refreshWidgetState();
        this.hoveredStack = ItemStack.EMPTY;
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
        if (!this.hoveredStack.isEmpty()) {
            guiGraphics.renderTooltip(this.font, this.hoveredStack, mouseX, mouseY);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        ChaosGuiBlurRenderer.blur(guiGraphics, x, y, GUI_WIDTH, GUI_HEIGHT);
        guiGraphics.fill(x, y, x + GUI_WIDTH, y + GUI_HEIGHT, COLOR_OAK_BORDER);
        guiGraphics.fill(x + 2, y + 2, x + GUI_WIDTH - 2, y + GUI_HEIGHT - 2, COLOR_OAK_FRAME);
        guiGraphics.fill(x + 5, y + 5, x + GUI_WIDTH - 5, y + GUI_HEIGHT - 5, COLOR_OAK_BEVEL);
        guiGraphics.fill(x + 7, y + 7, x + GUI_WIDTH - 7, y + GUI_HEIGHT - 7, COLOR_PARCHMENT);

        guiGraphics.fill(x + 10, y + 32, x + GUI_WIDTH - 10, y + 33, COLOR_DIVIDER);
        guiGraphics.fill(x + 10, y + 72, x + GUI_WIDTH - 10, y + 73, COLOR_DIVIDER);
        guiGraphics.fill(x + 10, y + 97, x + GUI_WIDTH - 10, y + GUI_HEIGHT - 10, COLOR_PARCHMENT_DARK);
        guiGraphics.fill(x + 10, y + 97, x + GUI_WIDTH - 10, y + 98, COLOR_DIVIDER);

        guiGraphics.drawString(
                this.font,
                Component.translatable("screen.gilded_tavern.tavern_sign.title"),
                x + 14,
                y + 15,
                COLOR_TEXT_DARK,
                false
        );

        boolean open = this.menu.isOpen();
        int badgeColor = open ? 0xFF2E6F40 : 0xFF8B2626;
        Component statusText = Component.translatable(open
                ? "screen.gilded_tavern.tavern_sign.status.open"
                : "screen.gilded_tavern.tavern_sign.status.closed");
        int badgeW = Math.max(44, this.font.width(statusText) + 10);
        int badgeX = x + 152 - badgeW;
        guiGraphics.fill(badgeX, y + 11, badgeX + badgeW, y + 27, badgeColor);
        guiGraphics.drawCenteredString(this.font, statusText, badgeX + badgeW / 2, y + 15, 0xFFFFFFFF);

        String ratingText = String.format(Locale.ROOT, "%.2f \u2605", this.menu.getRating());
        guiGraphics.drawString(
                this.font,
                Component.translatable("screen.gilded_tavern.tavern_sign.rating", ratingText),
                x + 14,
                y + 38,
                COLOR_TEXT_DARK,
                false
        );

        guiGraphics.drawString(
                this.font,
                Component.translatable("screen.gilded_tavern.tavern_sign.served", this.menu.getServedCount()),
                x + 14,
                y + 50,
                COLOR_TEXT_MUTED,
                false
        );
        guiGraphics.drawString(
                this.font,
                Component.translatable("screen.gilded_tavern.tavern_sign.missed", this.menu.getMissedCount()),
                x + 14,
                y + 60,
                COLOR_TEXT_MUTED,
                false
        );

        int streak = this.menu.getComboStreak();
        float comboMult = Math.min(2.0F, 1.0F + streak * 0.1F);
        String multStr = String.format(Locale.ROOT, "%.1f", comboMult);
        guiGraphics.drawString(
                this.font,
                Component.translatable("screen.gilded_tavern.tavern_sign.combo", streak, multStr),
                x + 76,
                y + 50,
                0xFF8A4B08,
                false
        );

        TavernEventType event = this.menu.getActiveEvent();
        if (event != TavernEventType.NONE) {
            int sec = Math.max(0, this.menu.getEventTicksRemaining() / 20);
            guiGraphics.drawString(
                    this.font,
                    Component.translatable(event.translationKey(), sec),
                    x + 76,
                    y + 60,
                    0xFFB45309,
                    false
            );
        }

        ItemStack coinIcon = new ItemStack(ModItems.TAVERN_COIN.get());
        renderIconWithHover(guiGraphics, coinIcon, x + 118, y + 34, mouseX, mouseY);
        guiGraphics.drawString(
                this.font,
                Component.translatable("screen.gilded_tavern.tavern_sign.treasury", this.menu.getTreasury()),
                x + 137,
                y + 38,
                COLOR_TEXT_DARK,
                false
        );

        if (activeTab == 0) {
            renderUpgradesTab(guiGraphics, x, y);
        } else {
            renderRecipesTab(guiGraphics, x, y, mouseX, mouseY);
        }
    }

    private void renderUpgradesTab(GuiGraphics guiGraphics, int x, int y) {
        renderUpgradeRow(
                guiGraphics,
                x + 14,
                y + 100,
                TavernSignBlockEntity.UPGRADE_AUTO_WASHER,
                "screen.gilded_tavern.upgrade.auto_washer",
                "screen.gilded_tavern.upgrade.auto_washer.desc"
        );
        renderUpgradeRow(
                guiGraphics,
                x + 14,
                y + 126,
                TavernSignBlockEntity.UPGRADE_FAST_STOVE,
                "screen.gilded_tavern.upgrade.fast_stove",
                "screen.gilded_tavern.upgrade.fast_stove.desc"
        );
        renderUpgradeRow(
                guiGraphics,
                x + 14,
                y + 152,
                TavernSignBlockEntity.UPGRADE_COZY_DECOR,
                "screen.gilded_tavern.upgrade.cozy_decor",
                "screen.gilded_tavern.upgrade.cozy_decor.desc"
        );
        renderUpgradeRow(
                guiGraphics,
                x + 14,
                y + 178,
                TavernSignBlockEntity.UPGRADE_VIP_RECEPTION,
                "screen.gilded_tavern.upgrade.vip_reception",
                "screen.gilded_tavern.upgrade.vip_reception.desc"
        );
    }

    private void renderUpgradeRow(GuiGraphics guiGraphics, int rx, int ry, int bit, String nameKey, String descKey) {
        boolean owned = this.menu.hasUpgrade(bit);
        int bg = owned ? 0xFFD9DFC7 : COLOR_PARCHMENT;
        guiGraphics.fill(rx, ry, rx + 204, ry + 24, bg);
        guiGraphics.fill(rx, ry + 24, rx + 204, ry + 25, COLOR_DIVIDER);
        guiGraphics.drawString(this.font, Component.translatable(nameKey), rx + 4, ry + 3, COLOR_TEXT_DARK, false);
        guiGraphics.drawString(this.font, Component.translatable(descKey), rx + 4, ry + 13, COLOR_TEXT_MUTED, false);
    }

    private void renderRecipesTab(GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY) {
        int totalPages = Math.max(1, (recipeEntries.size() + RECIPES_PER_PAGE - 1) / RECIPES_PER_PAGE);
        int startIndex = recipePage * RECIPES_PER_PAGE;
        int endIndex = Math.min(recipeEntries.size(), startIndex + RECIPES_PER_PAGE);

        long cycleTick = Minecraft.getInstance().level != null ? Minecraft.getInstance().level.getGameTime() / 20L : 0L;

        for (int i = startIndex; i < endIndex; i++) {
            int rowIdx = i - startIndex;
            int ry = y + 100 + rowIdx * 18;
            int rx = x + 14;
            RecipeDisplayEntry entry = recipeEntries.get(i);

            guiGraphics.fill(rx, ry, rx + 204, ry + 17, rowIdx % 2 == 0 ? COLOR_PARCHMENT : 0xFFEBD7B5);

            renderIconWithHover(guiGraphics, entry.stationIcon(), rx + 2, ry + 1, mouseX, mouseY);

            int ingX = rx + 24;
            for (Ingredient ingredient : entry.ingredients()) {
                ItemStack[] matching = ingredient.getItems();
                if (matching.length > 0) {
                    ItemStack display = matching[(int) (cycleTick % matching.length)];
                    renderIconWithHover(guiGraphics, display, ingX, ry + 1, mouseX, mouseY);
                }
                ingX += 18;
            }

            guiGraphics.drawString(this.font, Component.translatable("screen.gilded_tavern.recipe.arrow"), rx + 82, ry + 5, COLOR_TEXT_DARK, false);
            renderIconWithHover(guiGraphics, entry.result(), rx + 98, ry + 1, mouseX, mouseY);
            guiGraphics.drawString(this.font, entry.detail(), rx + 120, ry + 5, COLOR_TEXT_MUTED, false);
        }

        Component pageText = Component.translatable("screen.gilded_tavern.recipe.page", recipePage + 1, totalPages);
        guiGraphics.drawCenteredString(this.font, pageText, x + 116, y + 192, COLOR_TEXT_DARK);
    }

    private void renderIconWithHover(GuiGraphics guiGraphics, ItemStack stack, int ix, int iy, int mouseX, int mouseY) {
        if (stack.isEmpty()) {
            return;
        }
        guiGraphics.renderItem(stack, ix, iy);
        if (mouseX >= ix && mouseX < ix + 16 && mouseY >= iy && mouseY < iy + 16) {
            this.hoveredStack = stack;
        }
    }

    private record RecipeDisplayEntry(
            ItemStack stationIcon,
            Component detail,
            NonNullList<Ingredient> ingredients,
            ItemStack result
    ) {
    }
}
