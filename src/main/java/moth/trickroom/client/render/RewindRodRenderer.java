package moth.trickroom.client.render;

import moth.trickroom.entity.RewindRodEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class RewindRodRenderer extends EntityRenderer<RewindRodEntity, EntityRenderState> {
    private static final Identifier TEXTURE = Identifier.of("trickroom", "textures/entity/singing_rod.png");

    private final ModelPart model;

    public RewindRodRenderer(EntityRendererFactory.Context context) {
        super(context);
        ModelData data = new ModelData();
        data.getRoot().addChild(
                "group",
                ModelPartBuilder.create()
                        .uv(8, 16).cuboid(-2, -62, -2, 4, 2, 4)
                        .uv(0, 1).cuboid(-1, -60, -1, 2, 60, 2)
                        .uv(8, 22).cuboid(-2, 0, -2, 4, 2, 4),
                ModelTransform.origin(0, 22, 0));
        this.model = TexturedModelData.of(data, 64, 64).createModel();
        this.shadowRadius = 0.15F;
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    public void render(EntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState camera) {
        matrices.push();
        matrices.translate(0, 1.5, 0);
        matrices.scale(-1, -1, 1);
        queue.submitModelPart(
                this.model,
                matrices,
                RenderLayers.entityCutout(TEXTURE),
                state.light,
                OverlayTexture.DEFAULT_UV,
                null);
        matrices.pop();
        super.render(state, matrices, queue, camera);
    }
}
