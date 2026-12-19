/*
 * This file is part of CycloneDX Core (Java).
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * SPDX-License-Identifier: Apache-2.0
 * Copyright (c) OWASP Foundation. All Rights Reserved.
 */
package org.cyclonedx.generators.json;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.cyclonedx.Format;
import org.cyclonedx.Version;
import org.cyclonedx.exception.GeneratorException;
import org.cyclonedx.generators.AbstractBomGenerator;
import org.cyclonedx.model.Bom;
import org.cyclonedx.model.BomReference;
import org.cyclonedx.util.introspector.VersionJsonAnnotationIntrospector;
import org.cyclonedx.util.mixin.MixInBomReference;
import org.cyclonedx.util.serializer.ComponentWrapperSerializer;
import org.cyclonedx.util.serializer.DependencySerializer;
import org.cyclonedx.util.serializer.TrimStringSerializer;

public class BomJsonGenerator extends AbstractBomGenerator
{
  /**
   * Line endings for pretty-printed JSON. Use a fixed ending for reproducible output across platforms.
   * @since 13.6.0
   */
  public enum LineEnding {
    SYSTEM(DefaultIndenter.SYS_LF),
    LF("\n"),
    CRLF("\r\n");

    private final DefaultIndenter indenter;

    LineEnding(String value) {
      this.indenter = DefaultIndenter.SYSTEM_LINEFEED_INSTANCE.withLinefeed(value);
    }
  }

  private final DefaultPrettyPrinter prettyPrinter;

  /**
   * Constructs a new BomGenerator object.
   * @param bom the BOM to generate
   * @param version the version of the CycloneDX schema to use.
   */
  public BomJsonGenerator(Bom bom, final Version version) {
    this(bom, version, LineEnding.SYSTEM);
  }

  /**
   * Constructs a JSON generator with the specified line ending.
   * @param bom the BOM to generate
   * @param version the version of the CycloneDX schema to use
   * @param lineEnding the line ending for pretty-printed output only
   * @since 13.6.0
   */
  public BomJsonGenerator(Bom bom, final Version version, final LineEnding lineEnding) {
    super(version, bom, Format.JSON);
    final DefaultIndenter indenter = lineEnding.indenter;
    Bom modifiedBom = null;
    try {
      modifiedBom = injectBomFormatAndSpecVersion(bom);
    }
    catch (GeneratorException e) {
    }
    this.bom = modifiedBom != null ? modifiedBom : bom;
    this.prettyPrinter = new DefaultPrettyPrinter();
    this.prettyPrinter.indentObjectsWith(indenter);
    this.prettyPrinter.indentArraysWith(indenter);

    this.mapper = new ObjectMapper();
    setupObjectMapper();
  }

  private void setupObjectMapper() {
    mapper.setAnnotationIntrospector(new VersionJsonAnnotationIntrospector(version));
    mapper.addMixIn(BomReference.class, MixInBomReference.class);

    super.setupObjectMapper(false);

    SimpleModule depModule = new SimpleModule();
    SimpleModule componentWrapperModule = new SimpleModule();

    SimpleModule stringModule = new SimpleModule();
    stringModule.addSerializer(new TrimStringSerializer());
    mapper.registerModule(stringModule);

    depModule.addSerializer(new DependencySerializer(false, null));
    mapper.registerModule(depModule);

    componentWrapperModule.addSerializer(new ComponentWrapperSerializer(mapper));
    mapper.registerModule(componentWrapperModule);
  }

  private  Bom injectBomFormatAndSpecVersion(Bom bom) throws GeneratorException {
    try {
      Field field;
      field = Bom.class.getDeclaredField("bomFormat");
      field.setAccessible(true);
      field.set(bom, "CycloneDX");
      field = Bom.class.getDeclaredField("specVersion");
      field.setAccessible(true);
      field.set(bom, getSchemaVersion().getVersionString());
      return bom;
    } catch (NoSuchFieldException | IllegalAccessException e) {
      throw new GeneratorException(e);
    }
  }

  /**
   * Creates a CycloneDX BOM from a set of Components.
   * @return an JSON Document representing a CycloneDX BoM
   * @since 7.0.0
   */
  public JsonNode toJsonNode() {
    try {
      return mapper.readTree(toJson(bom, false));
    } catch (GeneratorException | JsonProcessingException e) {
      return null;
    }
  }

  public String toJsonString() throws GeneratorException {
      return toJson(bom, true);
  }

  public String toJsonString(boolean prettyPrint) throws GeneratorException {
    return toJson(bom, prettyPrint);
  }

  /**
   * @since 13.5.0
   */
  public byte[] toJsonBytes(boolean prettyPrint) throws GeneratorException {
    try {
      return writer(prettyPrint).writeValueAsBytes(bom);
    } catch (JsonProcessingException e) {
      throw new GeneratorException(e);
    }
  }

  /**
   * @since 13.5.0
   */
  public void writeJson(OutputStream out, boolean prettyPrint) throws GeneratorException {
    try {
      writer(prettyPrint).without(JsonGenerator.Feature.AUTO_CLOSE_TARGET).writeValue(out, bom);
    } catch (IOException e) {
      throw new GeneratorException(e);
    }
  }

  /**
   * Creates a text representation of a CycloneDX BoM Document. This method calls {@link #toJsonString()} and will return
   * an empty string if {@link #toJsonString()} throws an exception. It's preferred to call {@link #toJsonString()}
   * directly so that exceptions can be caught.
   *
   * @return a String of the BoM
   */
  @Override
  public String toString() {
    try {
      return toJson(bom, true);
    } catch (GeneratorException e) {
      return "";
    }
  }

  String toJson(final Bom bom, final boolean prettyPrint) throws GeneratorException {
    try {
      return writer(prettyPrint).writeValueAsString(bom);
    }
    catch (JsonProcessingException e) {
      throw new GeneratorException(e);
    }
  }

  private ObjectWriter writer(boolean prettyPrint) {
    return prettyPrint ? mapper.writer(prettyPrinter) : mapper.writer();
  }
}
