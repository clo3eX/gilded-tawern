package com.gildedtavern.client;

import com.gildedtavern.blockentity.TavernSignBlockEntity;
import dev.elifian.chaoslib.common.api.renderer.GeoBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class TavernSignRenderer extends GeoBlockRenderer<TavernSignBlockEntity> {
    public TavernSignRenderer(BlockEntityRendererProvider.Context context) {
        super(new TavernSignModel());
    }
}
