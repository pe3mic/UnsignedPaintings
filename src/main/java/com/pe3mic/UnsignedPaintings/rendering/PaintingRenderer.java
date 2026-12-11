package com.pe3mic.UnsignedPaintings.rendering;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.pe3mic.UnsignedPaintings.UnsignedPaintingsClient;
import com.pe3mic.UnsignedPaintings.access.SignBlockEntityAccessor;
import com.pe3mic.UnsignedPaintings.access.SignBlockEntityRenderStateAccessor;
import com.pe3mic.UnsignedPaintings.util.ImageManager;
import net.minecraft.client.model.object.banner.BannerFlagModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import org.joml.Vector3f;

public class PaintingRenderer {
    public PaintingRenderer() {}

    /*
    private record TranslucentRenderData(MatrixStack.Entry matrixEntry, PaintingInfo info, int light) {}

    private static final List<TranslucentRenderData> translucentQueue = new ArrayList<>();

    public void renderTranslucentQueue(VertexConsumerProvider vertexConsumers) {
        for (TranslucentRenderData data : translucentQueue) {
            renderTranslucentPaintingImmediately(vertexConsumers, data);
        }
        translucentQueue.clear();
    }

    private static void queueTranslucentRender(MatrixStack.Entry capturedEntry, PaintingInfo info, int light) {
        translucentQueue.add(new TranslucentRenderData(capturedEntry, info, light));
    }

    private void renderTranslucentPaintingImmediately(VertexConsumerProvider consumers, TranslucentRenderData data) {
        Identifier image = data.info.getImageIdentifier();
        if (!ImageManager.hasImage(image)) return;

        renderPaintingImmediately(data.matrixEntry, consumers, data.info, data.light, RenderLayer.getEntityTranslucent(image));
    }

    private void renderPaintingImmediately(MatrixStack.Entry matrix, VertexConsumerProvider consumers, PaintingInfo info, int light, RenderLayer renderLayer) {
        renderImage(matrix, consumers.getBuffer(renderLayer), info, light);

        if (info.getBackType() != BackType.Type.NONE) {
            Sprite sprite = info.getBackSprite();
            renderBack(matrix, sprite.getTextureSpecificVertexConsumer(consumers.getBuffer(RenderLayer.getEntityCutout(sprite.getAtlasId()))), sprite, info, light);
        }
    }
    */

    public boolean renderSignPaintings(SignRenderState renderState, PoseStack matrices, SubmitNodeCollector queue) {
        if (!UnsignedPaintingsClient.renderSigns) return false;

        SignBlockEntityRenderStateAccessor accessor = (SignBlockEntityRenderStateAccessor)renderState;
        boolean success = false;
        success |= renderSignPaintingInfo(accessor.unsignedPaintings$getFrontInfo(), accessor, queue, matrices, renderState, renderState.frontText);
        success |= renderSignPaintingInfo(accessor.unsignedPaintings$getBackInfo(), accessor, queue, matrices, renderState, renderState.backText);

        return success;
    }

    private boolean renderSignPaintingInfo(PaintingInfo info, SignBlockEntityRenderStateAccessor accessor, SubmitNodeCollector queue, PoseStack matrices, SignRenderState state, SignText text) {
        if (info != null && info.isReady()) {
            return renderOrQueuePainting(matrices, accessor.unsignedPaintings$getRotation(), queue, info, text != null && text.hasGlowingText() ? -1 : state.lightCoords);
        }
        return false;
    }

    public void modifySignRenderState(SignBlockEntity signBlockEntity, SignRenderState signBlockEntityRenderState) {
        SignBlockEntityAccessor accessor = (SignBlockEntityAccessor)signBlockEntity;
        accessor.unsignedPaintings$reloadIfNeeded();

        SignBlockEntityRenderStateAccessor state = (SignBlockEntityRenderStateAccessor)signBlockEntityRenderState;
        state.unsignedPaintings$setFrontInfo(accessor.unsignedPaintings$getFrontPaintingInfo());
        state.unsignedPaintings$setBackInfo(accessor.unsignedPaintings$getBackPaintingInfo());

        if (signBlockEntity.getBlockState().getBlock() instanceof SignBlock sign) {
            state.unsignedPaintings$setRotation(sign.getYRotationDegrees(signBlockEntity.getBlockState()));
        }
    }

