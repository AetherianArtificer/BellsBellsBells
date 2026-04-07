package com.aetherianartificer.bellsbellsbells.client;

import com.aetherianartificer.bellsbellsbells.BellMaterial;
import com.aetherianartificer.bellsbellsbells.ModRL;
import com.aetherianartificer.bellsbellsbells.block.MaterialBellBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.EnumMap;
import java.util.Map;

public class MaterialBellRenderer implements BlockEntityRenderer<MaterialBellBlockEntity> {
    private static final Map<BellMaterial, ResourceLocation> TEXTURES = new EnumMap<>(BellMaterial.class);
    private static final ResourceLocation FALLBACK_TEXTURE =
            ModRL.mc("textures/entity/bell/bell_body.png");

    static {
        for (BellMaterial material : BellMaterial.values()) {
            TEXTURES.put(material, ModRL.of(
                    "textures/entity/bell/" + material.getName() + "_bell_body.png"
            ));
        }
    }

    private final ModelPart bellBody;

    public MaterialBellRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart modelPart = context.bakeLayer(ModelLayers.BELL);
        this.bellBody = modelPart.getChild("bell_body");
    }

    @Override
    public void render(MaterialBellBlockEntity bellEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        float ringProgress = bellEntity.ticks + partialTick;
        float xRot = 0.0f;
        float zRot = 0.0f;

        if (bellEntity.shaking) {
            float swing = Mth.sin(ringProgress / (float) Math.PI) / (4.0f + ringProgress / 3.0f);
            if (bellEntity.clickDirection == Direction.NORTH) {
                xRot = -swing;
            } else if (bellEntity.clickDirection == Direction.SOUTH) {
                xRot = swing;
            } else if (bellEntity.clickDirection == Direction.EAST) {
                zRot = -swing;
            } else if (bellEntity.clickDirection == Direction.WEST) {
                zRot = swing;
            }
        }

        this.bellBody.xRot = xRot;
        this.bellBody.zRot = zRot;

        // Select texture based on material — fall back to vanilla if per-material texture doesn't exist yet
        ResourceLocation texture = TEXTURES.getOrDefault(bellEntity.getMaterial(), FALLBACK_TEXTURE);
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entitySolid(texture));
        this.bellBody.render(poseStack, vertexConsumer, packedLight, packedOverlay);
    }
}
