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
package org.cyclonedx;

import com.fasterxml.jackson.databind.JsonNode;
import org.cyclonedx.generators.BomGeneratorFactory;
import org.cyclonedx.generators.json.BomJsonGenerator;
import org.cyclonedx.generators.xml.BomXmlGenerator;
import org.cyclonedx.model.Bom;
import org.cyclonedx.model.Component;
import org.cyclonedx.model.Dependency;
import org.cyclonedx.model.Component.Type;
import org.cyclonedx.model.License;
import org.cyclonedx.model.LicenseChoice;
import org.cyclonedx.model.Metadata;
import org.cyclonedx.model.Service;
import org.cyclonedx.model.component.crypto.CertificateExtension;
import org.cyclonedx.model.component.crypto.CertificateProperties;
import org.cyclonedx.model.component.crypto.CryptoProperties;
import org.cyclonedx.model.component.crypto.enums.AssetType;
import org.cyclonedx.model.license.Expression;
import org.cyclonedx.parsers.JsonParser;
import org.cyclonedx.parsers.XmlParser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BomJsonGeneratorTest {

    private File tempFile;

    @BeforeEach
    public void before() throws IOException {
        Path path = Files.createTempDirectory("cyclonedx-core-java");
        this.tempFile = new File(path.toFile(), "bom.json");
    }

    @AfterEach
    public void after() {
        tempFile.delete();
        tempFile.getParentFile().delete();
    }

    @Test
    public void testGenerateBomPrior12() {
        Throwable exception = assertThrowsExactly(
                IllegalArgumentException.class,
                () -> new BomJsonGenerator(new Bom(), Version.VERSION_11)
        );

        assertEquals("CycloneDX version 1.1 does not support the JSON format", exception.getMessage());
    }

    @Test
    public void schema12GenerationTest() throws Exception {
        Bom bom =  createCommonXmlBom("/bom-1.2.xml");
        BomJsonGenerator generator = BomGeneratorFactory.createJson(Version.VERSION_12, bom);
        assertEquals(Version.VERSION_12, generator.getSchemaVersion());
        File file = writeToFile(generator.toJsonString());
        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(file, Version.VERSION_12));
    }

    @Test
    public void schema12JsonObjectGenerationTest() throws Exception {
        Bom bom = createCommonXmlBom("/bom-1.2.xml");
        BomJsonGenerator generator = BomGeneratorFactory.createJson(Version.VERSION_12, bom);
        JsonNode obj = generator.toJsonNode();
        assertNotNull(obj);
        assertEquals("CycloneDX", obj.get("bomFormat").asText());
        assertEquals("1.2", obj.get("specVersion").asText());
        assertEquals("urn:uuid:3e671687-395b-41f5-a30f-a58921a69b79", obj.get("serialNumber").asText());
        assertEquals(1, obj.get("version").asDouble());
        assertEquals(6, obj.get("metadata").size());
        assertEquals(3, obj.get("components").size());
    }

    @Test
    public void schema12MultipleDependenciesJsonTest() throws Exception {
        final byte[] bomBytes = Objects.requireNonNull(this.getClass().getResourceAsStream("/bom-1.2.json")).readAllBytes();
        final JsonParser parser = new JsonParser();
        final Bom bom = parser.parse(bomBytes);

        BomJsonGenerator generator = BomGeneratorFactory.createJson(Version.VERSION_12, bom);
        assertEquals(Version.VERSION_12, generator.getSchemaVersion());
        File file = writeToFile(generator.toJsonString());
        JsonParser jsonParser = new JsonParser();
        assertTrue(jsonParser.isValid(file, Version.VERSION_12));
    }

    @Test
    public void schema16ReleaseNotesResolvesWithoutNameJsonTest() throws Exception {
        final byte[] bomBytes = Objects.requireNonNull(this.getClass().getResourceAsStream("/1.6/valid-release-notes-1.6.json")).readAllBytes();
        final Bom bom = new JsonParser().parse(bomBytes);

        BomJsonGenerator generator = BomGeneratorFactory.createJson(Version.VERSION_16, bom);
        String json = generator.toJsonString();
        assertFalse(json.contains("null"), json);
        File file = writeToFile(json);
        assertTrue(new JsonParser().isValid(file, Version.VERSION_16));
    }

    @Test
    public void schema17MetadataDistributionConstraintsJsonTest() throws Exception {
        final byte[] bomBytes = Objects.requireNonNull(this.getClass().getResourceAsStream("/1.7/valid-metadata-distribution-1.7.json")).readAllBytes();
        final Bom bom = new JsonParser().parse(bomBytes);

        BomJsonGenerator generator = BomGeneratorFactory.createJson(Version.VERSION_17, bom);
        JsonNode metadata = generator.toJsonNode().get("metadata");
        assertEquals("RED", metadata.get("distributionConstraints").get("tlp").asText());

        generator = BomGeneratorFactory.createJson(Version.VERSION_16, bom);
        assertNull(generator.toJsonNode().get("metadata").get("distributionConstraints"));
    }

    @Test
    public void schema17CertificateLifecycleFieldsJsonTest() throws Exception {
        final byte[] bomBytes = Objects.requireNonNull(this.getClass().getResourceAsStream("/1.7/valid-cryptography-certificate-lifecycle-1.7.json")).readAllBytes();
        final Bom bom = new JsonParser().parse(bomBytes);
        final String[] newFields = {
            "serialNumber", "certificateFileExtension", "fingerprint", "certificateState", "creationDate",
            "activationDate", "deactivationDate", "revocationDate", "destructionDate", "certificateExtensions"
        };

        BomJsonGenerator generator = BomGeneratorFactory.createJson(Version.VERSION_17, bom);
        JsonNode components = generator.toJsonNode().get("components");
        JsonNode certificate = components.get(0).get("cryptoProperties").get("certificateProperties");
        for (String field : newFields) {
            assertNotNull(certificate.get(field), field);
        }
        assertEquals("crt", certificate.get("certificateExtension").asText());
        assertEquals(4, certificate.get("certificateState").size());
        assertEquals(5, certificate.get("certificateExtensions").size());
        assertEquals("c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e4f5a6b7c8d9e0f1a2b3c4d5",
            components.get(1).get("cryptoProperties").get("relatedCryptoMaterialProperties").get("fingerprint").get("content").asText());
        assertTrue(new JsonParser().isValid(writeToFile(generator.toJsonString()), Version.VERSION_17));
        Bom reparsed = new JsonParser().parse(generator.toJsonString().getBytes(StandardCharsets.UTF_8));
        for (int i = 0; i < 2; i++) {
            assertEquals(bom.getComponents().get(i).getCryptoProperties().getCertificateProperties(),
                reparsed.getComponents().get(i).getCryptoProperties().getCertificateProperties());
            assertEquals(bom.getComponents().get(i).getCryptoProperties().getRelatedCryptoMaterialProperties(),
                reparsed.getComponents().get(i).getCryptoProperties().getRelatedCryptoMaterialProperties());
        }

        generator = BomGeneratorFactory.createJson(Version.VERSION_16, bom);
        components = generator.toJsonNode().get("components");
        certificate = components.get(0).get("cryptoProperties").get("certificateProperties");
        for (String field : newFields) {
            assertNull(certificate.get(field), field);
        }
        assertEquals("crt", certificate.get("certificateExtension").asText());
        assertNull(components.get(1).get("cryptoProperties").get("relatedCryptoMaterialProperties").get("fingerprint"));
        assertTrue(new JsonParser().isValid(writeToFile(generator.toJsonString()), Version.VERSION_16));
    }

    @Test
    public void schema17EmptyCertificateExtensionsOmittedJsonTest() throws Exception {
        BomJsonGenerator generator = BomGeneratorFactory.createJson(Version.VERSION_17, createCertificateBom(List.of()));
        JsonNode certificate = generator.toJsonNode().get("components").get(0).get("cryptoProperties").get("certificateProperties");
        assertNull(certificate.get("certificateExtensions"));
        assertTrue(new JsonParser().isValid(writeToFile(generator.toJsonString()), Version.VERSION_17));
    }

    @Test
    public void schema13EmptyComponentsJsonTest() throws Exception {
        final Bom bom =  new Bom();
        bom.setComponents(new ArrayList<>());
        bom.setDependencies(new ArrayList<>());
        BomJsonGenerator generator = BomGeneratorFactory.createJson(Version.VERSION_13, bom);
        assertEquals(Version.VERSION_13, generator.getSchemaVersion());
        File file = writeToFile(generator.toJsonString());
        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(file, Version.VERSION_13));
    }

    @Test
    public void schema13MultipleDependenciesJsonTest() throws Exception {
        final byte[] bomBytes = Objects.requireNonNull(this.getClass().getResourceAsStream("/bom-1.3.json")).readAllBytes();
        final JsonParser parser = new JsonParser();
        final Bom bom = parser.parse(bomBytes);

        BomJsonGenerator generator = BomGeneratorFactory.createJson(Version.VERSION_13, bom);
        assertEquals(Version.VERSION_13, generator.getSchemaVersion());
        File file = writeToFile(generator.toJsonString());
        JsonParser jsonParser = new JsonParser();
        assertTrue(jsonParser.isValid(file, Version.VERSION_13));
    }

    static Stream<Arguments> testData() {
        return Stream.of(
            Arguments.of(Version.VERSION_17, "/1.7/valid-bom-1.7.xml"),
            Arguments.of(Version.VERSION_16, "/1.6/valid-bom-1.6.xml"),
            Arguments.of(Version.VERSION_15, "/bom-1.5.xml"),
            Arguments.of(Version.VERSION_14, "/bom-1.4.xml"),
            Arguments.of(Version.VERSION_13, "/bom-1.3.xml")
        );
    }

    @ParameterizedTest
    @MethodSource("testData")
    public void testJsonGeneration(Version version, String bomXmlPath)
        throws Exception
    {
        Bom bom = createCommonXmlBom(bomXmlPath);
        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);

        assertEquals(version, generator.getSchemaVersion());

        File file = writeToFile(generator.toJsonString());
        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(file, version));

        // Verify that with pretty printing disabled the output JSON is smaller
        long prettyPrintedSize = file.length();
        file = writeToFile(generator.toJsonString(false));
        assertTrue(parser.isValid(file, version));
        assertTrue(file.length() < prettyPrintedSize,
                   "Non pretty-printed output size should be smaller than pretty printed output size");
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void testJsonBytesAndStreamMatchString(boolean prettyPrint) throws Exception {
        final var bom = new Bom();
        final var component = new Component();
        component.setType(Type.LIBRARY);
        component.setName("na\u00efve-\u2713");
        bom.addComponent(component);
        final BomJsonGenerator generator = BomGeneratorFactory.createJson(Version.VERSION_16, bom);
        final byte[] expected = generator.toJsonString(prettyPrint).getBytes(StandardCharsets.UTF_8);

        assertArrayEquals(expected, generator.toJsonBytes(prettyPrint));

        final boolean[] closed = {false};
        final var out = new ByteArrayOutputStream() {
            @Override
            public void close() {
                closed[0] = true;
            }
        };
        generator.writeJson(out, prettyPrint);
        assertArrayEquals(expected, out.toByteArray());
        assertFalse(closed[0], "Caller-owned stream must not be closed");
    }

    @Test
    public void schema14MultipleDependenciesJsonTest() throws Exception {
        final byte[] bomBytes = Objects.requireNonNull(this.getClass().getResourceAsStream("/bom-1.4.json")).readAllBytes();
        final JsonParser parser = new JsonParser();
        final Bom bom = parser.parse(bomBytes);

        BomJsonGenerator generator = BomGeneratorFactory.createJson(Version.VERSION_14, bom);
        assertEquals(Version.VERSION_14, generator.getSchemaVersion());
        File file = writeToFile(generator.toJsonString());
        JsonParser jsonParser = new JsonParser();
        assertTrue(jsonParser.isValid(file, Version.VERSION_14));
    }

    @Test
    public void schema14JBomLinkGenerationTest() throws Exception {
        Bom bom = createCommonXmlBom("/bom-1.4-bomlink.xml");
        BomJsonGenerator generator = BomGeneratorFactory.createJson(Version.VERSION_14, bom);
        File file = writeToFile(generator.toJsonString());
        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(file, Version.VERSION_14));
        Bom bom2 = parser.parse(file);
        assertNotNull(bom2.getComponents().get(0).getExternalReferences());
        assertEquals("bom", bom2.getComponents().get(0).getExternalReferences().get(0).getType().getTypeName());
        assertEquals("urn:cdx:f08a6ccd-4dce-4759-bd84-c626675d60a7/1", bom2.getComponents().get(0).getExternalReferences().get(0).getUrl());
    }

    @Test
    public void testIssue408Regression_1_5() throws Exception {
        Version version = Version.VERSION_15;
        Bom bom = createCommonJsonBom("/regression/issue408-1.5.json");
        assertLicenseInformation(bom, version);

        BomXmlGenerator generator = BomGeneratorFactory.createXml(version, bom);
        File loadedFile = writeToFile(generator.toXmlString());

        XmlParser parser = new XmlParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void testIssue408Regression_16To15() throws Exception {
        Version version = Version.VERSION_15;
        Bom bom = createCommonJsonBom("/regression/issue408.json");

        BomXmlGenerator generator = BomGeneratorFactory.createXml(version, bom);
        File loadedFile = writeToFile(generator.toXmlString());

        XmlParser parser = new XmlParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void testIssue408Regression_16To14() throws Exception {
        Version version = Version.VERSION_14;
        Bom bom = createCommonJsonBom("/regression/issue408.json");

        BomXmlGenerator generator = BomGeneratorFactory.createXml(version, bom);
        File loadedFile = writeToFile(generator.toXmlString());

        XmlParser parser = new XmlParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void testIssue408Regression() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonJsonBom("/regression/issue408.json");
        assertLicenseInformation(bom, version);

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void testIssue408Regression_xmlToJson() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonXmlBom("/regression/issue408.xml");
        assertLicenseInformation(bom, version);

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void testIssue439Regression_jsonEmptyLicense() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = new Bom();
        bom.addComponent(getComponentWithEmptyLicenseChoice());

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        String jsonString = generator.toJsonString();

        assertFalse(jsonString.isEmpty());
        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(jsonString.getBytes(StandardCharsets.UTF_8)));
    }

    private static Component getComponentWithEmptyLicenseChoice() {
        Component component = new Component();
        component.setName("xalan");
        component.setType(Component.Type.LIBRARY);
        component.setLicenses(new LicenseChoice());
        component.setPurl("pkg:maven/xalan/xalan@2.6.0?type=jar");
        return component;
    }

    @Test
    public void schema16_testEvidence() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonXmlBom("/1.6/valid-evidence-1.6.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema16_testExpressions() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonXmlBom("/1.6/valid-license-expression-1.6.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema16_testAttestations() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonXmlBom("/1.6/valid-attestation-1.6.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema16_testAttestations_json() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonJsonBom("/1.6/valid-attestation-1.6.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema16_testDependencyProvides_json() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonJsonBom("/1.6/valid-dependency-provides-1.6.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));

        Bom parsedBom = parser.parse(loadedFile);
        assertNotNull(parsedBom.getDependencies());
        assertEquals(3, parsedBom.getDependencies().size());
        // Test dependency library-a
        Dependency libA = parsedBom.getDependencies().get(0);
        assertEquals("library-a", libA.getRef());
        assertNotNull(libA.getDependencies());
        assertEquals(0, libA.getDependencies().size());
        assertNull(libA.getProvides());
        // Test dependency library-b
        Dependency libB = parsedBom.getDependencies().get(1);
        assertEquals("library-b", libB.getRef());
        assertEquals(1, libB.getDependencies().size());
        assertEquals("library-c", libB.getDependencies().get(0).getRef());
        // Test dependency library-c
        Dependency libC = parsedBom.getDependencies().get(2);
        assertEquals("library-c", libC.getRef());
        assertNotNull(libC.getDependencies());
        assertNotNull(libC.getProvides());
        assertEquals("library-d", libC.getProvides().get(0).getRef());
    }

    @Test
    public void schema16_testDependencyProvides() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonXmlBom("/1.6/valid-dependency-provides-1.6.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));

        Bom parsedBom = parser.parse(loadedFile);
        assertNotNull(parsedBom.getDependencies());
        assertEquals(3, parsedBom.getDependencies().size());
        // Test dependency library-a
        Dependency libA = parsedBom.getDependencies().get(0);
        assertEquals("library-a", libA.getRef());
        assertNotNull(libA.getDependencies());
        assertEquals(0, libA.getDependencies().size());
        assertNull(libA.getProvides());
        // Test dependency library-b
        Dependency libB = parsedBom.getDependencies().get(1);
        assertEquals("library-b", libB.getRef());
        assertEquals(1, libB.getDependencies().size());
        assertEquals("library-c", libB.getDependencies().get(0).getRef());
        // Test dependency library-c
        Dependency libC = parsedBom.getDependencies().get(2);
        assertEquals("library-c", libC.getRef());
        assertNotNull(libC.getDependencies());
        assertNotNull(libC.getProvides());
        assertEquals("library-d", libC.getProvides().get(0).getRef());
    }

    @Test
    public void schema16_testCompositions() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonXmlBom("/1.6/valid-compositions-1.6.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema16_testVulnerabilities() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonXmlBom("/1.6/valid-vulnerability-1.6.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema15_testEvidence() throws Exception {
        Version version = Version.VERSION_15;
        Bom bom = createCommonXmlBom("/1.5/valid-evidence-1.5_2.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema16_testFormulation() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonXmlBom("/1.6/valid-formulation-1.6.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema16_testCrypto() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonXmlBom("/1.6/valid-cryptography-full-1.6.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema16_testML() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonXmlBom("/1.6/valid-machine-learning-1.6.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    private void assertLicenseInformation(Bom bom, Version version) {

        //First Component
        Component component = bom.getComponents().get(0);
        assertNotNull(component);
        assertNotNull(component.getLicenseChoice());
        assertNotNull(component.getLicenses());
        assertNotNull(component.getLicenses().getLicenses());
        assertFalse(component.getLicenses().getLicenses().isEmpty());
        assertNull(component.getLicenses().getExpression());

        License license1 = component.getLicenses().getLicenses().get(0);
        assertNotNull(license1);
        assertNotNull(license1.getId());
        assertNull(license1.getName());
        if(version.getVersion() >= Version.VERSION_16.getVersion()) {
            assertNotNull(license1.getAcknowledgement());
        } else {
            assertNull(license1.getAcknowledgement());
        }
        assertNotNull(license1.getBomRef());

        License license2 = component.getLicenses().getLicenses().get(1);
        assertNotNull(license2);
        assertNotNull(license2.getName());
        assertNull(license2.getId());
        assertNull(license2.getAcknowledgement());
        assertNull(license2.getBomRef());

        //Second Component
        Component component2 = bom.getComponents().get(1);
        assertNotNull(component2);
        assertNotNull(component2.getLicenseChoice());
        assertNotNull(component2.getLicenses());
        assertNull(component2.getLicenses().getLicenses());
        assertNotNull(component2.getLicenses().getExpression());

        Expression expression = component2.getLicenses().getExpression();
        assertNotNull(expression.getValue());
        if(version.getVersion() >= Version.VERSION_16.getVersion()) {
            assertNotNull(expression.getAcknowledgement());
        } else {
            assertNull(expression.getAcknowledgement());
        }
        assertNotNull(expression.getBomRef());

        //Third Component Evidence
        Component component3 = bom.getComponents().get(2);
        assertNotNull(component3);
        LicenseChoice lcEvidence = component3.getEvidence().getLicenses();
        assertNotNull(lcEvidence);
        assertNotNull(lcEvidence.getLicenses());
        assertFalse(lcEvidence.getLicenses().isEmpty());
        assertNull(lcEvidence.getExpression());

        License license4 = lcEvidence.getLicenses().get(0);
        assertNotNull(license4);
        assertNotNull(license4.getId());
        assertNull(license4.getName());
        assertNull(license4.getAcknowledgement());
        assertNull(license4.getBomRef());
        assertNotNull(license4.getUrl());

        License license5 = lcEvidence.getLicenses().get(1);
        assertNotNull(license5);
        assertNotNull(license5.getId());
        assertNull(license5.getName());
        assertNull(license5.getAcknowledgement());
        assertNull(license5.getBomRef());
        assertNotNull(license5.getUrl());

        //Services
        Service service = bom.getServices().get(0);
        assertNotNull(service);
        LicenseChoice lcService = service.getLicenses();
        assertNotNull(lcService);
        assertNotNull(lcService.getLicenses());
        assertFalse(lcService.getLicenses().isEmpty());
        assertNull(lcService.getExpression());

        License license6 = lcService.getLicenses().get(0);
        assertNotNull(license6);
        assertNull(license6.getId());
        assertNotNull(license6.getName());
        assertNull(license6.getAcknowledgement());
        assertNull(license6.getBomRef());
        assertNull(license6.getUrl());

        License license7 = lcService.getLicenses().get(1);
        assertNotNull(license7);
        assertNull(license7.getId());
        assertNotNull(license7.getName());
        assertNull(license7.getAcknowledgement());
        assertNull(license7.getBomRef());
        assertNull(license7.getUrl());


        //Metadata
        Metadata metadata = bom.getMetadata();
        assertNotNull(metadata);
        assertNotNull(metadata.getLicenseChoice());
        assertNotNull(metadata.getLicenses());
        assertNotNull(metadata.getLicenses().getLicenses());
        assertFalse(metadata.getLicenses().getLicenses().isEmpty());
        assertNull(metadata.getLicenses().getExpression());

        License license8 = metadata.getLicenses().getLicenses().get(0);
        assertNotNull(license8);
        assertNotNull(license8.getId());
        assertNull(license8.getName());
        assertNull(license8.getAcknowledgement());
        assertNull(license8.getBomRef());

        License license9 = metadata.getLicenses().getLicenses().get(1);
        assertNotNull(license9);
        assertNotNull(license9.getName());
        assertNull(license9.getId());
        assertNull(license9.getAcknowledgement());
        assertNull(license9.getBomRef());
    }

    @Test
    public void testIssue408Regression_externalReferenceBom() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonJsonBom("/regression/issue408-external-reference.json");
        assertExternalReferenceInfo(bom);

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void testIssue408Regression_xmlToJson_externalReferenceBom() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonXmlBom("/regression/issue408-external-reference.xml");
        assertExternalReferenceInfo(bom);

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void testServicesMetadata() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonXmlBom("/regression/valid-metadata-tool-no-services.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void testIssue562() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonJsonBom("/regression/issue562.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void testIssue571() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonJsonBom("/regression/issue571.json");

        Component component = new Component();
        component.setName("test");
        component.setVersion("v2");
        component.setType(Type.APPLICATION);
        bom.getMetadata().getToolChoice().getComponents().add(component);

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void testIssue492() throws Exception {
        Version version = Version.VERSION_14;
        Bom bom = createCommonJsonBom("/regression/issue492.json");


        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void testVulnerabilityParsing16_json() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonJsonBom("/1.4/valid-vulnerability-1.4.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        String jsonString = generator.toJsonString();

        assertFalse(jsonString.isEmpty());
        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(jsonString.getBytes(StandardCharsets.UTF_8), version));
    }

    @Test
    public void testVulnerabilityParsing15_json() throws Exception {
        Version version = Version.VERSION_15;
        Bom bom = createCommonJsonBom("/1.4/valid-vulnerability-1.4.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        String jsonString = generator.toJsonString();

        assertFalse(jsonString.isEmpty());
        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(jsonString.getBytes(StandardCharsets.UTF_8), version));
    }

    @Test
    public void testVulnerabilityParsing14_json() throws Exception {
        Version version = Version.VERSION_14;
        Bom bom = createCommonJsonBom("/1.4/valid-vulnerability-1.4.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        String jsonString = generator.toJsonString();

        assertFalse(jsonString.isEmpty());
        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(jsonString.getBytes(StandardCharsets.UTF_8), version));
    }

    @Test
    public void testVulnerabilityParsing16_xml() throws Exception {
        Version version = Version.VERSION_16;
        Bom bom = createCommonXmlBom("/1.4/valid-vulnerability-1.4.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        String jsonString = generator.toJsonString();

        assertFalse(jsonString.isEmpty());
        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(jsonString.getBytes(StandardCharsets.UTF_8), version));
    }

    @Test
    public void testVulnerabilityParsing15_xml() throws Exception {
        Version version = Version.VERSION_15;
        Bom bom = createCommonXmlBom("/1.4/valid-vulnerability-1.4.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        String jsonString = generator.toJsonString();

        assertFalse(jsonString.isEmpty());
        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(jsonString.getBytes(StandardCharsets.UTF_8), version));
    }

    @Test
    public void testVulnerabilityParsing14_xml() throws Exception {
        Version version = Version.VERSION_14;
        Bom bom = createCommonXmlBom("/1.4/valid-vulnerability-1.4.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        String jsonString = generator.toJsonString();

        assertFalse(jsonString.isEmpty());
        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(jsonString.getBytes(StandardCharsets.UTF_8), version));
    }

    // ==================== CycloneDX 1.7 License Tests ====================

    @Test
    public void schema17_testLicenseMixedChoice() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonJsonBom("/1.7/valid-license-choice-1.7.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testLicenseMixedChoice_xml() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonXmlBom("/1.7/valid-license-choice-1.7.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testLicenseExpressionWithText() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonJsonBom("/1.7/valid-license-expression-with-text-1.7.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testLicenseExpressionWithText_xml() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonXmlBom("/1.7/valid-license-expression-with-text-1.7.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testLicenseExpressionWithLicensing() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonJsonBom("/1.7/valid-license-expression-with-licensing-1.7.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testLicenseExpressionWithLicensing_xml() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonXmlBom("/1.7/valid-license-expression-with-licensing-1.7.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testLicenseDeclaredConcludedMix() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonJsonBom("/1.7/valid-license-declared-concluded-mix-1.7.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testLicenseDeclaredConcludedMix_xml() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonXmlBom("/1.7/valid-license-declared-concluded-mix-1.7.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    // ==================== CycloneDX 1.7 Citation Tests ====================

    @Test
    public void schema17_testCitations() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonJsonBom("/1.7/valid-citations-1.7.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testCitations_xml() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonXmlBom("/1.7/valid-citations-1.7.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    // ==================== CycloneDX 1.7 Patent Tests ====================

    @Test
    public void schema17_testPatent() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonJsonBom("/1.7/valid-patent-1.7.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testPatent_xml() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonXmlBom("/1.7/valid-patent-1.7.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    // ==================== CycloneDX 1.7 External Component Tests ====================

    @Test
    public void schema17_testComponentExternalVersionRange() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonJsonBom("/1.7/valid-component-external-with-versionRange.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testComponentExternalVersionRange_xml() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonXmlBom("/1.7/valid-component-external-with-versionRange.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testComponentExternalWithVersion() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonJsonBom("/1.7/valid-component-external-with-version.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testComponentExternalWithVersion_xml() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonXmlBom("/1.7/valid-component-external-with-version.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testComponentExternalWithoutVersion() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonJsonBom("/1.7/valid-component-external-without-version.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testComponentExternalWithoutVersion_xml() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonXmlBom("/1.7/valid-component-external-without-version.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testExternalReferenceProperties() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonJsonBom("/1.7/valid-external-reference-properties-1.7.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testExternalReferenceProperties_xml() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonXmlBom("/1.7/valid-external-reference-properties-1.7.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testMetadataDistribution() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonJsonBom("/1.7/valid-metadata-distribution-1.7.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testMetadataDistribution_xml() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonXmlBom("/1.7/valid-metadata-distribution-1.7.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    // ==================== CycloneDX 1.7 Cryptography Tests ====================

    @Test
    public void schema17_testCryptographyFull() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonJsonBom("/1.7/valid-cryptography-full-1.7.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testCryptographyFull_xml() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonXmlBom("/1.7/valid-cryptography-full-1.7.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testCryptographyCertificateAdvanced() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonJsonBom("/1.7/valid-cryptography-certificate-advanced-1.7.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testCryptographyCertificateAdvanced_xml() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonXmlBom("/1.7/valid-cryptography-certificate-advanced-1.7.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testCryptographyImplementation() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonJsonBom("/1.7/valid-cryptography-implementation-1.7.json");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    @Test
    public void schema17_testCryptographyImplementation_xml() throws Exception {
        Version version = Version.VERSION_17;
        Bom bom = createCommonXmlBom("/1.7/valid-cryptography-implementation-1.7.xml");

        BomJsonGenerator generator = BomGeneratorFactory.createJson(version, bom);
        File loadedFile = writeToFile(generator.toJsonString());

        JsonParser parser = new JsonParser();
        assertTrue(parser.isValid(loadedFile, version));
    }

    private void assertExternalReferenceInfo(Bom bom) {
        assertEquals(3, bom.getExternalReferences().size());
        assertEquals(3, bom.getComponents().get(0).getExternalReferences().size());
    }

    @Test
    public void schema17NullCertificateExtensionSkippedJsonTest() throws Exception {
        CertificateExtension extension = new CertificateExtension();
        extension.setCustomExtensionName("internalTicket");
        BomJsonGenerator generator =
            BomGeneratorFactory.createJson(Version.VERSION_17, createCertificateBom(Arrays.asList(extension, null)));
        JsonNode certificate = generator.toJsonNode().get("components").get(0).get("cryptoProperties").get("certificateProperties");
        assertEquals(1, certificate.get("certificateExtensions").size());
        assertTrue(new JsonParser().isValid(writeToFile(generator.toJsonString()), Version.VERSION_17));
    }

    private static Bom createCertificateBom(List<CertificateExtension> extensions) {
        CertificateProperties certificateProperties = new CertificateProperties();
        certificateProperties.setSubjectName("CN = example.com");
        certificateProperties.setCertificateExtensions(extensions);
        CryptoProperties cryptoProperties = new CryptoProperties();
        cryptoProperties.setAssetType(AssetType.CERTIFICATE);
        cryptoProperties.setCertificateProperties(certificateProperties);
        Component component = new Component();
        component.setType(Component.Type.CRYPTOGRAPHIC_ASSET);
        component.setName("example.com");
        component.setCryptoProperties(cryptoProperties);
        Bom bom = new Bom();
        bom.setComponents(List.of(component));
        return bom;
    }

    private File writeToFile(String jsonString) throws Exception {
        try (FileWriter writer = new FileWriter(tempFile.getAbsolutePath())) {
            writer.write(jsonString);
        }
        return tempFile;
    }

    private Bom createCommonXmlBom(String resource) throws Exception {
        final byte[] bomBytes =
            Objects.requireNonNull(this.getClass().getResourceAsStream(resource)).readAllBytes();
        XmlParser parser = new XmlParser();
        return parser.parse(bomBytes);
    }

    private Bom createCommonJsonBom(String resource) throws Exception {
        final byte[] bomBytes =
            Objects.requireNonNull(this.getClass().getResourceAsStream(resource)).readAllBytes();
        JsonParser parser = new JsonParser();
        return parser.parse(bomBytes);
    }
}