    public boolean renderWithReducedCulling(SignBlockEntityAccessor accessor) {
        if (UnsignedPaintingsClient.reduceCulling) {
            if (!UnsignedPaintingsClient.renderSigns) return false;
            PaintingInfo paintingInfo = accessor.unsignedPaintings$getFrontPaintingInfo();
            if (paintingInfo != null && paintingInfo.isReady()) return true;
            paintingInfo = accessor.unsignedPaintings$getBackPaintingInfo();
            return paintingInfo != null && paintingInfo.isReady();
        }
        return false;
    }

    public boolean renderOrQueuePainting(PoseStack matrices, float rotation, SubmitNodeCollector queue, PaintingInfo info, int light) {
        Identifier image = info.getImageIdentifier();
        if (!ImageManager.hasImage(image)) return false;

        matrices.pushPose();
        matrices.translate(0.5f, 0.5f, 0.5f);
        matrices.rotate(Axis.YP.rotationDegrees(-rotation));
        matrices.translate(info.offsetVec.x, info.offsetVec.y, info.offsetVec.z);
        matrices.rotate(Axis.YP.rotationDegrees(info.rotationVec.y + (info.isFront ? 0 : 180)));
        matrices.rotate(Axis.ZP.rotationDegrees(info.rotationVec.z));
        matrices.rotate(Axis.XP.rotationDegrees(info.rotationVec.x));
        matrices.translate(0.0f, 0.0f, -0.5f);

        if (info.hasTranslucency()) {
            // TODO: this
            // queueing seems to cause more problems than it solves (i think its currently not correctly happening after everything)
            //queueTranslucentRender(matrices.peek().copy(), info, light);
            renderPainting(matrices, queue, info, light, RenderTypes.entityTranslucentCull(info.getImageIdentifier()));
        } else {
            renderPainting(matrices, queue, info, light, RenderTypes.entityCutoutCull(info.getImageIdentifier()));
        }
        matrices.popPose();
        return true;
    }

    private void renderPainting(PoseStack matrices, SubmitNodeCollector queue, PaintingInfo info, int light, RenderType renderLayer) {
        queue.submitCustomGeometry(matrices, renderLayer, (matrix, vertexConsumer) -> renderImage(matrix, vertexConsumer, info, light));

        if (info.getBackType() != BackType.Type.NONE) {
            TextureAtlasSprite sprite = info.getBackSprite();
            ShapedBack shape = info.getShapedBack();
            if (shape == null) {
                queue.submitCustomGeometry(matrices, RenderTypes.entityCutoutCull(sprite.atlasLocation()), (matrix, vertexConsumer) -> renderBack(matrix, sprite.wrap(vertexConsumer), info, light));
            } else {
                queue.submitCustomGeometry(matrices, RenderTypes.entityCutoutCull(sprite.atlasLocation()), (matrix, vertexConsumer) -> renderShapedBack(matrix, sprite.wrap(vertexConsumer), info.cuboid, shape, light));
            }
        }
    }

    private void renderImage(PoseStack.Pose matrix, VertexConsumer vertexConsumer, PaintingInfo info, int light) {
        info.cuboid.renderFace(matrix, vertexConsumer, new Vector3f(0, 0, 1), false, light);
    }

    private void renderBack(PoseStack.Pose matrix, VertexConsumer vertexConsumer, PaintingInfo info, int light) {
        info.cuboid.renderFace(matrix, vertexConsumer, new Vector3f(0,  0,  -1), true, light);

        info.cuboid.renderFace(matrix, vertexConsumer, new Vector3f(1,  0,  0),  true, light);
        info.cuboid.renderFace(matrix, vertexConsumer, new Vector3f(-1, 0,  0),  true, light);

        info.cuboid.renderFace(matrix, vertexConsumer, new Vector3f(0,  1,  0),  true, light);
        info.cuboid.renderFace(matrix, vertexConsumer, new Vector3f(0,  -1, 0),  true, light);
    }

