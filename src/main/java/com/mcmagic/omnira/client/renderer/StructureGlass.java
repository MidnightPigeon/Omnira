package com.mcmagic.omnira.client.renderer;

import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import it.unimi.dsi.fastutil.ints.IntArrays;

/** Moving structures use local block keys, independent of the camera and chunk iteration order. */
final class StructureGlass {
    private ByteBufferBuilder memory;
    private BufferBuilder builder;
    private long[] blocks=new long[256];
    private int vertices;

    boolean pending(){return builder!=null;}
    MultiBufferSource at(BlockPos pos,MultiBufferSource fallback){
        long key=pos.asLong();
        return type->{
            var texture=CrystalGlassLayer.atlasTexture(type);
            if(type!=CrystalGlassLayer.ATLAS && type!=CrystalGlassLayer.COLOR && texture==null)
                return fallback.getBuffer(type);
            if(memory==null)memory=new ByteBufferBuilder(65536);
            if(builder==null)builder=new BufferBuilder(memory,VertexFormat.Mode.QUADS,DefaultVertexFormat.NEW_ENTITY);
            var atlas=Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
            var sink=new Surface(key);
            return type==CrystalGlassLayer.COLOR
                    ?GlassVertexAdapter.unlit(sink,atlas.apply(ResourceLocation.parse("omnira:entity/solid_white")))
                    :GlassVertexAdapter.textured(sink,texture==null?null:atlas.apply(texture),type==CrystalGlassLayer.ATLAS);
        };
    }
    private final class Surface implements VertexConsumer {
        private final long key;
        Surface(long key){this.key=key;}
        public VertexConsumer addVertex(float x,float y,float z){
            int quad=vertices++/4;
            if(quad>=blocks.length)blocks=java.util.Arrays.copyOf(blocks,blocks.length*2);
            blocks[quad]=key;
            builder.addVertex(x,y,z);return this;
        }
        public VertexConsumer setColor(int r,int g,int b,int a){builder.setColor(r,g,b,a);return this;}
        public VertexConsumer setUv(float u,float v){builder.setUv(u,v);return this;}
        public VertexConsumer setUv1(int u,int v){builder.setUv1(u,v);return this;}
        public VertexConsumer setUv2(int u,int v){builder.setUv2(u,v);return this;}
        public VertexConsumer setNormal(float x,float y,float z){builder.setNormal(x,y,z);return this;}
    }
    void flush(){
        if(builder==null)return;
        var mesh=builder.build();builder=null;vertices=0;
        if(mesh==null)return;
        var data=mesh.vertexBuffer();
        int stride=DefaultVertexFormat.NEW_ENTITY.getVertexSize()*4;
        // More opaque faces first. Equal alpha uses a stable plot-space key and model order.
        mesh.sortQuads(memory,centers->{
            int[] order=new int[centers.length];
            for(int i=0;i<order.length;i++)order[i]=i;
            IntArrays.mergeSort(order,(i,k)->{
                int alpha=Byte.toUnsignedInt(data.get(k*stride+15))-Byte.toUnsignedInt(data.get(i*stride+15));
                return alpha!=0?alpha:Long.compare(blocks[i],blocks[k]);
            });
            return order;
        });
        WorldGlassShader.layer().draw(mesh);
    }
    void reset(){
        builder=null;vertices=0;
        if(memory!=null){memory.close();memory=null;}
    }
}
