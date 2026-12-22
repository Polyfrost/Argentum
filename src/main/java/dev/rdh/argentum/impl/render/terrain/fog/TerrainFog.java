package dev.rdh.argentum.impl.render.terrain.fog;

import org.embeddedt.embeddium.impl.gl.shader.ShaderBindingContext;
import org.embeddedt.embeddium.impl.render.chunk.fog.FogService;
import org.embeddedt.embeddium.impl.render.chunk.shader.ChunkFogMode;
import org.embeddedt.embeddium.impl.render.chunk.shader.ChunkShaderComponent;
import org.embeddedt.embeddium.impl.render.chunk.shader.ChunkShaderEnvironment;

import java.util.Arrays;
import java.util.Collection;

/**
 * Terrain fog that uploads its uniforms only when a value changed. A component belongs to one linked program,
 * and a program keeps its uniforms while it is unbound.
 */
public record TerrainFog(ChunkFogMode mode) implements ChunkShaderComponent.Factory<ChunkShaderComponent> {
    @Override
    public ChunkShaderComponent create(ShaderBindingContext context, ChunkShaderEnvironment environment) {
        ChunkShaderComponent uniforms = this.mode.create(context, environment);
        FogService fog = environment.fogService();
        return new ChunkShaderComponent() {
            private float[] uploaded;

            @Override
            public void setup() {
                float[] color = fog.getFogColor();
                float[] values = {color[0], color[1], color[2], color[3], fog.getFogStart(), fog.getFogEnd(), fog.getFogDensity(),
                        fog.getFogShapeIndex(), fog.getSkyFogEdgeStart(), fog.getSkyFogEdgeEnd()};
                if (Arrays.equals(values, this.uploaded)) return;
                uniforms.setup();
                this.uploaded = values;
            }
        };
    }

    @Override
    public Collection<String> getDefines() {
        return this.mode.getDefines();
    }
}
