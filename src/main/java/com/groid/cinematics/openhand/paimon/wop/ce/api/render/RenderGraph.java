// Ported 1:1 from "Cosmic Entropy" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.ce.api.render;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class RenderGraph {
   public static final String SCENE = "cosmicentropy:scene";
   public static final String OUTPUT = "cosmicentropy:output";
   public final Map<String, RenderGraph.Resource> resources;
   public final Map<String, RenderGraph.Program> programs;
   public final Map<String, RenderGraph.Material> materials;
   public final List<RenderGraph.Pass> passes;
   public final Map<String, String> resourceOwners;
   public final Map<String, String> programOwners;
   public final Map<String, String> materialOwners;
   public final Map<String, String> passOwners;

   private static List<RenderGraph.Attribute> checkedAttributes(List<RenderGraph.Attribute> attributes, int stride) {
      attributes = List.copyOf(attributes);
      Set<Integer> locations = new HashSet();

      for(RenderGraph.Attribute a : attributes) {
         if (a.offset() + a.components() * a.type().bytes > stride || !locations.add(a.location())) {
            throw new IllegalArgumentException("Overrun/duplicate attribute");
         }
      }

      return attributes;
   }

   private RenderGraph(RenderGraph.Builder b, List<RenderGraph.Pass> sorted) {
      this.resources = Collections.unmodifiableMap(new LinkedHashMap(b.resources));
      this.programs = Collections.unmodifiableMap(new LinkedHashMap(b.programs));
      this.materials = Collections.unmodifiableMap(new LinkedHashMap(b.materials));
      this.passes = List.copyOf(sorted);
      this.resourceOwners = Collections.unmodifiableMap(new LinkedHashMap(b.resourceOwners));
      this.programOwners = Collections.unmodifiableMap(new LinkedHashMap(b.programOwners));
      this.materialOwners = Collections.unmodifiableMap(new LinkedHashMap(b.materialOwners));
      this.passOwners = Collections.unmodifiableMap(new LinkedHashMap(b.passOwners));
   }

   public String ownerOfPass(String id) {
      return (String)this.passOwners.get(id);
   }

   public String ownerOfProgram(String id) {
      return (String)this.programOwners.get(id);
   }

   public String ownerOfResource(String id) {
      return (String)this.resourceOwners.get(id);
   }

   public static String previous(String target) {
      id(target);
      return target + "@previous";
   }

   public static void id(String id) {
      if (id == null || !id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+") || id.contains("..")) {
         throw new IllegalArgumentException("Expected namespace:path: " + id);
      }
   }

   public static enum Access {
      READ,
      WRITE,
      READ_WRITE;

      public boolean reads() {
         return this != WRITE;
      }

      public boolean writes() {
         return this != READ;
      }

      // $FF: synthetic method
      private static RenderGraph.Access[] $values() {
         return new RenderGraph.Access[]{READ, WRITE, READ_WRITE};
      }
   }

   public static record Attribute(int location, int components, RenderGraph.AttributeType type, boolean normalized, boolean integer, int offset) {
      public Attribute(int location, int components, RenderGraph.AttributeType type, boolean normalized, boolean integer, int offset) {
         Objects.requireNonNull(type);
         if (location >= 0 && components >= 1 && components <= 4 && offset >= 0 && (!integer || !normalized && type != RenderGraph.AttributeType.FLOAT)) {
            this.location = location;
            this.components = components;
            this.type = type;
            this.normalized = normalized;
            this.integer = integer;
            this.offset = offset;
         } else {
            throw new IllegalArgumentException("Vertex attribute");
         }
      }
   }

   public static enum AttributeType {
      FLOAT(5126, 4),
      INT(5124, 4),
      UNSIGNED_INT(5125, 4),
      SHORT(5122, 2),
      UNSIGNED_SHORT(5123, 2),
      BYTE(5120, 1),
      UNSIGNED_BYTE(5121, 1);

      public final int gl;
      public final int bytes;

      private AttributeType(int gl, int bytes) {
         this.gl = gl;
         this.bytes = bytes;
      }

      // $FF: synthetic method
      private static RenderGraph.AttributeType[] $values() {
         return new RenderGraph.AttributeType[]{FLOAT, INT, UNSIGNED_INT, SHORT, UNSIGNED_SHORT, BYTE, UNSIGNED_BYTE};
      }
   }

   public static record Buffer(int bytes, byte[] initial) implements RenderGraph.Resource {
      public Buffer {
         if (bytes >= 1 && bytes <= 268435456) {
            initial = initial == null ? new byte[0] : (byte[])initial.clone();
            if (initial.length > bytes) {
               throw new IllegalArgumentException("Initial data exceeds buffer");
            }
         } else {
            throw new IllegalArgumentException("Buffer size: 1..256 MiB");
         }
      }

      public byte[] initial() {
         return (byte[])this.initial.clone();
      }
   }

   public static final class Builder {
      private final LinkedHashMap<String, RenderGraph.Resource> resources = new LinkedHashMap();
      private final LinkedHashMap<String, RenderGraph.Program> programs = new LinkedHashMap();
      private final LinkedHashMap<String, RenderGraph.Material> materials = new LinkedHashMap();
      private final LinkedHashMap<String, RenderGraph.Pass> passes = new LinkedHashMap();
      private final LinkedHashMap<String, String> resourceOwners = new LinkedHashMap();
      private final LinkedHashMap<String, String> programOwners = new LinkedHashMap();
      private final LinkedHashMap<String, String> materialOwners = new LinkedHashMap();
      private final LinkedHashMap<String, String> passOwners = new LinkedHashMap();
      private String owner;

      public RenderGraph.Builder owner(String id) {
         RenderGraph.id(id);
         this.owner = id;
         return this;
      }

      public RenderGraph.Builder clearOwner() {
         this.owner = null;
         return this;
      }

      public RenderGraph.Builder.Checkpoint checkpoint() {
         return new RenderGraph.Builder.Checkpoint(Set.copyOf(this.resources.keySet()), Set.copyOf(this.programs.keySet()), Set.copyOf(this.materials.keySet()), Set.copyOf(this.passes.keySet()));
      }

      public RenderGraph.Builder rollback(RenderGraph.Builder.Checkpoint c) {
         this.resources.keySet().removeIf((k) -> !c.resources().contains(k));
         this.programs.keySet().removeIf((k) -> !c.programs().contains(k));
         this.materials.keySet().removeIf((k) -> !c.materials().contains(k));
         this.passes.keySet().removeIf((k) -> !c.passes().contains(k));
         this.resourceOwners.keySet().retainAll(this.resources.keySet());
         this.programOwners.keySet().retainAll(this.programs.keySet());
         this.materialOwners.keySet().retainAll(this.materials.keySet());
         this.passOwners.keySet().retainAll(this.passes.keySet());
         this.owner = null;
         return this;
      }

      public RenderGraph.Builder resource(String name, RenderGraph.Resource resource) {
         RenderGraph.id(name);
         Objects.requireNonNull(resource);
         if (!name.equals("cosmicentropy:scene") && !name.equals("cosmicentropy:output") && this.resources.putIfAbsent(name, resource) == null) {
            if (this.owner != null) {
               this.resourceOwners.put(name, this.owner);
            }

            return this;
         } else {
            throw new IllegalArgumentException("Reserved/duplicate resource: " + name);
         }
      }

      public RenderGraph.Builder program(String name, RenderGraph.Program program) {
         RenderGraph.id(name);
         if (this.programs.putIfAbsent(name, (RenderGraph.Program)Objects.requireNonNull(program)) != null) {
            throw new IllegalArgumentException("Duplicate program: " + name);
         } else {
            if (this.owner != null) {
               this.programOwners.put(name, this.owner);
            }

            return this;
         }
      }

      public RenderGraph.Builder material(String name, RenderGraph.Material material) {
         RenderGraph.id(name);
         if (this.materials.putIfAbsent(name, (RenderGraph.Material)Objects.requireNonNull(material)) != null) {
            throw new IllegalArgumentException("Duplicate material: " + name);
         } else {
            if (this.owner != null) {
               this.materialOwners.put(name, this.owner);
            }

            return this;
         }
      }

      public RenderGraph.Builder pass(String name, Map<String, RenderGraph.Access> access, RenderGraph.Draw draw) {
         return this.pass(new RenderGraph.Pass(name, access, Set.of(), draw));
      }

      public RenderGraph.Builder pass(RenderGraph.Pass pass) {
         if (this.passes.putIfAbsent(pass.id(), pass) != null) {
            throw new IllegalArgumentException("Duplicate pass: " + pass.id());
         } else {
            if (this.owner != null) {
               this.passOwners.put(pass.id(), this.owner);
            }

            return this;
         }
      }

      public RenderGraph build() {
         for(Map.Entry<String, RenderGraph.Material> e : this.materials.entrySet()) {
            RenderGraph.Material m = (RenderGraph.Material)e.getValue();
            if (!this.programs.containsKey(m.program())) {
               throw new IllegalArgumentException((String)e.getKey() + ": unknown material program " + m.program());
            }

            for(RenderGraph.Sampler s : m.samplers()) {
               boolean history = s.resource().endsWith("@previous");
               String base = history ? s.resource().substring(0, s.resource().length() - 9) : s.resource();
               RenderGraph.Resource resource = (RenderGraph.Resource)this.resources.get(base);
               if (!base.equals("cosmicentropy:scene") && !base.equals("cosmicentropy:output") && resource == null) {
                  throw new IllegalArgumentException((String)e.getKey() + ": unknown material sampler " + s.resource());
               }

               if (history) {
                  if (!(resource instanceof RenderGraph.Target)) {
                     throw new IllegalArgumentException((String)e.getKey() + ": history sampler not allocated " + s.resource());
                  }

                  RenderGraph.Target t = (RenderGraph.Target)resource;
                  if (!t.history()) {
                     throw new IllegalArgumentException((String)e.getKey() + ": history sampler not allocated " + s.resource());
                  }
               }

               if (resource instanceof RenderGraph.Field3D && s.attachment() != 0) {
                  throw new IllegalArgumentException((String)e.getKey() + ": 3D field attachment must be 0");
               }
            }
         }

         Map<String, Set<String>> edges = new LinkedHashMap();
         Map<String, Integer> degree = new LinkedHashMap();

         for(String p : this.passes.keySet()) {
            edges.put(p, new LinkedHashSet());
            degree.put(p, 0);
         }

         Map<String, List<RenderGraph.Pass>> earlier = new HashMap();

         for(RenderGraph.Pass p : this.passes.values()) {
            for(String before : p.after()) {
               edge(before, p.id(), edges, degree);
            }

            for(Map.Entry<String, RenderGraph.Access> use : p.resources().entrySet()) {
               String name = (String)use.getKey();
               RenderGraph.Access access = (RenderGraph.Access)use.getValue();
               boolean history = name.endsWith("@previous");
               String base = history ? name.substring(0, name.length() - 9) : name;
               RenderGraph.Resource r = (RenderGraph.Resource)this.resources.get(base);
               if (!name.equals("cosmicentropy:scene") && !name.equals("cosmicentropy:output") && r == null) {
                  throw new IllegalArgumentException(p.id() + ": unknown resource " + name);
               }

               if (history) {
                  if (!(r instanceof RenderGraph.Target)) {
                     throw new IllegalArgumentException("History not allocated: " + name);
                  }

                  RenderGraph.Target t = (RenderGraph.Target)r;
                  if (!t.history()) {
                     throw new IllegalArgumentException("History not allocated: " + name);
                  }
               }

               if (access.writes() && (name.equals("cosmicentropy:scene") || history || r instanceof RenderGraph.Mesh || r instanceof RenderGraph.Model || r instanceof RenderGraph.Texture || r instanceof RenderGraph.ExternalTexture || r instanceof RenderGraph.ExternalBuffer)) {
                  throw new IllegalArgumentException("Read-only resource: " + name);
               }

               if (access == RenderGraph.Access.READ_WRITE && r instanceof RenderGraph.Target) {
                  throw new IllegalArgumentException("Framebuffer texture feedback forbidden; use separate targets or image access: " + name);
               }

               for(RenderGraph.Pass e : (List<RenderGraph.Pass>)earlier.getOrDefault(name, List.of())) {
                  if (access.writes() || ((RenderGraph.Access)e.resources().get(name)).writes()) {
                     edge(e.id(), p.id(), edges, degree);
                  }
               }

               ((List)earlier.computeIfAbsent(name, (k) -> new ArrayList())).add(p);
            }
         }

         ArrayDeque<String> ready = new ArrayDeque();
         degree.forEach((px, d) -> {
            if (d == 0) {
               ready.add(px);
            }

         });
         List<RenderGraph.Pass> sorted = new ArrayList();

         while(!ready.isEmpty()) {
            String p = (String)ready.remove();
            sorted.add((RenderGraph.Pass)this.passes.get(p));

            for(String n : (Set<String>)edges.get(p)) {
               if (degree.compute(n, (k, d) -> d - 1) == 0) {
                  ready.add(n);
               }
            }
         }

         if (sorted.size() != this.passes.size()) {
            throw new IllegalArgumentException("Render graph dependency cycle");
         } else {
            return new RenderGraph(this, sorted);
         }
      }

      private static void edge(String from, String to, Map<String, Set<String>> edges, Map<String, Integer> degree) {
         if (edges.containsKey(from) && edges.containsKey(to) && !from.equals(to)) {
            if (((Set)edges.get(from)).add(to)) {
               degree.compute(to, (k, d) -> d + 1);
            }

         } else {
            throw new IllegalArgumentException("Invalid pass dependency " + from + " -> " + to);
         }
      }

      public static record Checkpoint(Set<String> resources, Set<String> programs, Set<String> materials, Set<String> passes) {
      }
   }

   @FunctionalInterface
   public interface Draw {
      void render(RenderContext var1) throws Exception;
   }

   public static record ExternalBuffer(int minBytes, ExternalBuffers.Kind kind) implements RenderGraph.Resource {
      public ExternalBuffer(int minBytes, ExternalBuffers.Kind kind) {
         if (minBytes >= 1 && minBytes <= 268435456) {
            Objects.requireNonNull(kind);
            this.minBytes = minBytes;
            this.kind = kind;
         } else {
            throw new IllegalArgumentException("External buffer size");
         }
      }
   }

   public static record ExternalTexture(RenderGraph.Format format, boolean depth) implements RenderGraph.Resource {
      public ExternalTexture {
         Objects.requireNonNull(format);
         if (depth && format == RenderGraph.Format.R32UI) {
            throw new IllegalArgumentException("Integer depth external");
         }
      }
   }

   public static record Field3D(int width, int height, int depth, RenderGraph.Format format, RenderGraph.Sampling sampling) implements RenderGraph.Resource {
      public Field3D(int width, int height, int depth, RenderGraph.Format format, RenderGraph.Sampling sampling) {
         Objects.requireNonNull(format);
         Objects.requireNonNull(sampling);
         if (width >= 1 && height >= 1 && depth >= 1 && width <= 2048 && height <= 2048 && depth <= 2048 && (long)width * (long)height * (long)depth <= 134217728L) {
            this.width = width;
            this.height = height;
            this.depth = depth;
            this.format = format;
            this.sampling = sampling;
         } else {
            throw new IllegalArgumentException("3D field dimensions");
         }
      }

      public Field3D(int width, int height, int depth, RenderGraph.Format format) {
         this(width, height, depth, format, RenderGraph.Sampling.LINEAR_CLAMP);
      }
   }

   public static enum Filter {
      LINEAR,
      NEAREST;

      // $FF: synthetic method
      private static RenderGraph.Filter[] $values() {
         return new RenderGraph.Filter[]{LINEAR, NEAREST};
      }
   }

   public static enum Format {
      RGBA8(32856, 4),
      RGBA8_SNORM(36759, 4),
      RGBA16(32859, 8),
      RGBA16F(34842, 8),
      RGBA32F(34836, 16),
      RGB10_A2(32857, 4),
      R11F_G11F_B10F(35898, 4),
      R8(33321, 1),
      R8_SNORM(36756, 1),
      RG8(33323, 2),
      RG8_SNORM(36757, 2),
      R16F(33325, 2),
      RG16F(33327, 4),
      R32F(33326, 4),
      RG32F(33328, 8),
      R32UI(33334, 4);

      public final int gl;
      public final int bytes;

      private Format(int gl, int bytes) {
         this.gl = gl;
         this.bytes = bytes;
      }

      public boolean integer() {
         return this == R32UI;
      }

      // $FF: synthetic method
      private static RenderGraph.Format[] $values() {
         return new RenderGraph.Format[]{RGBA8, RGBA8_SNORM, RGBA16, RGBA16F, RGBA32F, RGB10_A2, R11F_G11F_B10F, R8, R8_SNORM, RG8, RG8_SNORM, R16F, RG16F, R32F, RG32F, R32UI};
      }
   }

   public static record Image2D(int width, int height, RenderGraph.Format format, RenderGraph.Sampling sampling) implements RenderGraph.Resource {
      public Image2D(int width, int height, RenderGraph.Format format, RenderGraph.Sampling sampling) {
         Objects.requireNonNull(format);
         Objects.requireNonNull(sampling);
         if (width >= 1 && height >= 1 && width <= 16384 && height <= 16384 && (long)width * (long)height <= 134217728L) {
            this.width = width;
            this.height = height;
            this.format = format;
            this.sampling = sampling;
         } else {
            throw new IllegalArgumentException("2D image dimensions");
         }
      }

      public Image2D(int width, int height, RenderGraph.Format format) {
         this(width, height, format, RenderGraph.Sampling.LINEAR_CLAMP);
      }
   }

   public static record Material(String program, RenderContext.Raster raster, List<RenderGraph.Sampler> samplers) {
      public Material {
         RenderGraph.id(program);
         Objects.requireNonNull(raster);
         samplers = List.copyOf(samplers);
      }

      public Material(String program, RenderContext.Raster raster) {
         this(program, raster, List.of());
      }

      public Material(String program, PipelineState state, List<RenderGraph.Sampler> samplers) {
         this(program, new RenderContext.Raster(state), samplers);
      }

      public Material(String program, PipelineState state) {
         this(program, new RenderContext.Raster(state), List.of());
      }
   }

   public static record Mesh(byte[] vertices, int stride, int[] indices, List<RenderGraph.Attribute> attributes, RenderGraph.Topology topology) implements RenderGraph.Resource {
      public Mesh(byte[] vertices, int stride, int[] indices, List<RenderGraph.Attribute> attributes, RenderGraph.Topology topology) {
         vertices = (byte[])vertices.clone();
         indices = (int[])indices.clone();
         Objects.requireNonNull(topology);
         if (stride >= 1 && vertices.length != 0 && vertices.length % stride == 0 && indices.length != 0) {
            attributes = RenderGraph.checkedAttributes(attributes, stride);

            for(int index : indices) {
               if (index < 0 || index >= vertices.length / stride) {
                  throw new IllegalArgumentException("Index outside vertex buffer");
               }
            }

            this.vertices = vertices;
            this.stride = stride;
            this.indices = indices;
            this.attributes = attributes;
            this.topology = topology;
         } else {
            throw new IllegalArgumentException("Mesh layout");
         }
      }

      public byte[] vertices() {
         return (byte[])this.vertices.clone();
      }

      public int[] indices() {
         return (int[])this.indices.clone();
      }
   }

   public static record Model(String asset, int primitive) implements RenderGraph.Resource {
      public Model(String asset, int primitive) {
         RenderGraph.id(asset);
         if (primitive >= 0 && primitive <= 4095) {
            this.asset = asset;
            this.primitive = primitive;
         } else {
            throw new IllegalArgumentException("Primitive index");
         }
      }

      public Model(String asset) {
         this(asset, 0);
      }
   }

   public static record Pass(String id, Map<String, RenderGraph.Access> resources, Set<String> after, RenderGraph.Draw draw) {
      public Pass {
         RenderGraph.id(id);
         resources = Collections.unmodifiableMap(new LinkedHashMap(resources));
         after = Set.copyOf(after);
         Objects.requireNonNull(draw);
         resources.values().forEach(Objects::requireNonNull);
      }
   }

   public static record Program(Map<RenderGraph.Stage, String> stages, Map<String, String> defines, Map<String, Integer> attributes, Map<String, Integer> outputs) {
      public Program {
         stages = Map.copyOf(stages);
         defines = Map.copyOf(defines);
         attributes = Map.copyOf(attributes);
         outputs = Map.copyOf(outputs);
         stages.values().forEach(RenderGraph::id);
         boolean compute = stages.containsKey(RenderGraph.Stage.COMPUTE);
         if (compute) {
            if (stages.size() != 1) {
               throw new IllegalArgumentException("Compute alone or vertex + fragment required");
            }
         } else if (!stages.containsKey(RenderGraph.Stage.VERTEX) || !stages.containsKey(RenderGraph.Stage.FRAGMENT)) {
            throw new IllegalArgumentException("Compute alone or vertex + fragment required");
         }

         if (stages.containsKey(RenderGraph.Stage.TESS_CONTROL) != stages.containsKey(RenderGraph.Stage.TESS_EVALUATION)) {
            throw new IllegalArgumentException("Tessellation stages must be paired");
         } else {
            defines.forEach((k, v) -> {
               if (!k.matches("[A-Za-z_][A-Za-z0-9_]*") || v.contains("\n") || v.contains("\r")) {
                  throw new IllegalArgumentException("Shader define");
               }
            });
            attributes.forEach((k, v) -> {
               if (v < 0) {
                  throw new IllegalArgumentException("Attribute location");
               }
            });
            outputs.forEach((k, v) -> {
               if (v < 0) {
                  throw new IllegalArgumentException("Output location");
               }
            });
         }
      }

      public static RenderGraph.Program raster(String vertex, String fragment) {
         return new RenderGraph.Program(Map.of(RenderGraph.Stage.VERTEX, vertex, RenderGraph.Stage.FRAGMENT, fragment), Map.of(), Map.of("Position", 0), Map.of("fragColor", 0));
      }

      public static RenderGraph.Program compute(String path) {
         return new RenderGraph.Program(Map.of(RenderGraph.Stage.COMPUTE, path), Map.of(), Map.of(), Map.of());
      }
   }

   public sealed interface Resource permits RenderGraph.Target, RenderGraph.Buffer, RenderGraph.Mesh, RenderGraph.StreamMesh, RenderGraph.Model, RenderGraph.Texture, RenderGraph.Image2D, RenderGraph.Field3D, RenderGraph.ExternalTexture, RenderGraph.ExternalBuffer {
   }

   public static record Sampler(String resource, int attachment, int unit, String uniform, RenderGraph.Sampling sampling) {
      public Sampler(String resource, int attachment, int unit, String uniform, RenderGraph.Sampling sampling) {
         String base = resource != null && resource.endsWith("@previous") ? resource.substring(0, resource.length() - 9) : resource;
         RenderGraph.id(base);
         if (attachment >= -1 && attachment <= 7 && unit >= 0 && unit <= 7 && uniform != null && !uniform.isBlank()) {
            Objects.requireNonNull(sampling);
            this.resource = resource;
            this.attachment = attachment;
            this.unit = unit;
            this.uniform = uniform;
            this.sampling = sampling;
         } else {
            throw new IllegalArgumentException("Material sampler");
         }
      }

      public Sampler(String resource, int attachment, int unit, String uniform) {
         this(resource, attachment, unit, uniform, RenderGraph.Sampling.LINEAR_CLAMP);
      }
   }

   public static record Sampling(RenderGraph.Filter min, RenderGraph.Filter mag, RenderGraph.Wrap wrapS, RenderGraph.Wrap wrapT, RenderGraph.Wrap wrapR) {
      public static final RenderGraph.Sampling LINEAR_CLAMP = new RenderGraph.Sampling(RenderGraph.Filter.LINEAR, RenderGraph.Filter.LINEAR, RenderGraph.Wrap.CLAMP, RenderGraph.Wrap.CLAMP, RenderGraph.Wrap.CLAMP);
      public static final RenderGraph.Sampling NEAREST_CLAMP = new RenderGraph.Sampling(RenderGraph.Filter.NEAREST, RenderGraph.Filter.NEAREST, RenderGraph.Wrap.CLAMP, RenderGraph.Wrap.CLAMP, RenderGraph.Wrap.CLAMP);
      public static final RenderGraph.Sampling LINEAR_REPEAT = new RenderGraph.Sampling(RenderGraph.Filter.LINEAR, RenderGraph.Filter.LINEAR, RenderGraph.Wrap.REPEAT, RenderGraph.Wrap.REPEAT, RenderGraph.Wrap.REPEAT);

      public Sampling {
         Objects.requireNonNull(min);
         Objects.requireNonNull(mag);
         Objects.requireNonNull(wrapS);
         Objects.requireNonNull(wrapT);
         Objects.requireNonNull(wrapR);
      }
   }

   public static enum Stage {
      VERTEX,
      FRAGMENT,
      GEOMETRY,
      TESS_CONTROL,
      TESS_EVALUATION,
      COMPUTE;

      // $FF: synthetic method
      private static RenderGraph.Stage[] $values() {
         return new RenderGraph.Stage[]{VERTEX, FRAGMENT, GEOMETRY, TESS_CONTROL, TESS_EVALUATION, COMPUTE};
      }
   }

   public static record StreamMesh(int maxVertexBytes, int maxIndices, int stride, List<RenderGraph.Attribute> attributes, RenderGraph.Topology topology) implements RenderGraph.Resource {
      public StreamMesh(int maxVertexBytes, int maxIndices, int stride, List<RenderGraph.Attribute> attributes, RenderGraph.Topology topology) {
         Objects.requireNonNull(topology);
         if (maxVertexBytes >= 1 && maxVertexBytes <= 268435456 && maxIndices >= 1 && maxIndices <= 16777216 && stride >= 1 && maxVertexBytes % stride == 0) {
            attributes = RenderGraph.checkedAttributes(attributes, stride);
            this.maxVertexBytes = maxVertexBytes;
            this.maxIndices = maxIndices;
            this.stride = stride;
            this.attributes = attributes;
            this.topology = topology;
         } else {
            throw new IllegalArgumentException("Stream mesh capacity/layout");
         }
      }
   }

   public static record Target(int divisor, List<RenderGraph.Format> colors, boolean depth, boolean stencil, boolean history) implements RenderGraph.Resource {
      public Target(int divisor, List<RenderGraph.Format> colors, boolean depth, boolean stencil, boolean history) {
         colors = List.copyOf(colors);
         if (divisor >= 1 && divisor <= 32 && !colors.isEmpty() && colors.size() <= 8 && (!stencil || depth)) {
            this.divisor = divisor;
            this.colors = colors;
            this.depth = depth;
            this.stencil = stencil;
            this.history = history;
         } else {
            throw new IllegalArgumentException("Target dimensions/attachments");
         }
      }

      public Target(int divisor, List<RenderGraph.Format> colors, boolean depth, boolean history) {
         this(divisor, colors, depth, false, history);
      }

      public static RenderGraph.Target hdr(int divisor, boolean depth) {
         return new RenderGraph.Target(divisor, List.of(RenderGraph.Format.RGBA16F), depth, false, false);
      }

      public RenderGraph.Target withHistory() {
         return new RenderGraph.Target(this.divisor, this.colors, this.depth, this.stencil, true);
      }

      public RenderGraph.Target withStencil() {
         return new RenderGraph.Target(this.divisor, this.colors, true, true, this.history);
      }
   }

   public static record Texture(String asset, boolean srgb, boolean mipmaps, RenderGraph.Filter filter, RenderGraph.Wrap wrap) implements RenderGraph.Resource {
      public Texture {
         RenderGraph.id(asset);
         Objects.requireNonNull(filter);
         Objects.requireNonNull(wrap);
      }

      public Texture(String asset, boolean srgb, boolean mipmaps) {
         this(asset, srgb, mipmaps, RenderGraph.Filter.LINEAR, RenderGraph.Wrap.REPEAT);
      }
   }

   public static enum Topology {
      TRIANGLES(4),
      TRIANGLE_STRIP(5),
      LINES(1),
      LINE_STRIP(3),
      POINTS(0),
      PATCHES(14);

      public final int gl;

      private Topology(int gl) {
         this.gl = gl;
      }

      // $FF: synthetic method
      private static RenderGraph.Topology[] $values() {
         return new RenderGraph.Topology[]{TRIANGLES, TRIANGLE_STRIP, LINES, LINE_STRIP, POINTS, PATCHES};
      }
   }

   public static record VertexLayout(int stride, List<RenderGraph.Attribute> attributes, RenderGraph.Topology topology) {
      public VertexLayout(int stride, List<RenderGraph.Attribute> attributes, RenderGraph.Topology topology) {
         if (stride >= 1 && stride <= 4096) {
            Objects.requireNonNull(topology);
            attributes = RenderGraph.checkedAttributes(attributes, stride);
            this.stride = stride;
            this.attributes = attributes;
            this.topology = topology;
         } else {
            throw new IllegalArgumentException("Vertex stride");
         }
      }
   }

   public static enum Wrap {
      REPEAT,
      MIRROR,
      CLAMP,
      BORDER;

      // $FF: synthetic method
      private static RenderGraph.Wrap[] $values() {
         return new RenderGraph.Wrap[]{REPEAT, MIRROR, CLAMP, BORDER};
      }
   }
}
