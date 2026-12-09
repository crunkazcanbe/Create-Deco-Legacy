package com.github.talrey.createdeco.legacy.client;

import com.github.talrey.createdeco.legacy.block.CTProp;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.commons.lang3.tuple.Pair;

import javax.annotation.Nullable;
import javax.vecmath.Matrix4f;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Create-style connected textures for a baked model: every quad drawn with a CT base sprite is re-pointed at a tile of
 * the matching "_connected" sheet. The tile comes from Create's own maths (AllCTTypes VERTICAL / OMNIDIRECTIONAL /
 * RECTANGLE); "up" and "right" are read from the quad's own UV layout, so rotated models connect the way they look.
 */
@SideOnly(Side.CLIENT)
public final class CTModel implements IBakedModel {
    public enum Type { VERTICAL(2), OMNIDIRECTIONAL(8), RECTANGLE(4); final int sheet; Type(int s) { this.sheet = s; } }

    public static final class Def {
        final TextureAtlasSprite conn; final Type type; final boolean sidesOnly;
        /** RECTANGLE only: Create's "_large" vault sheet (has the middle tiles a 3-wide container needs), else null */
        final TextureAtlasSprite large; final boolean front;
        public Def(TextureAtlasSprite conn, Type type, boolean sidesOnly) { this(conn, type, sidesOnly, null, false); }
        public Def(TextureAtlasSprite conn, Type type, boolean sidesOnly, TextureAtlasSprite large, boolean front) {
            this.conn = conn; this.type = type; this.sidesOnly = sidesOnly; this.large = large; this.front = front;
        }
    }

    private final IBakedModel inner;
    private final Map<TextureAtlasSprite, Def> defs;
    /** per quad: its texture right / up directions (null = no usable UV layout) */
    private final Map<BakedQuad, EnumFacing[]> frames = new ConcurrentHashMap<>();
    /** per quad: the re-textured quad for each tile index */
    private final Map<BakedQuad, BakedQuad[]> tiles = new ConcurrentHashMap<>();

    public CTModel(IBakedModel inner, Map<TextureAtlasSprite, Def> defs) { this.inner = inner; this.defs = defs; }

    @Override
    public List<BakedQuad> getQuads(@Nullable IBlockState state, @Nullable EnumFacing side, long rand) {
        List<BakedQuad> base = this.inner.getQuads(state, side, rand);
        if (!(state instanceof IExtendedBlockState)) return base;
        CTProp ctx = ((IExtendedBlockState) state).getValue(CTProp.CTX);
        if (ctx == null || ctx.world == null) return base;
        List<BakedQuad> out = null;
        for (int i = 0; i < base.size(); i++) {
            BakedQuad q = base.get(i);
            Def d = this.defs.get(q.getSprite());
            // catwalks (Create Deco CatwalkCTBehaviour): only the floor's top/bottom faces connect
            boolean skip = d == null || (d.sidesOnly && q.getFace().getAxis() == axisOf(state))
                    || (d.type == Type.OMNIDIRECTIONAL && q.getFace().getAxis() != EnumFacing.Axis.Y);
            BakedQuad r = skip ? q : this.connect(q, d, ctx, state);
            if (r != q && out == null) { out = new ArrayList<>(base.size()); out.addAll(base.subList(0, i)); }
            if (out != null) out.add(r);
        }
        return out == null ? base : out;
    }

