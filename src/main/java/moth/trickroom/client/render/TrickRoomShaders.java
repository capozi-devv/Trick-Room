package moth.trickroom.client.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import moth.trickroom.TrickRoomMod;
import moth.trickroom.mixin.client.RenderLayerAccessor;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexFormats;

public final class TrickRoomShaders {
    private static final RenderLayer TRICK_ROOM = create("trick_room", false);
    private static final RenderLayer EXALTED_TRICK_ROOM = create("exalted_trick_room", true);

    private static RenderLayer create(String name, boolean exalted) {
        RenderPipeline.Builder pipeline = RenderPipeline.builder()
                .withLocation(TrickRoomMod.id("pipeline/" + name))
                .withVertexShader(TrickRoomMod.id("core/trick_room"))
                .withFragmentShader(TrickRoomMod.id("core/trick_room"))
                .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
                .withUniform("Projection", UniformType.UNIFORM_BUFFER)
                .withUniform("Globals", UniformType.UNIFORM_BUFFER)
                .withBlend(BlendFunction.TRANSLUCENT)
                .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                .withDepthWrite(false)
                .withCull(false)
                .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.QUADS);
        if (exalted) {
            pipeline.withShaderDefine("EXALTED");
        }
        return RenderLayerAccessor.trickroom$of(
                "trickroom_" + name,
                RenderSetup.builder(pipeline.build())
                        .translucent()
                        .expectedBufferSize(4096)
                        .build()
        );
    }

    private TrickRoomShaders() {
    }

    public static RenderLayer trickRoom(boolean exalted) {
        return exalted ? EXALTED_TRICK_ROOM : TRICK_ROOM;
    }

    public static void register() {
    }
}
