// Ported 1:1 from "Cosmic Entropy" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.ce.client.gpu;

import java.io.IOException;
import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL30C;
import org.lwjgl.opengl.GL31C;

public final class ShaderProgram implements AutoCloseable {
   private static final Pattern INCLUDE = Pattern.compile("(?m)^#include \\\"([^\\\"]+)\\\"\\s*$");
   private final int id;
   private final Map<String, Integer> uniforms = new HashMap();
   private final FloatBuffer matrixBuffer = BufferUtils.createFloatBuffer(16);

   public ShaderProgram(ShaderProgram.Resources resources, String vertex, String fragment, boolean ssbo) throws IOException {
      int v = 0;
      int f = 0;
      int program = 0;

      try {
         v = compile(35633, expand(resources, vertex, new HashSet()), ssbo, vertex);
         f = compile(35632, expand(resources, fragment, new HashSet()), ssbo, fragment);
         program = GL31C.glCreateProgram();
         GL31C.glAttachShader(program, v);
         GL31C.glAttachShader(program, f);
         GL31C.glBindAttribLocation(program, 0, "aPosition");
         GL30C.glBindFragDataLocation(program, 0, "fragColor");
         GL30C.glBindFragDataLocation(program, 1, "fragGlow");
         GL30C.glBindFragDataLocation(program, 2, "fragWarp");
         GL31C.glLinkProgram(program);
         if (GL31C.glGetProgrami(program, 35714) == 0) {
            throw new IOException(fragment + " link: " + GL31C.glGetProgramInfoLog(program));
         }

         if (!ssbo) {
            bindBlock(program, "EffectBlock", 0);
            bindBlock(program, "SourceBlock", 1);
         }

         this.id = program;
      } catch (RuntimeException | IOException var12) {
         if (program != 0) {
            GL31C.glDeleteProgram(program);
         }

         throw var12;
      } finally {
         if (v != 0) {
            GL31C.glDeleteShader(v);
         }

         if (f != 0) {
            GL31C.glDeleteShader(f);
         }

      }

   }

   private static void bindBlock(int program, String name, int binding) {
      int index = GL31C.glGetUniformBlockIndex(program, name);
      if (index != -1) {
         GL31C.glUniformBlockBinding(program, index, binding);
      }

   }

   private static String expand(ShaderProgram.Resources reader, String path, Set<String> stack) throws IOException {
      if (!path.contains("..") && stack.add(path)) {
         Matcher matcher = INCLUDE.matcher(reader.read(path));
         StringBuilder out = new StringBuilder();

         while(matcher.find()) {
            matcher.appendReplacement(out, Matcher.quoteReplacement(expand(reader, matcher.group(1), stack)));
         }

         matcher.appendTail(out);
         stack.remove(path);
         return out.toString();
      } else {
         throw new IOException("Invalid shader include: " + path);
      }
   }

   private static int compile(int type, String source, boolean ssbo, String name) throws IOException {
      if (ssbo) {
         source = source.replaceFirst("#version 150", "#version 430\n#define USE_SSBO 1");
      }

      int shader = GL31C.glCreateShader(type);
      GL31C.glShaderSource(shader, source);
      GL31C.glCompileShader(shader);
      if (GL31C.glGetShaderi(shader, 35713) == 0) {
         String log = GL31C.glGetShaderInfoLog(shader);
         GL31C.glDeleteShader(shader);
         throw new IOException(name + ": " + log);
      } else {
         return shader;
      }
   }

   public int location(String name) {
      Integer cached = (Integer)this.uniforms.get(name);
      if (cached != null) {
         return cached;
      } else {
         int location = GL31C.glGetUniformLocation(this.id, name);
         this.uniforms.put(name, location);
         return location;
      }
   }

   public void use() {
      GL31C.glUseProgram(this.id);
   }

   public void i(String name, int v) {
      GL31C.glUniform1i(this.location(name), v);
   }

   public void f(String name, float v) {
      GL31C.glUniform1f(this.location(name), v);
   }

   public void v2(String name, float x, float y) {
      GL31C.glUniform2f(this.location(name), x, y);
   }

   public void v3(String name, float x, float y, float z) {
      GL31C.glUniform3f(this.location(name), x, y, z);
   }

   public void matrix(String name, Matrix4f matrix) {
      this.matrixBuffer.clear();
      matrix.get(this.matrixBuffer);
      GL31C.glUniformMatrix4fv(this.location(name), false, this.matrixBuffer);
   }

   public void close() {
      GL31C.glDeleteProgram(this.id);
   }

   @FunctionalInterface
   public interface Resources {
      String read(String var1) throws IOException;
   }
}