    private BakedQuad connect(BakedQuad q, Def d, CTProp ctx, IBlockState state) {
        EnumFacing[] fr = this.frames.computeIfAbsent(q, CTModel::frame);
        if (fr.length == 0) return q;
        EnumFacing right = fr[0], up = fr[1];
        IBlockAccess w = ctx.world;
        BlockPos p = ctx.pos;
        boolean u = same(w, p.offset(up), state), dn = same(w, p.offset(up.getOpposite()), state),
                l = same(w, p.offset(right.getOpposite()), state), r = same(w, p.offset(right), state);
        int idx;
        switch (d.type) {
            case VERTICAL: idx = (u ? 1 : 0) + (dn ? 2 : 0); break;
            case RECTANGLE: {
                int x = l && r ? 2 : l ? 3 : r ? 1 : 0;
                int y = u && dn ? 1 : u ? 2 : dn ? 0 : 3;
                idx = x + y * 4;
                break;
            }
            default: {
                boolean tl = same(w, p.offset(up).offset(right.getOpposite()), state), tr = same(w, p.offset(up).offset(right), state),
                        bl = same(w, p.offset(up.getOpposite()).offset(right.getOpposite()), state), br = same(w, p.offset(up.getOpposite()).offset(right), state);
                idx = omni(u, dn, l, r, tl, tr, bl, br);
            }
        }
        int n = d.type.sheet;
        if (idx < 0 || idx >= n * n) return q;
        BakedQuad[] cache = this.tiles.computeIfAbsent(q, k -> new BakedQuad[n * n]);
        BakedQuad c = cache[idx];
        if (c == null) {
            // medium sheet has no middle column (2-wide vaults); a middle tile (or a 3-high front) = 3 wide -> large sheet
            boolean big = d.large != null && (idx % n == 2 || (d.front && idx / n == 1));
            cache[idx] = c = retex(q, big ? d.large : d.conn, idx % n, idx / n, n);
        }
        return c;
    }

    /** Create's AllCTTypes.OMNIDIRECTIONAL.getTextureIndex */
    static int omni(boolean up, boolean down, boolean left, boolean right, boolean topLeft, boolean topRight, boolean bottomLeft, boolean bottomRight) {
        int tileX = 0, tileY = 0;
        int borders = (!up ? 1 : 0) + (!down ? 1 : 0) + (!left ? 1 : 0) + (!right ? 1 : 0);
        if (up) tileX++;
        if (down) tileX += 2;
        if (left) tileY++;
        if (right) tileY += 2;
        if (borders == 0) {
            if (topRight) tileX++;
            if (topLeft) tileX += 2;
            if (bottomRight) tileY += 2;
            if (bottomLeft) tileY++;
        }
        if (borders == 1) {
            if (!right && (topLeft || bottomLeft)) { tileY = 4; tileX = -1 + (bottomLeft ? 1 : 0) + (topLeft ? 1 : 0) * 2; }
            if (!left && (topRight || bottomRight)) { tileY = 5; tileX = -1 + (bottomRight ? 1 : 0) + (topRight ? 1 : 0) * 2; }
            if (!down && (topLeft || topRight)) { tileY = 6; tileX = -1 + (topLeft ? 1 : 0) + (topRight ? 1 : 0) * 2; }
            if (!up && (bottomLeft || bottomRight)) { tileY = 7; tileX = -1 + (bottomLeft ? 1 : 0) + (bottomRight ? 1 : 0) * 2; }
        }
        if (borders == 2) {
            if ((up && left && topLeft) || (down && left && bottomLeft) || (up && right && topRight) || (down && right && bottomRight)) tileX += 3;
        }
        return tileX + 8 * tileY;
    }

    /** pillar axis (sheet metal) or Y (windows): the faces along it are the ends, which never connect */
    static EnumFacing.Axis axisOf(IBlockState s) {
        for (IProperty<?> prop : s.getPropertyKeys())
            if ("axis".equals(prop.getName()) && s.getValue(prop) instanceof EnumFacing.Axis) return (EnumFacing.Axis) s.getValue(prop);
        return EnumFacing.Axis.Y;
    }

    static boolean same(IBlockAccess w, BlockPos p, IBlockState me) {
        IBlockState o = w.getBlockState(p);
        if (o.getBlock() != me.getBlock()) return false;
        for (IProperty<?> prop : me.getPropertyKeys())
            if ("axis".equals(prop.getName()) && !o.getValue(prop).equals(me.getValue(prop))) return false;
        return true;
    }