    private void renderShapedBack(PoseStack.Pose matrix, VertexConsumer consumer, Cuboid cuboid, ShapedBack shape, int light) {
        float cellX = cuboid.sizeX() / shape.width();
        float cellY = cuboid.sizeY() / shape.height();
        float left = cuboid.minX();
        float top = cuboid.minY() + cuboid.sizeY();
        float back = cuboid.backZ();
        float front = cuboid.frontZ();

        boolean fullBright = light == -1;
        int packedLight = fullBright ? 15728640 : light;

        for (ShapedBack.Rect rect : shape.rects()) {
            float x0 = left + rect.x0() * cellX;
            float x1 = left + rect.x1() * cellX;
            float y0 = top - rect.y1() * cellY;
            float y1 = top - rect.y0() * cellY;
            Vector3f normal = fullBright ? new Vector3f(0, 1, 0) : new Vector3f(0, 0, -1);
            tiledQuad(matrix, consumer, normal, packedLight, Plane.XY_BACK, x0, y0, x1, y1, back, -x1, y0, -x0, y1);
        }

        for (ShapedBack.Edge edge : shape.edges()) {
            switch (edge.side()) {
                case POS_Y, NEG_Y -> {
                    float y = top - edge.line() * cellY;
                    float x0 = left + edge.start() * cellX;
                    float x1 = left + edge.end() * cellX;
                    boolean up = edge.side() == ShapedBack.Side.POS_Y;
                    Vector3f normal = fullBright ? new Vector3f(0, 1, 0) : new Vector3f(0, up ? 1 : -1, 0);
                    tiledQuad(matrix, consumer, normal, packedLight, up ? Plane.XZ_UP : Plane.XZ_DOWN, x0, back, x1, front, y, x0, back, x1, front);
                }
                case POS_X, NEG_X -> {
                    float x = left + edge.line() * cellX;
                    float y0 = top - edge.end() * cellY;
                    float y1 = top - edge.start() * cellY;
                    boolean right = edge.side() == ShapedBack.Side.POS_X;
                    Vector3f normal = fullBright ? new Vector3f(0, 1, 0) : new Vector3f(right ? 1 : -1, 0, 0);
                    tiledQuad(matrix, consumer, normal, packedLight, right ? Plane.ZY_RIGHT : Plane.ZY_LEFT, back, y0, front, y1, x, back, y0, front, y1);
                }
            }
        }
    }

    private enum Plane { XY_BACK, XZ_UP, XZ_DOWN, ZY_RIGHT, ZY_LEFT }

    private void tiledQuad(PoseStack.Pose matrix, VertexConsumer consumer, Vector3f normal, int light, Plane plane,
                           float a0, float b0, float a1, float b1, float fixed,
                           float u0, float v0, float u1, float v1) {
        float uSpan = u1 - u0;
        float vSpan = v1 - v0;
        float aSpan = a1 - a0;
        float bSpan = b1 - b0;
        for (float af = (float) Math.floor(a0); af < a1; af += 1f) {
            float as = Math.max(a0, af);
            float ae = Math.min(a1, af + 1f);
            for (float bf = (float) Math.floor(b0); bf < b1; bf += 1f) {
                float bs = Math.max(b0, bf);
                float be = Math.min(b1, bf + 1f);
                float cu0 = u0 + (as - a0) / aSpan * uSpan;
                float cu1 = u0 + (ae - a0) / aSpan * uSpan;
                float cv0 = v0 + (bs - b0) / bSpan * vSpan;
                float cv1 = v0 + (be - b0) / bSpan * vSpan;
                float ucMin = cu0 - (float) Math.floor(cu0);
                float vcMin = cv0 - (float) Math.floor(cv0);
                float ucMax = ucMin + (cu1 - cu0);
                float vcMax = vcMin + (cv1 - cv0);
                emitPlaneQuad(matrix, consumer, normal, light, plane, as, bs, ae, be, fixed, ucMin, vcMin, ucMax, vcMax);
            }
        }
    }

