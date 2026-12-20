package velrondevs.mocreaturesrevived.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;
import net.neoforged.fml.ModList;
import velrondevs.mocreaturesrevived.compat.forgerust.ForgeRustCompat;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

/**
 * Equivalente al antiguo ModelRenderer de 1.12.2 montado sobre {@link ModelPart} y {@link ModelPart.Cube}.
 * El tamaño de textura se copia del modelo al construir la pieza y el espejado se aplica al añadir cada caja,
 * igual que en el original.
 */
public class MoCModelPart {

    private static final boolean FORGERUST = ModList.get().isLoaded("forgerust");

    public float rotationPointX;
    public float rotationPointY;
    public float rotationPointZ;
    public float rotateAngleX;
    public float rotateAngleY;
    public float rotateAngleZ;
    public boolean mirror;
    public boolean showModel = true;
    public boolean isHidden;

    private final MoCModel<?> model;
    private final int textureOffsetX;
    private final int textureOffsetY;
    private float textureWidth;
    private float textureHeight;
    private final List<ModelPart.Cube> cubes = new ArrayList<>();
    /** Se crea en el primer dibujo, con las cajas ya puestas. */
    private ModelPart part;
    private final List<MoCModelPart> childModels = new ArrayList<>();

    public MoCModelPart(MoCModel<?> model) {
        this(model, 0, 0);
    }

    public MoCModelPart(MoCModel<?> model, int textureOffsetX, int textureOffsetY) {
        this.model = model;
        this.textureOffsetX = textureOffsetX;
        this.textureOffsetY = textureOffsetY;
        this.textureWidth = model.textureWidth;
        this.textureHeight = model.textureHeight;
    }

    public MoCModelPart setTextureSize(int width, int height) {
        this.textureWidth = width;
        this.textureHeight = height;
        return this;
    }

    public MoCModelPart addBox(float offX, float offY, float offZ, int width, int height, int depth) {
        return addBox(offX, offY, offZ, width, height, depth, 0.0F);
    }

    public MoCModelPart addBox(float offX, float offY, float offZ, int width, int height, int depth, float scaleFactor) {
        this.cubes.add(new ModelPart.Cube(this.textureOffsetX, this.textureOffsetY, offX, offY, offZ, width, height, depth,
                scaleFactor, scaleFactor, scaleFactor, this.mirror, this.textureWidth, this.textureHeight, EnumSet.allOf(Direction.class)));
        this.part = null;
        return this;
    }

    public void setRotationPoint(float x, float y, float z) {
        this.rotationPointX = x;
        this.rotationPointY = y;
        this.rotationPointZ = z;
    }

    public void addChild(MoCModelPart child) {
        this.childModels.add(child);
    }

    /** Dibuja la pieza y sus hijas usando el contexto de dibujo actual del modelo. */
    public void render(float scale) {
        if (!this.isHidden && this.showModel) {
            this.model.renderPart(this, scale);
        }
    }

    void draw(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        if (this.part == null) {
            this.part = FORGERUST ? ForgeRustCompat.createPart(this.cubes) : new ModelPart(this.cubes, Map.of());
        }
        this.part.x = this.rotationPointX;
        this.part.y = this.rotationPointY;
        this.part.z = this.rotationPointZ;
        this.part.xRot = this.rotateAngleX;
        this.part.yRot = this.rotateAngleY;
        this.part.zRot = this.rotateAngleZ;
        this.part.render(poseStack, buffer, packedLight, packedOverlay, color);
        if (!this.childModels.isEmpty()) {
            poseStack.pushPose();
            this.part.translateAndRotate(poseStack);
            for (MoCModelPart child : this.childModels) {
                if (!child.isHidden && child.showModel) {
                    child.draw(poseStack, buffer, packedLight, packedOverlay, color);
                }
            }
            poseStack.popPose();
        }
    }
}