    /** world directions in which this quad's texture goes right (+u) and up (-v) */
    static EnumFacing[] frame(BakedQuad q) {
        VertexFormat f = q.getFormat();
        int stride = f.getIntegerSize(), uv = f.getUvOffsetById(0) / 4;
        int[] v = q.getVertexData();
        float[][] pos = new float[4][3];
        float[][] t = new float[4][2];
        for (int i = 0; i < 4; i++) {
            for (int k = 0; k < 3; k++) pos[i][k] = Float.intBitsToFloat(v[i * stride + k]);
            t[i][0] = Float.intBitsToFloat(v[i * stride + uv]);
            t[i][1] = Float.intBitsToFloat(v[i * stride + uv + 1]);
        }
        for (int j : new int[]{3, 2}) {
            float[] a = sub(pos[1], pos[0]), b = sub(pos[j], pos[0]);
            float du1 = t[1][0] - t[0][0], dv1 = t[1][1] - t[0][1], du2 = t[j][0] - t[0][0], dv2 = t[j][1] - t[0][1];
            float det = du1 * dv2 - du2 * dv1;
            if (Math.abs(det) < 1e-9F) continue;
            float[] r = new float[3], vv = new float[3];
            for (int k = 0; k < 3; k++) {
                r[k] = (dv2 * a[k] - dv1 * b[k]) / det;
                vv[k] = (-du2 * a[k] + du1 * b[k]) / det;
            }
            EnumFacing right = EnumFacing.getFacingFromVector(r[0], r[1], r[2]);
            EnumFacing up = EnumFacing.getFacingFromVector(-vv[0], -vv[1], -vv[2]);
            if (right.getAxis() == up.getAxis()) continue;
            return new EnumFacing[]{right, up};
        }
        return new EnumFacing[0];
    }

    static float[] sub(float[] a, float[] b) { return new float[]{a[0] - b[0], a[1] - b[1], a[2] - b[2]}; }

    static BakedQuad retex(BakedQuad q, TextureAtlasSprite conn, int tx, int ty, int n) {
        TextureAtlasSprite base = q.getSprite();
        VertexFormat f = q.getFormat();
        int stride = f.getIntegerSize(), uv = f.getUvOffsetById(0) / 4;
        int[] v = q.getVertexData().clone();
        float bu = base.getMaxU() - base.getMinU(), bv = base.getMaxV() - base.getMinV();
        for (int i = 0; i < 4; i++) {
            float u = Float.intBitsToFloat(v[i * stride + uv]), w = Float.intBitsToFloat(v[i * stride + uv + 1]);
            float nu = clamp((u - base.getMinU()) / bu), nv = clamp((w - base.getMinV()) / bv);
            v[i * stride + uv] = Float.floatToRawIntBits(conn.getInterpolatedU((tx + nu) * 16.0 / n));
            v[i * stride + uv + 1] = Float.floatToRawIntBits(conn.getInterpolatedV((ty + nv) * 16.0 / n));
        }
        return new BakedQuad(v, q.getTintIndex(), q.getFace(), conn, q.shouldApplyDiffuseLighting(), f);
    }

    static float clamp(float x) { return x < 0 ? 0 : x > 1 ? 1 : x; }

    @Override public boolean isAmbientOcclusion() { return this.inner.isAmbientOcclusion(); }
    @Override public boolean isAmbientOcclusion(IBlockState state) { return this.inner.isAmbientOcclusion(state); }
    @Override public boolean isGui3d() { return this.inner.isGui3d(); }
    @Override public boolean isBuiltInRenderer() { return this.inner.isBuiltInRenderer(); }
    @Override public TextureAtlasSprite getParticleTexture() { return this.inner.getParticleTexture(); }
    @Override public ItemCameraTransforms getItemCameraTransforms() { return this.inner.getItemCameraTransforms(); }
    @Override public ItemOverrideList getOverrides() { return this.inner.getOverrides(); }

    @Override
    public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType type) { return this.inner.handlePerspective(type); }
}