    private void emitPlaneQuad(PoseStack.Pose matrix, VertexConsumer consumer, Vector3f normal, int light, Plane plane,
                               float a0, float b0, float a1, float b1, float fixed,
                               float uMin, float vMin, float uMax, float vMax) {
        switch (plane) {
            case XY_BACK -> {
                vertex(matrix, consumer, a1, b0, fixed, uMin, 1 - vMin, normal, light);
                vertex(matrix, consumer, a0, b0, fixed, uMax, 1 - vMin, normal, light);
                vertex(matrix, consumer, a0, b1, fixed, uMax, 1 - vMax, normal, light);
                vertex(matrix, consumer, a1, b1, fixed, uMin, 1 - vMax, normal, light);
            }
            case XZ_UP -> {
                vertex(matrix, consumer, a0, fixed, b0, uMin, 1 - vMin, normal, light);
                vertex(matrix, consumer, a0, fixed, b1, uMin, 1 - vMax, normal, light);
                vertex(matrix, consumer, a1, fixed, b1, uMax, 1 - vMax, normal, light);
                vertex(matrix, consumer, a1, fixed, b0, uMax, 1 - vMin, normal, light);
            }
            case XZ_DOWN -> {
                vertex(matrix, consumer, a1, fixed, b0, uMax, 1 - vMin, normal, light);
                vertex(matrix, consumer, a1, fixed, b1, uMax, 1 - vMax, normal, light);
                vertex(matrix, consumer, a0, fixed, b1, uMin, 1 - vMax, normal, light);
                vertex(matrix, consumer, a0, fixed, b0, uMin, 1 - vMin, normal, light);
            }
            case ZY_RIGHT -> {
                vertex(matrix, consumer, fixed, b0, a1, uMax, 1 - vMin, normal, light);
                vertex(matrix, consumer, fixed, b0, a0, uMin, 1 - vMin, normal, light);
                vertex(matrix, consumer, fixed, b1, a0, uMin, 1 - vMax, normal, light);
                vertex(matrix, consumer, fixed, b1, a1, uMax, 1 - vMax, normal, light);
            }
            case ZY_LEFT -> {
                vertex(matrix, consumer, fixed, b0, a0, uMin, 1 - vMin, normal, light);
                vertex(matrix, consumer, fixed, b0, a1, uMax, 1 - vMin, normal, light);
                vertex(matrix, consumer, fixed, b1, a1, uMax, 1 - vMax, normal, light);
                vertex(matrix, consumer, fixed, b1, a0, uMin, 1 - vMax, normal, light);
            }
        }
    }

    private void vertex(PoseStack.Pose matrix, VertexConsumer consumer, float x, float y, float z, float u, float v, Vector3f normal, int light) {
        consumer.addVertex(matrix.pose(), x, y, z).setColor(255, 255, 255, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(matrix, normal.x, normal.y, normal.z);
    }

    public void renderImageOverlay(PoseStack matrices, SubmitNodeCollector queue, OverlayInfo info, int light, BannerFlagModel flagBlockModel, float pitch) {
        matrices.pushPose();
        flagBlockModel.setupAnim(pitch);
        flagBlockModel.root().getChild("flag").translateAndRotate(matrices);
        //these numbers are entirely trial and error, I have no idea how to derive them
        matrices.scale(1.5f, -1.5f, 1f);
        matrices.translate(0, 0, -0.2f);
        renderOverlay(matrices, queue, info, light);
        matrices.popPose();
    }

    public void renderItemOverlay(PoseStack matrices, SubmitNodeCollector queue, OverlayInfo info, int light) {
        matrices.pushPose();
        //these are also trial and error
        matrices.scale(0.75f, -0.75f, -1f);
        matrices.translate(0F, 0.833f, 0.065f);
        renderOverlay(matrices, queue, info, light);
        matrices.popPose();
    }

    public void renderOverlay(PoseStack matrices, SubmitNodeCollector queue, OverlayInfo info, int light) {
        Identifier image = info.getImageIdentifier();
        if (!ImageManager.hasImage(image)) return;

        RenderType layer = info.hasTranslucency() ? RenderTypes.entityTranslucent(image) : RenderTypes.entityCutout(image);
        queue.submitCustomGeometry(matrices, layer, (matrix, vertexConsumer) -> info.cuboid.renderFace(matrix, vertexConsumer, new Vector3f(0, 0, 1), false, light));
    }
}