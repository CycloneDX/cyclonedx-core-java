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
package org.cyclonedx.parsers;

import org.cyclonedx.Version;
import org.cyclonedx.exception.ParseException;
import org.cyclonedx.generators.BomGeneratorFactory;
import org.cyclonedx.generators.xml.BomXmlGenerator;
import org.cyclonedx.model.*;
import org.cyclonedx.model.Bom;
import org.cyclonedx.model.BomReference;
import org.cyclonedx.model.Citation;
import org.cyclonedx.model.Component;
import org.cyclonedx.model.Component.Type;
import org.cyclonedx.model.Dependency;
import org.cyclonedx.model.ExternalReference;
import org.cyclonedx.model.LicenseChoice;
import org.cyclonedx.model.LicenseItem;
import org.cyclonedx.model.LicenseItem.LicenseItemType;
import org.cyclonedx.model.OrganizationalEntity;
import org.cyclonedx.model.Patent;
import org.cyclonedx.model.PatentAssertion;
import org.cyclonedx.model.PatentFamily;
import org.cyclonedx.model.PatentItem;
import org.cyclonedx.model.Pedigree;
import org.cyclonedx.model.TlpClassification;
import org.cyclonedx.model.attestation.Assessor;
import org.cyclonedx.model.attestation.Attestation;
import org.cyclonedx.model.attestation.AttestationMap;
import org.cyclonedx.model.attestation.Claim;
import org.cyclonedx.model.attestation.Confidence;
import org.cyclonedx.model.attestation.Conformance;
import org.cyclonedx.model.attestation.Targets;
import org.cyclonedx.model.attestation.affirmation.Affirmation;
import org.cyclonedx.model.attestation.affirmation.Signatory;
import org.cyclonedx.model.attestation.evidence.Data;
import org.cyclonedx.model.attestation.evidence.Evidence;
import org.cyclonedx.model.component.ModelCard;
import org.cyclonedx.model.component.crypto.AlgorithmProperties;
import org.cyclonedx.model.component.crypto.CertificateExtension;
import org.cyclonedx.model.component.crypto.CertificateProperties;
import org.cyclonedx.model.component.crypto.CertificateState;
import org.cyclonedx.model.component.crypto.CryptoProperties;
import org.cyclonedx.model.component.crypto.RelatedCryptoMaterialProperties;
import org.cyclonedx.model.component.crypto.enums.AssetType;
import org.cyclonedx.model.component.crypto.enums.CertificateLifecycleState;
import org.cyclonedx.model.component.crypto.enums.CertificationLevel;
import org.cyclonedx.model.component.crypto.enums.CommonExtensionName;
import org.cyclonedx.model.component.crypto.enums.CryptoFunction;
import org.cyclonedx.model.component.crypto.enums.ExecutionEnvironment;
import org.cyclonedx.model.component.crypto.enums.ImplementationPlatform;
import org.cyclonedx.model.component.crypto.enums.Mode;
import org.cyclonedx.model.component.crypto.enums.Primitive;
import org.cyclonedx.model.component.crypto.enums.ProtocolType;
import org.cyclonedx.model.component.data.Content;
import org.cyclonedx.model.component.data.DatasetChoice;
import org.cyclonedx.model.component.evidence.Identity;
import org.cyclonedx.model.component.evidence.Method;
import org.cyclonedx.model.component.evidence.Occurrence;
import org.cyclonedx.model.component.modelCard.Considerations;
import org.cyclonedx.model.component.modelCard.ModelParameters;
import org.cyclonedx.model.component.modelCard.consideration.EnvironmentalConsideration;
import org.cyclonedx.model.component.modelCard.consideration.consumption.Activity;
import org.cyclonedx.model.component.modelCard.consideration.consumption.EnergyConsumption;
import org.cyclonedx.model.component.modelCard.consideration.consumption.energy.EnergyProvider;
import org.cyclonedx.model.component.modelCard.consideration.consumption.energy.EnergySource;
import org.cyclonedx.model.component.modelCard.consideration.consumption.energy.Unit;
import org.cyclonedx.model.definition.Level;
import org.cyclonedx.model.definition.Requirement;
import org.cyclonedx.model.definition.Standard;
import org.cyclonedx.model.license.Acknowledgement;
import org.cyclonedx.model.license.Expression;
import org.cyclonedx.model.formulation.Workflow;
import org.cyclonedx.model.formulation.common.InputType;
import org.cyclonedx.model.formulation.common.OutputType;
import org.cyclonedx.model.metadata.ToolInformation;
import org.cyclonedx.model.vulnerability.Rating;
import org.cyclonedx.model.vulnerability.Vulnerability;
import org.cyclonedx.model.vulnerability.Vulnerability10;
import org.cyclonedx.model.license.ExpressionDetail;
import org.cyclonedx.model.license.ExpressionDetailed;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.util.DefaultLocale;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class XmlParserTest
    extends AbstractParserTest
{

    @Test
    public void testValid10Bom() throws Exception {
        final File file = new File(Objects.requireNonNull(this.getClass().getResource("/bom-1.0.xml")).getFile());
        final XmlParser parser = new XmlParser();
        final boolean valid = parser.isValid(file, Version.VERSION_10);
        assertTrue(valid);
    }

    @Test
    public void testValid11Bom() throws Exception {
        final File file = new File(Objects.requireNonNull(this.getClass().getResource("/bom-1.1.xml")).getFile());
        final XmlParser parser = new XmlParser();
        final boolean valid = parser.isValid(file, Version.VERSION_11);
        assertTrue(valid);
    }

    @Test
    public void testValid11BomWithDependencyGraph10() throws Exception {
        final File file = new File(
            Objects.requireNonNull(this.getClass().getResource("/bom-1.1-dependency-graph-1.0.xml")).getFile());
        final XmlParser parser = new XmlParser();
        final boolean valid = parser.isValid(file, Version.VERSION_11);
        assertTrue(valid);
    }

    @Test
    public void testValid11BomWithVulnerability10() throws Exception {
        final File file = new File(
            Objects.requireNonNull(this.getClass().getResource("/bom-1.1-vulnerability-1.0.xml")).getFile());
        final XmlParser parser = new XmlParser();
        final boolean valid = parser.isValid(file, Version.VERSION_11);
        assertTrue(valid);
    }

    @Test
    public void testValid12Bom() throws Exception {
        final File file = new File(Objects.requireNonNull(this.getClass().getResource("/bom-1.2.xml")).getFile());
        final XmlParser parser = new XmlParser();
        final boolean valid = parser.isValid(file, Version.VERSION_12);
        assertTrue(valid);
    }

    @Test
    public void testValid12BomWithUtf8ByteOrderMarker() throws Exception {
        final File file = new File(Objects.requireNonNull(this.getClass().getResource("/bom-1.2-utf8bom.xml")).getFile());
        final XmlParser parser = new XmlParser();
        assertNotNull(parser.parse(file));
        assertNotNull(getXmlBom("bom-1.2-utf8bom.xml"));
        assertTrue(parser.isValid(file, Version.VERSION_12));
    }

    @Test
    public void testValidBomLink() throws Exception {
        final File file = new File(Objects.requireNonNull(this.getClass().getResource("/bom-1.4-bomlink.xml")).getFile());
        final XmlParser parser = new XmlParser();
        Bom bom = parser.parse(file);
        assertTrue(parser.isValid(file, Version.VERSION_14));
        ExternalReference ref = bom.getComponents().get(0).getExternalReferences().get(0);
        assertEquals("bom", ref.getType().getTypeName());
        assertEquals("urn:cdx:f08a6ccd-4dce-4759-bd84-c626675d60a7/1", ref.getUrl());
    }

    @Test
    public void testValid12BomWithPedigree() throws Exception {
        final File file = new File(Objects.requireNonNull(this.getClass().getResource("/bom-1.2-pedigree.xml")).getFile());
        final XmlParser parser = new XmlParser();
        final boolean valid = parser.isValid(file, Version.VERSION_12);
        assertTrue(valid);

        final Bom bom = parser.parse(file);
        testPedigree(bom.getComponents().get(0).getPedigree());
    }

    private void testPedigree(final Pedigree pedigree) {
        assertEquals("sample-library-ancestor", pedigree.getAncestors().getComponents().get(0).getName());
        assertEquals("sample-library-descendant", pedigree.getDescendants().getComponents().get(0).getName());
        assertEquals("sample-library-variant", pedigree.getVariants().getComponents().get(0).getName());
    }

    @Test
    public void testValid12BomWithPedigreeWithPatches() throws Exception {
        final File file = new File(Objects.requireNonNull(this.getClass().getResource("/bom-1.2-pedigree-example.xml")).getFile());
        final XmlParser parser = new XmlParser();
        final boolean valid = parser.isValid(file, Version.VERSION_12);
        assertTrue(valid);

        final Bom bom = parser.parse(file);
        testPedigreeFromExample(bom.getComponents().get(0).getPedigree());
    }

    private void testPedigreeFromExample(final Pedigree pedigree) {
        assertEquals(2, pedigree.getPatches().size());
        assertEquals(2, pedigree.getPatches().get(1).getResolves().size());
    }

    @Test
    public void testValid12BomWithMetadataPedigree() throws Exception {
        final File file = new File(Objects.requireNonNull(this.getClass().getResource("/bom-1.2-metadata-pedigree.xml")).getFile());
        final XmlParser parser = new XmlParser();
        final boolean valid = parser.isValid(file, Version.VERSION_12);
        assertTrue(valid);

        final Bom bom = parser.parse(file);
        Pedigree pedigree = bom.getMetadata().getComponent().getPedigree();
        assertEquals(2, pedigree.getAncestors().getComponents().size());
        assertEquals(1, pedigree.getDescendants().getComponents().size());
        assertEquals(0, pedigree.getVariants().getComponents().size());
    }

    @Test
    public void testParsedObjects10Bom() throws Exception {
        final Bom bom = getXmlBom("bom-1.0.xml");
        assertEquals(1, bom.getComponents().size());
        assertEquals("1.0", bom.getSpecVersion());
        assertEquals(1, bom.getVersion());
        final List<Component> components = bom.getComponents();
        assertEquals(1, components.size());
        Component c1 = components.get(0);
        assertEquals("org.example", c1.getGroup());
        assertEquals("1.0.0", c1.getVersion());
        assertEquals(Component.Type.APPLICATION, c1.getType());
        assertEquals("2342c2eaf1feb9a80195dbaddf2ebaa3", c1.getHashes().get(0).getValue());
        assertEquals("68b78babe00a053f9e35ec6a2d9080f5b90122b0", c1.getHashes().get(1).getValue());
        assertEquals("708f1f53b41f11f02d12a11b1a38d2905d47b099afc71a0f1124ef8582ec7313", c1.getHashes().get(2).getValue());
        assertEquals("387b7ae16b9cae45f830671541539bf544202faae5aac544a93b7b0a04f5f846fa2f4e81ef3f1677e13aed7496408a441f5657ab6d54423e56bf6f38da124aef", c1.getHashes().get(3).getValue());
        assertEquals("cpe:/a:example:myapplication:1.0.0", c1.getCpe());
        assertEquals("pkg:maven/com.example/myapplication@1.0.0?packaging=war", c1.getPurl());
        assertEquals("An example application", c1.getDescription());
        assertEquals("Copyright Example Inc. All rights reserved.", c1.getCopyright());
        assertEquals("Apache-2.0", c1.getLicenseChoice().getLicenses().get(0).getId());
        assertEquals("Apache-2.0", c1.getLicenses().getLicenses().get(0).getId());
        assertEquals(2, c1.getComponents().size());
    }

    @Test
    public void testParsedObjects11Bom() throws Exception {
        final Bom bom = getXmlBom("bom-1.1.xml");
        assertEquals(3, bom.getComponents().size());
        assertEquals("1.1", bom.getSpecVersion());
        assertEquals(1, bom.getVersion());
        final List<Component> components = bom.getComponents();
        assertEquals(3, components.size());
        Component c1 = components.get(0);
        Component c2 = components.get(1);
        assertEquals("Acme Inc", c1.getPublisher());
        assertEquals("com.acme", c1.getGroup());
        assertEquals("tomcat-catalina", c1.getName());
        assertEquals("9.0.14", c1.getVersion());
        assertEquals("Modified version of Apache Catalina", c1.getDescription());
        assertEquals(Component.Type.APPLICATION, c1.getType());
        assertEquals("required", c1.getScope().getScopeName());
        assertEquals("3942447fac867ae5cdb3229b658f4d48", c1.getHashes().get(0).getValue());
        assertEquals("e6b1000b94e835ffd37f4c6dcbdad43f4b48a02a", c1.getHashes().get(1).getValue());
        assertEquals("f498a8ff2dd007e29c2074f5e4b01a9a01775c3ff3aeaf6906ea503bc5791b7b", c1.getHashes().get(2).getValue());
        assertEquals("e8f33e424f3f4ed6db76a482fde1a5298970e442c531729119e37991884bdffab4f9426b7ee11fccd074eeda0634d71697d6f88a460dce0ac8d627a29f7d1282", c1.getHashes().get(3).getValue());
        assertEquals("pkg:maven/com.acme/tomcat-catalina@9.0.14?packaging=jar", c1.getPurl());
        assertEquals("Apache-2.0", c1.getLicenseChoice().getLicenses().get(0).getId());
        assertTrue(c1.getLicenseChoice().getLicenses().get(0).getAttachmentText().getText().startsWith("CiAgICA"));
        assertEquals("text/plain", c1.getLicenseChoice().getLicenses().get(0).getAttachmentText().getContentType());
        assertEquals("base64", c1.getLicenseChoice().getLicenses().get(0).getAttachmentText().getEncoding());
        assertNotNull(c1.getPedigree());

        assertEquals(1, c1.getPedigree().getAncestors().getComponents().size());
        assertNull(c1.getPedigree().getDescendants());
        assertNull(c1.getPedigree().getVariants());
        assertEquals(1, c1.getPedigree().getCommits().size());
        assertEquals("7638417db6d59f3c431d3e1f261cc637155684cd", c1.getPedigree().getCommits().get(0).getUid());
        assertEquals("https://location/to/7638417db6d59f3c431d3e1f261cc637155684cd", c1.getPedigree().getCommits().get(0).getUrl());
        assertEquals("John Doe", c1.getPedigree().getCommits().get(0).getAuthor().getName());
        assertEquals("john.doe@example.com", c1.getPedigree().getCommits().get(0).getAuthor().getEmail());
        assertNotNull(c1.getPedigree().getCommits().get(0).getAuthor().getTimestamp());
        assertEquals("Jane Doe", c1.getPedigree().getCommits().get(0).getCommitter().getName());
        assertEquals("jane.doe@example.com", c1.getPedigree().getCommits().get(0).getCommitter().getEmail());
        assertNotNull(c1.getPedigree().getCommits().get(0).getCommitter().getTimestamp());
        assertEquals("Initial commit", c1.getPedigree().getCommits().get(0).getMessage());
        assertEquals("Commentary here", c1.getPedigree().getNotes());
        assertEquals("EPL-2.0 OR GPL-2.0-with-classpath-exception", c2.getLicenseChoice().getExpression().getValue());
    }

    @Test
    public void testParsedObjects11BomWithDependencyGraph10() throws Exception {
        final Bom bom = getXmlBom("bom-1.1-dependency-graph-1.0.xml");

        assertEquals(3, bom.getComponents().size());
        assertEquals("1.1", bom.getSpecVersion());
        assertEquals(1, bom.getVersion());
        final List<Component> components = bom.getComponents();
        assertEquals(3, components.size());
        Component c1 = components.get(0);
        //Component c2 = components.get(1);
        assertEquals("org.example.acme", c1.getGroup());
        assertEquals("web-framework", c1.getName());
        assertEquals("1.0.0", c1.getVersion());
        assertEquals(Component.Type.FRAMEWORK, c1.getType());
        assertEquals("pkg:maven/org.example.acme/web-framework@1.0.0", c1.getPurl());
        assertEquals(3, bom.getDependencies().size());
        Dependency d1 = bom.getDependencies().get(0);
        Dependency d2 = bom.getDependencies().get(1);
        Dependency d3 = bom.getDependencies().get(2);
        assertNotNull(d1);
        assertEquals("pkg:maven/org.example.acme/web-framework@1.0.0", d1.getRef());
        assertEquals(2, d1.getDependencies().size());
        Dependency d11 = d1.getDependencies().get(0);
        assertEquals("pkg:maven/org.example.acme/common-util@3.0.0", d11.getRef());
        assertNull(d11.getDependencies());
        assertEquals(1, d2.getDependencies().size());
        assertNull(d3.getDependencies());
    }

    @Test
    public void testParsedObjects12Bom() throws Exception {
        final Bom bom = getXmlBom("bom-1.2.xml");

        assertMetadata(bom, Version.VERSION_12);

        final List<Component> components = bom.getComponents();

        // Assertions for bom.components
        assertComponent(components.get(0), Component.Type.APPLICATION, "pkg:maven/com.acme/tomcat-catalina@9.0.14?packaging=jar");

        assertServices(bom, Version.VERSION_12);

        // Assertions for bom.dependencies
        assertEquals(1, bom.getDependencies().size());
        Dependency d1 = bom.getDependencies().get(0);
        assertNotNull(d1);
        assertEquals("acme-app", d1.getRef());
        assertEquals(2, d1.getDependencies().size());
        Dependency d11 = d1.getDependencies().get(0);
        assertEquals("pkg:maven/org.acme/web-framework@1.0.0", d11.getRef());
        assertNull(d11.getDependencies());
    }

    @Test
    public void testParsedObjects13Bom() throws Exception {
        final Bom bom = getXmlBom("bom-1.3.xml");

        assertMetadata(bom, Version.VERSION_13);

        final List<Component> components = bom.getComponents();
        assertEquals(3, components.size());

        assertComponent(components.get(0), Component.Type.APPLICATION, "pkg:maven/com.acme/tomcat-catalina@9.0.14?packaging=jar");

        assertServices(bom, Version.VERSION_13);

        // Assertions for bom.dependencies
        assertEquals(1, bom.getDependencies().size());
        Dependency d1 = bom.getDependencies().get(0);
        assertNotNull(d1);
        assertEquals("acme-app", d1.getRef());
        assertEquals(2, d1.getDependencies().size());
        Dependency d11 = d1.getDependencies().get(0);
        assertEquals("pkg:maven/org.acme/web-framework@1.0.0", d11.getRef());
        assertNull(d11.getDependencies());
    }

    @Test
    public void testParsedObjects14Bom() throws Exception {
        final Bom bom = getXmlBom("bom-1.4.xml");

        assertCommonBomProperties(bom, Version.VERSION_14);

        assertMetadata(bom.getMetadata(), Version.VERSION_14);
        assertComponent(bom, Version.VERSION_14);
        assertServices(bom, Version.VERSION_14);
        assertCompositions(bom, Version.VERSION_14);
        assertVulnerabilities(bom, Version.VERSION_14);

        // Dependencies
        assertEquals(1, bom.getDependencies().size());
        Dependency d1 = bom.getDependencies().get(0);
        assertNotNull(d1);
        assertEquals("pkg:maven/com.acme/jackson-databind@2.9.4", d1.getRef());

        //Assert Bom Properties
        assertNull(bom.getProperties());

        //Assert Annotations
        assertAnnotations(bom, Version.VERSION_14);
        //Assert Formulation
        assertFormulation(bom, Version.VERSION_14);
    }

    @Test
    public void testParsedObjects15Bom() throws Exception {
        final Bom bom = getXmlBom("bom-1.5.xml");

        assertCommonBomProperties(bom, Version.VERSION_15);

        assertMetadata(bom.getMetadata(), Version.VERSION_15);
        assertComponent(bom, Version.VERSION_15);
        assertServices(bom, Version.VERSION_15);
        assertCompositions(bom, Version.VERSION_15);
        assertVulnerabilities(bom, Version.VERSION_15);

        // Dependencies
        assertEquals(1, bom.getDependencies().size());
        Dependency d1 = bom.getDependencies().get(0);
        assertNotNull(d1);
        assertEquals("pkg:maven/com.acme/jackson-databind@2.9.4", d1.getRef());

        //Assert Bom Properties
        assertEquals(bom.getProperties().size(), 1);

        //Assert Annotations
        assertAnnotations(bom, Version.VERSION_15);
        //Assert Formulation
        assertFormulation(bom, Version.VERSION_15);
    }

    @Test
    public void testParsedObjects15Bom_validTools() throws Exception {
        final Bom bom = getXmlBom("1.5/valid-metadata-tool-1.5.xml");
        assertCommonBomProperties(bom, Version.VERSION_15);
        assertMetadata_validTools(bom.getMetadata());
    }

    @Test
    public void testParsedObjects14Bom_WithVulnsExtension() throws Exception {
        final Bom bom = getXmlBom("valid-ext-vulnerability-1.4.xml");

        assertEquals("1.4", bom.getSpecVersion());
        assertEquals(1, bom.getVersion());
        assertNull(bom.getVulnerabilities());
    }

    @Test
    public void testIssue336Regression() throws Exception {
        final Bom bom = getXmlBom("regression/issue336.xml");
        assertEquals("foo", bom.getMetadata().getComponent().getProperties().get(0).getName());
        assertEquals("bar", bom.getMetadata().getComponent().getProperties().get(0).getValue());
    }

    @Test
    public void testIssue338RegressionWithSingleTool() throws Exception {
        final Bom bom = getXmlBom("regression/issue338-single-tool.xml");
        assertEquals("acme-tool-a", bom.getMetadata().getTools().get(0).getName());
    }

    @Test
    public void testIssue338RegressionWithMultipleTools() throws Exception {
        final Bom bom = getXmlBom("regression/issue338-multiple-tools.xml");
        assertEquals("acme-tool-a", bom.getMetadata().getTools().get(0).getName());
        assertEquals("acme-tool-b", bom.getMetadata().getTools().get(1).getName());
    }

    @Test
    public void testIssue343Regression() throws Exception {
        final Bom bom = getXmlBom("regression/issue343-empty-hashes.xml");
        assertEquals(0, bom.getComponents().get(0).getHashes().size());
    }

    @Test
    public void schema16_license_id_acknowledgement() throws Exception {
        final Bom bom = getXmlBom("1.6/valid-license-id-1.6.xml");

        assertAck(bom);
    }

    @Test
    public void schema16_license_expression_acknowledgement() throws Exception {
        final Bom bom = getXmlBom("1.6/valid-license-expression-1.6.xml");

        assertNotNull(bom.getComponents());
        LicenseChoice lc = bom.getComponents().get(0).getLicenses();
        assertNotNull(lc.getExpression());

        Expression expression = lc.getExpression();
        assertEquals("EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0", expression.getValue());
        assertEquals("my-license", expression.getBomRef());
        assertEquals(Acknowledgement.DECLARED, expression.getAcknowledgement());
    }

    @Test
    public void schema17_license_mixed_choice() throws Exception {
        final Bom bom = getXmlBom("1.7/valid-license-choice-1.7.xml");

        assertNotNull(bom.getComponents());
        Component component = bom.getComponents().get(0);
        LicenseChoice lc = component.getLicenses();
        assertNotNull(lc);
        assertNotNull(lc.getItems());
        assertEquals(4, lc.getItems().size());

        // First item: license with id
        assertNotNull(lc.getItems().get(0).getLicense());
        assertEquals("Apache-2.0", lc.getItems().get(0).getLicense().getId());

        // Second item: expression
        assertNotNull(lc.getItems().get(1).getExpression());
        assertEquals("EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0", lc.getItems().get(1).getExpression().getValue());

        // Third item: license with name and text
        assertNotNull(lc.getItems().get(2).getLicense());
        assertEquals("My Own License", lc.getItems().get(2).getLicense().getName());
        assertNotNull(lc.getItems().get(2).getLicense().getAttachmentText());
        assertTrue(lc.getItems().get(2).getLicense().getAttachmentText().getText().contains("Lorem ipsum"));

        // Fourth item: expression-detailed
        assertNotNull(lc.getItems().get(3).getExpressionDetailed());
        ExpressionDetailed ed = lc.getItems().get(3).getExpressionDetailed();
        assertEquals("LicenseRef-MIT-Style-2", ed.getExpression());
        assertNotNull(ed.getExpressionDetails());
        assertEquals(1, ed.getExpressionDetails().size());
        assertEquals("LicenseRef-MIT-Style-2", ed.getExpressionDetails().get(0).getLicenseIdentifier());
        assertEquals("https://example.com/license", ed.getExpressionDetails().get(0).getUrl());
    }

    @Test
    public void schema17_license_expression_detailed_with_text() throws Exception {
        final Bom bom = getXmlBom("1.7/valid-license-expression-with-text-1.7.xml");

        assertNotNull(bom.getComponents());
        Component component = bom.getComponents().get(0);
        LicenseChoice lc = component.getLicenses();
        assertNotNull(lc);
        assertNotNull(lc.getItems());
        assertEquals(1, lc.getItems().size());

        ExpressionDetailed ed = lc.getItems().get(0).getExpressionDetailed();
        assertNotNull(ed);
        assertEquals("LicenseRef-my-custom-license AND (EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0) AND MIT", ed.getExpression());
        assertEquals("my-application-license", ed.getBomRef());
        assertEquals(Acknowledgement.DECLARED, ed.getAcknowledgement());

        assertNotNull(ed.getExpressionDetails());
        assertEquals(5, ed.getExpressionDetails().size());

        // First detail: LicenseRef-my-custom-license
        ExpressionDetail detail0 = ed.getExpressionDetails().get(0);
        assertEquals("LicenseRef-my-custom-license", detail0.getLicenseIdentifier());
        assertNotNull(detail0.getText());
        assertTrue(detail0.getText().getText().contains("Lorem ipsum"));
        assertEquals("https://my-application.example.com/license.txt", detail0.getUrl());

        // Second detail: EPL-2.0
        ExpressionDetail detail1 = ed.getExpressionDetails().get(1);
        assertEquals("EPL-2.0", detail1.getLicenseIdentifier());
        assertNotNull(detail1.getText());
        assertTrue(detail1.getText().getText().contains("Eclipse Public License"));

        // Third detail: GPL-2.0 WITH Classpath-exception-2.0
        ExpressionDetail detail2 = ed.getExpressionDetails().get(2);
        assertEquals("GPL-2.0 WITH Classpath-exception-2.0", detail2.getLicenseIdentifier());
        assertNotNull(detail2.getText());

        assertTrue(detail2.getText().getText().contains("GNU GENERAL PUBLIC LICENSE"));
        assertEquals("text/plain", detail2.getText().getContentType());

        // Fourth detail: MIT (component B)
        ExpressionDetail detail3 = ed.getExpressionDetails().get(3);
        assertEquals("MIT", detail3.getLicenseIdentifier());
        assertEquals("LicenseDetails-component-B", detail3.getBomRef());
        assertNotNull(detail3.getText());
        assertTrue(detail3.getText().getText().contains("Component-B-Creators Inc"));

        // Fifth detail: MIT (component C)
        ExpressionDetail detail4 = ed.getExpressionDetails().get(4);
        assertEquals("MIT", detail4.getLicenseIdentifier());
        assertEquals("LicenseDetails-component-C", detail4.getBomRef());
        assertNotNull(detail4.getText());
        assertTrue(detail4.getText().getText().contains("Component-C-Creators Org"));
    }

    @Test
    public void schema17_license_expression_detailed_with_licensing() throws Exception {
        final Bom bom = getXmlBom("1.7/valid-license-expression-with-licensing-1.7.xml");

        assertNotNull(bom.getComponents());
        Component component = bom.getComponents().get(0);
        LicenseChoice lc = component.getLicenses();
        assertNotNull(lc);
        assertNotNull(lc.getItems());
        assertEquals(1, lc.getItems().size());

        ExpressionDetailed ed = lc.getItems().get(0).getExpressionDetailed();
        assertNotNull(ed);
        assertEquals("LicenseRef-AcmeCommercialLicense", ed.getExpression());
        assertEquals("acme-license-1", ed.getBomRef());

        assertNotNull(ed.getLicensing());
        assertNotNull(ed.getLicensing().getAltIds());
        assertEquals(2, ed.getLicensing().getAltIds().size());
        assertTrue(ed.getLicensing().getAltIds().contains("acme"));
        assertTrue(ed.getLicensing().getAltIds().contains("acme-license"));

        assertNotNull(ed.getLicensing().getLicensor());
        assertNotNull(ed.getLicensing().getLicensor().getOrganization());
        assertEquals("Acme Inc", ed.getLicensing().getLicensor().getOrganization().getName());

        assertNotNull(ed.getLicensing().getLicensee());
        assertNotNull(ed.getLicensing().getLicensee().getOrganization());
        assertEquals("Example Co.", ed.getLicensing().getLicensee().getOrganization().getName());

        assertNotNull(ed.getLicensing().getPurchaser());
        assertNotNull(ed.getLicensing().getPurchaser().getIndividual());
        assertEquals("Samantha Wright", ed.getLicensing().getPurchaser().getIndividual().getName());

        assertEquals("PO-12345", ed.getLicensing().getPurchaseOrder());

        assertNotNull(ed.getLicensing().getLicenseTypes());
        assertEquals(1, ed.getLicensing().getLicenseTypes().size());
    }

    @Test
    public void schema17_license_declared_concluded_mix() throws Exception {
        final Bom bom = getXmlBom("1.7/valid-license-declared-concluded-mix-1.7.xml");

        assertNotNull(bom.getComponents());
        assertEquals(5, bom.getComponents().size());

        // Situation A: Multiple declared licenses + concluded expression
        Component sitA = bom.getComponents().get(0);
        assertEquals("situation-A", sitA.getName());
        LicenseChoice lcA = sitA.getLicenses();
        assertNotNull(lcA);
        assertNotNull(lcA.getItems());
        assertEquals(4, lcA.getItems().size());
        // 3 declared licenses
        assertNotNull(lcA.getItems().get(0).getLicense());
        assertEquals("MIT", lcA.getItems().get(0).getLicense().getId());
        assertEquals(Acknowledgement.DECLARED, lcA.getItems().get(0).getLicense().getAcknowledgement());
        assertNotNull(lcA.getItems().get(1).getLicense());
        assertEquals("PostgreSQL", lcA.getItems().get(1).getLicense().getId());
        assertNotNull(lcA.getItems().get(2).getLicense());
        assertEquals("Apache Software License", lcA.getItems().get(2).getLicense().getName());
        // 1 concluded expression
        assertNotNull(lcA.getItems().get(3).getExpression());
        assertEquals(Acknowledgement.CONCLUDED, lcA.getItems().get(3).getExpression().getAcknowledgement());

        // Situation B: declared expression + concluded expression
        Component sitB = bom.getComponents().get(1);
        assertEquals("situation-B", sitB.getName());
        LicenseChoice lcB = sitB.getLicenses();
        assertNotNull(lcB);
        assertNotNull(lcB.getItems());
        assertEquals(2, lcB.getItems().size());
        assertNotNull(lcB.getItems().get(0).getExpression());
        assertEquals(Acknowledgement.DECLARED, lcB.getItems().get(0).getExpression().getAcknowledgement());
        assertNotNull(lcB.getItems().get(1).getExpression());
        assertEquals(Acknowledgement.CONCLUDED, lcB.getItems().get(1).getExpression().getAcknowledgement());

        // Situation C: declared expression + concluded license ID
        Component sitC = bom.getComponents().get(2);
        assertEquals("situation-C", sitC.getName());
        LicenseChoice lcC = sitC.getLicenses();
        assertNotNull(lcC);
        assertNotNull(lcC.getItems());
        assertEquals(2, lcC.getItems().size());
        assertNotNull(lcC.getItems().get(0).getExpression());
        assertEquals(Acknowledgement.DECLARED, lcC.getItems().get(0).getExpression().getAcknowledgement());
        assertNotNull(lcC.getItems().get(1).getLicense());
        assertEquals("GPL-3.0-only", lcC.getItems().get(1).getLicense().getId());
        assertEquals(Acknowledgement.CONCLUDED, lcC.getItems().get(1).getLicense().getAcknowledgement());

        // Situation D: declared expression-detailed with texts + concluded license with text
        Component sitD = bom.getComponents().get(3);
        assertEquals("situation-D", sitD.getName());
        LicenseChoice lcD = sitD.getLicenses();
        assertNotNull(lcD);
        assertNotNull(lcD.getItems());
        assertEquals(2, lcD.getItems().size());
        assertNotNull(lcD.getItems().get(0).getExpressionDetailed());
        ExpressionDetailed edD = lcD.getItems().get(0).getExpressionDetailed();
        assertEquals("GPL-3.0-or-later OR GPL-2.0", edD.getExpression());
        assertEquals(Acknowledgement.DECLARED, edD.getAcknowledgement());
        assertNotNull(edD.getExpressionDetails());
        assertEquals(2, edD.getExpressionDetails().size());
        assertNotNull(lcD.getItems().get(1).getLicense());
        assertEquals(Acknowledgement.CONCLUDED, lcD.getItems().get(1).getLicense().getAcknowledgement());

        // Situation E: declared licenses with URLs + concluded expression-detailed with URLs
        Component sitE = bom.getComponents().get(4);
        assertEquals("situation-E", sitE.getName());
        LicenseChoice lcE = sitE.getLicenses();
        assertNotNull(lcE);
        assertNotNull(lcE.getItems());
        assertEquals(4, lcE.getItems().size());
        // 3 declared licenses with URLs
        assertNotNull(lcE.getItems().get(0).getLicense());
        assertEquals("https://example.com/licenses/MIT", lcE.getItems().get(0).getLicense().getUrl());
        // 1 concluded expression-detailed with URLs
        assertNotNull(lcE.getItems().get(3).getExpressionDetailed());
        ExpressionDetailed edE = lcE.getItems().get(3).getExpressionDetailed();
        assertEquals(Acknowledgement.CONCLUDED, edE.getAcknowledgement());
        assertNotNull(edE.getExpressionDetails());
        assertEquals(3, edE.getExpressionDetails().size());
        assertEquals("https://example.com/licenses/MIT", edE.getExpressionDetails().get(0).getUrl());
    }

    @Test
    public void schema17_license_backward_compat_getLicenses() throws Exception {
        final Bom bom = getXmlBom("1.7/valid-license-choice-1.7.xml");

        Component component = bom.getComponents().get(0);
        LicenseChoice lc = component.getLicenses();

        // Deprecated getLicenses() should still return only License items
        assertNotNull(lc.getLicenses());
        assertEquals(2, lc.getLicenses().size());
        assertEquals("Apache-2.0", lc.getLicenses().get(0).getId());
        assertEquals("My Own License", lc.getLicenses().get(1).getName());

        // Deprecated getExpression() should return the first expression
        assertNotNull(lc.getExpression());
        assertEquals("EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0", lc.getExpression().getValue());

        // getExpressionDetailed() should return the first expression-detailed
        assertNotNull(lc.getExpressionDetailed());
        assertEquals("LicenseRef-MIT-Style-2", lc.getExpressionDetailed().getExpression());
    }

    @Test
    public void schema16_ml_considerations() throws Exception {
        final Bom bom = getXmlBom("1.6/valid-machine-learning-considerations-env-1.6.xml");

        assertNotNull(bom.getComponents());
        ModelCard mc = bom.getComponents().get(0).getModelCard();
        assertNotNull(mc);

        Considerations considerations = mc.getConsiderations();
        assertNotNull(considerations);

        EnvironmentalConsideration ec = considerations.getEnvironmentalConsiderations();
        assertNotNull(ec);

        assertEquals(1, ec.getEnergyConsumptions().size());

        EnergyConsumption eec = ec.getEnergyConsumptions().get(0);

        assertEquals(Activity.TRAINING, eec.getActivity());
        assertEquals(Unit.KWH, eec.getActivityEnergyCost().getUnit());
        assertEquals(0.4, eec.getActivityEnergyCost().getValue());
        assertEquals(org.cyclonedx.model.component.modelCard.consideration.consumption.co2.Unit.TCO2EQ,
            eec.getCo2CostEquivalent().getUnit());
        assertEquals(31.22, eec.getCo2CostEquivalent().getValue());
        assertEquals(org.cyclonedx.model.component.modelCard.consideration.consumption.co2.Unit.TCO2EQ,
            eec.getCo2CostOffset().getUnit());
        assertEquals(31.22, eec.getCo2CostOffset().getValue());

        assertNull(eec.getProperties());
        assertEquals(1, eec.getEnergyProviders().size());

        EnergyProvider ep = eec.getEnergyProviders().get(0);

        assertEquals("Meta data-center, US-East", ep.getDescription());
        assertNull(ep.getExternalReferences());
        assertNull(ep.getBomRef());
        assertNotNull(ep.getOrganization());

        assertEquals(EnergySource.NATURAL_GAS, ep.getEnergySource());

        assertEquals(0.4, ep.getEnergyProvided().getValue());
        assertEquals(Unit.KWH, ep.getEnergyProvided().getUnit());

        assertNull(ep.getOrganization().getAddress().getBomRef());
        assertEquals("United States", ep.getOrganization().getAddress().getCountry());
        assertEquals("Newark", ep.getOrganization().getAddress().getLocality());
        assertNull(ep.getOrganization().getAddress().getStreetAddress());
        assertNull(ep.getOrganization().getAddress().getPostalCode());
        assertNull(ep.getOrganization().getAddress().getPostOfficeBoxNumber());
        assertEquals("New Jersey", ep.getOrganization().getAddress().getRegion());
        assertNull(eec.getProperties());
    }

    @Test
    public void schema16_ml_content() throws Exception {
        final Bom bom = getXmlBom("1.6/valid-machine-learning-1.6.xml");

        assertNotNull(bom.getComponents());
        ModelCard mc = bom.getComponents().get(0).getModelCard();
        assertNotNull(mc);

        ModelParameters mp = mc.getModelParameters();
        assertNotNull(mp);

        Content content = mp.getDatasets().get(0).getComponentData().getContents();
        assertNotNull(content);

        assertEquals(2, content.getProperties().size());

        assertThat(mc.getConsiderations().getEthicalConsiderations())
                .extracting("name", "mitigationStrategy")
                .containsExactly(tuple("The name of the risk", "Strategy used to address this risk"));
    }

    @Test
    public void schema16_component_identifiers() throws Exception {
        final Bom bom = getXmlBom("1.6/valid-component-identifiers-1.6.xml");

        assertIdentifiers(bom);
    }

    @Test
    public void schema16_tags() throws Exception {
        final Bom bom = getXmlBom("1.6/valid-tags-1.6.xml");
        assertTags(bom);
    }

    @Test
    public void schema16_manufacture() throws Exception {
        final Bom bom = getXmlBom("1.6/valid-metadata-manufacture-1.6.xml");

        assertNotNull(bom.getMetadata());
        OrganizationalEntity manufacture = bom.getMetadata().getManufacture();
        assertNotNull(manufacture);
        assertManufacturerMetadata(manufacture, Version.VERSION_16, true);
    }

    @Test
    public void schema16_manufacturer() throws Exception {
        final Bom bom = getXmlBom("1.6/valid-metadata-manufacturer-1.6.xml");

        assertNotNull(bom.getMetadata());
        OrganizationalEntity manufacturer = bom.getMetadata().getManufacturer();
        assertNotNull(manufacturer);
        assertManufacturerMetadata(manufacturer, Version.VERSION_16, false);
    }

    @Test
    public void schema16_evidence() throws Exception {
        final Bom bom = getXmlBom("1.6/valid-evidence-1.6.xml");

        List<Identity> identities = bom.getComponents().get(1).getEvidence().getIdentities();
        assertEquals(3, identities.size());
        List<String> list = identities.stream().map(Identity::getConcludedValue).collect(Collectors.toList());
        assertTrue(list.containsAll(Arrays.asList("com.example", "example-project", "1.0.0")));
    }

    @Test
    public void schema16_attestation_standard() throws Exception {
        final Bom bom = getXmlBom("1.6/valid-standard-1.6.xml");

        assertNotNull(bom.getDefinitions());
        List<Standard> standards = bom.getDefinitions().getStandards();
        assertEquals(1, standards.size());

        Standard standard = standards.get(0);
        assertEquals("standard-1", standard.getBomRef());
        assertEquals("Description here", standard.getDescription());
        assertEquals("Sample Standard", standard.getName());
        assertEquals("Acme Inc", standard.getOwner());
        assertEquals("1.0.0", standard.getVersion());

        //Requirements
        assertEquals(3, standard.getRequirements().size());
        Requirement requirement = standard.getRequirements().get(2);
        assertEquals("requirement-1.1.1", requirement.getBomRef());
        assertEquals("Text of the requirement here", requirement.getText());
        assertEquals("v1.1.1", requirement.getIdentifier());
        assertEquals("requirement-1.1", requirement.getParent());
        assertEquals("Supplemental text here", requirement.getDescriptions().get(0));
        assertEquals(1, requirement.getOpenCre().size());
        assertNull(requirement.getExternalReferences());
        assertNull(requirement.getProperties());
        assertNull(requirement.getTitle());

        //Levels
        assertEquals(3, standard.getLevels().size());
        Level level = standard.getLevels().get(0);
        assertEquals("Level 1", level.getIdentifier());
        assertEquals("Description here", level.getDescription());
        assertEquals("level-1", level.getBomRef());
        assertNull(level.getTitle());
        assertEquals(1, level.getRequirements().size());
        assertEquals("requirement-1.1.1", level.getRequirements().get(0));

        assertNull(standard.getSignature());
    }

    @Test
    public void schema16_attestation() throws Exception {
        final Bom bom = getXmlBom("1.6/valid-attestation-1.6.xml");

        assertNotNull(bom.getDeclarations());

        //Assessors
        List<Assessor> assessors = bom.getDeclarations().getAssessors();
        assertEquals(1, assessors.size());

        Assessor assessor = assessors.get(0);
        assertEquals(true, assessor.getThirdParty());
        assertEquals("Assessors Inc", assessor.getOrganization().getName());
        assertEquals("assessor-1", assessor.getBomRef());

        //Attestations
        List<Attestation> attestations = bom.getDeclarations().getAttestations();
        assertEquals(1, attestations.size());

        Attestation attestation = attestations.get(0);
        assertEquals("Attestation summary here", attestation.getSummary());
        assertEquals("assessor-1", attestation.getAssessor());
        assertEquals(1, attestation.getMap().size());

        AttestationMap map = attestation.getMap().get(0);
        assertEquals("requirement-1", map.getRequirement());
        assertEquals("claim-1", map.getClaims().get(0));
        assertEquals("counterClaim-1", map.getCounterClaims().get(0));

        Conformance conformance = map.getConformance();
        assertEquals(0.8, conformance.getScore());
        assertEquals("Conformance rationale here", conformance.getRationale());
        assertEquals("mitigationStrategy-1", conformance.getMitigationStrategies().get(0));

        Confidence confidence = map.getConfidence();
        assertEquals(1.0, confidence.getScore());
        assertEquals("Confidence rationale here", confidence.getRationale());

        //Claims
        List<Claim> claims = bom.getDeclarations().getClaims();
        assertEquals(1, claims.size());

        Claim claim = claims.get(0);
        assertEquals("claim-1", claim.getBomRef());
        assertEquals("Confidence rationale here", confidence.getRationale());
        assertEquals("acme-inc", claim.getTarget());
        assertEquals("Predicate here", claim.getPredicate());
        assertEquals("Reasoning here", claim.getReasoning());
        assertEquals("evidence-1", claim.getEvidence().get(0));
        assertEquals("counterEvidence-1", claim.getCounterEvidence().get(0));
        assertEquals("mitigationStrategy-1", claim.getMitigationStrategies().get(0));

        ExternalReference er = claim.getExternalReferences().get(0);
        assertEquals("https://alm.example.com", er.getUrl());
        assertEquals(ExternalReference.Type.ISSUE_TRACKER, er.getType());

        //Evidence
        List<Evidence> evidences = bom.getDeclarations().getEvidence();
        assertEquals(3, evidences.size());

        Evidence evidence = evidences.get(0);
        assertEquals("evidence-1", evidence.getBomRef());
        assertEquals("internal.com.acme.someProperty", evidence.getPropertyName());
        assertEquals("Description here", evidence.getDescription());
        assertNotNull(evidence.getCreated());
        assertNotNull(evidence.getExpires());
        assertEquals("Mary", evidence.getAuthor().getName());
        assertEquals("Jane", evidence.getReviewer().getName());

        Data data = evidence.getData().get(0);
        assertEquals("Name of the data", data.getName());
        assertEquals("PII", data.getClassification());
        assertEquals("Describe sensitive data here", data.getSensitiveData().get(0));
        assertEquals("Evidence here", data.getContents().getAttachment().getText());

        //Targets
        Targets targets = bom.getDeclarations().getTargets();
        assertNotNull(targets);
        assertEquals(1, targets.getOrganizations().size());

        //Affirmation
        Affirmation affirmation = bom.getDeclarations().getAffirmation();
        assertNotNull(affirmation);

        assertEquals("I certify, to the best of my knowledge, that all information is correct...",
            affirmation.getStatement());
        assertEquals(2, affirmation.getSignatories().size());

        Signatory s1 = affirmation.getSignatories().get(0);
        assertEquals("Tom", s1.getName());
        assertEquals("CEO", s1.getRole());
        assertNull(s1.getSignature());
        assertNull(s1.getOrganization());
        assertNull(s1.getExternalReference());

        Signatory s2 = affirmation.getSignatories().get(1);
        assertEquals("Jerry", s2.getName());
        assertEquals("COO", s2.getRole());
        assertEquals("Acme Inc", s2.getOrganization().getName());
        assertEquals("https://example.com/coo-sig.png", s2.getExternalReference().getUrl());
        assertNull(s2.getSignature());
    }

    @Test
    public void schema16_cbom() throws Exception {
        final Bom bom = getXmlBom("1.6/valid-cryptography-implementation-1.6.xml");

        assertEquals(3, bom.getComponents().size());
        assertEquals(2, bom.getDependencies().size());

        Component component = bom.getComponents().get(0);
        assertEquals("AES", component.getName());
        assertEquals("aes128gcm", component.getBomRef());
        assertEquals(Type.CRYPTOGRAPHIC_ASSET, component.getType());

        CryptoProperties cp = component.getCryptoProperties();
        assertEquals(AssetType.ALGORITHM, cp.getAssetType());
        assertEquals("oid:2.16.840.1.101.3.4.1.6", cp.getOid());

        AlgorithmProperties ap = cp.getAlgorithmProperties();
        assertEquals(Primitive.AE, ap.getPrimitive());
        assertEquals("128", ap.getParameterSetIdentifier());
        assertEquals(ExecutionEnvironment.SOFTWARE_PLAIN_RAM, ap.getExecutionEnvironment());
        assertEquals(ImplementationPlatform.X86_64, ap.getImplementationPlatform());
        assertEquals(CertificationLevel.NONE, ap.getCertificationLevel().get(0));
        assertEquals(Mode.GCM, ap.getMode());
        assertEquals(128, ap.getClassicalSecurityLevel());
        assertEquals(1, ap.getNistQuantumSecurityLevel());

        assertTrue(new ArrayList<>(ap.getCryptoFunctions())
            .containsAll(Arrays.asList(CryptoFunction.KEYGEN, CryptoFunction.ENCRYPT, CryptoFunction.DECRYPT,
                CryptoFunction.TAG)));
    }

    @Test
    public void schema17_cbom_enums() throws Exception {
        final Bom bom = getXmlBom("1.7/valid-cryptography-enums-1.7.xml");

        assertEquals(7, bom.getComponents().size());

        assertEquals(Primitive.KEY_WRAP,
            bom.getComponents().get(0).getCryptoProperties().getAlgorithmProperties().getPrimitive());

        List<ProtocolType> protocolTypes = bom.getComponents().subList(1, 7).stream()
            .map(c -> c.getCryptoProperties().getProtocolProperties().getType())
            .collect(Collectors.toList());
        assertEquals(Arrays.asList(ProtocolType.DTLS, ProtocolType.QUIC, ProtocolType.EAP_AKA,
            ProtocolType.EAP_AKA_PRIME, ProtocolType.PRINS, ProtocolType.FIVE_G_AKA), protocolTypes);
    }

    @Test
    public void schema17_cbom_certificate_fingerprint_whitespace() throws Exception {
        final Bom bom = new XmlParser().parse(("<bom xmlns=\"http://cyclonedx.org/schema/bom/1.7\"><components>"
            + "<component type=\"cryptographic-asset\"><name>cert</name><cryptoProperties><assetType>certificate</assetType>"
            + "<certificateProperties><fingerprint alg=\"SHA-256\">\n    "
            + "3b7e72a8f0c1d2e3f4a5b6c7d8e9f0a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6e7\n</fingerprint></certificateProperties>"
            + "</cryptoProperties></component></components></bom>").getBytes(StandardCharsets.UTF_8));

        assertEquals("3b7e72a8f0c1d2e3f4a5b6c7d8e9f0a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6e7",
            bom.getComponents().get(0).getCryptoProperties().getCertificateProperties().getFingerprint().getValue());
    }

    @Test
    public void schema17_cbom_certificate_lifecycle() throws Exception {
        final Bom bom = getXmlBom("1.7/valid-cryptography-certificate-lifecycle-1.7.xml");

        assertEquals(2, bom.getComponents().size());

        CertificateProperties cp = bom.getComponents().get(0).getCryptoProperties().getCertificateProperties();
        assertEquals("0A1B2C3D4E5F", cp.getSerialNumber());
        assertEquals("crt", cp.getCertificateFileExtension());
        assertEquals("crt", cp.getCertificateExtension());
        assertEquals("SHA-256", cp.getFingerprint().getAlgorithm());
        assertEquals("3b7e72a8f0c1d2e3f4a5b6c7d8e9f0a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6e7", cp.getFingerprint().getValue());

        assertEquals(4, cp.getCertificateState().size());
        CertificateState deactivated = cp.getCertificateState().get(0);
        assertEquals(CertificateLifecycleState.DEACTIVATED, deactivated.getState());
        assertEquals("Service retired", deactivated.getReason());
        assertEquals(CertificateLifecycleState.DESTROYED, cp.getCertificateState().get(1).getState());
        CertificateState custom = cp.getCertificateState().get(2);
        assertNull(custom.getState());
        assertEquals("archived", custom.getName());
        assertEquals("Kept in the audit archive", custom.getDescription());
        assertEquals("Retention policy", custom.getReason());
        assertEquals("", cp.getCertificateState().get(3).getName());

        assertEquals("2022-12-20T09:00:00Z", cp.getCreationDate());
        assertEquals("2023-01-01T00:00:00Z", cp.getActivationDate());
        assertEquals("2024-06-30T12:00:00Z", cp.getDeactivationDate());
        assertEquals("2024-07-01T08:30:00Z", cp.getRevocationDate());
        assertEquals("2024-07-15T10:00:00Z", cp.getDestructionDate());

        assertEquals(5, cp.getCertificateExtensions().size());
        CertificateExtension common = cp.getCertificateExtensions().get(0);
        assertEquals(CommonExtensionName.KEY_USAGE, common.getCommonExtensionName());
        assertEquals("Digital Signature, Key Encipherment", common.getCommonExtensionValue());
        CertificateExtension customExtension = cp.getCertificateExtensions().get(1);
        assertNull(customExtension.getCommonExtensionName());
        assertEquals("internalTicket", customExtension.getCustomExtensionName());
        assertEquals("OPS-1234", customExtension.getCustomExtensionValue());
        assertEquals("legacyFlag", cp.getCertificateExtensions().get(2).getCustomExtensionName());
        assertNull(cp.getCertificateExtensions().get(2).getCustomExtensionValue());
        assertEquals(CommonExtensionName.SUBJECT_KEY_IDENTIFIER, cp.getCertificateExtensions().get(3).getCommonExtensionName());
        assertEquals("", cp.getCertificateExtensions().get(3).getCommonExtensionValue());
        assertEquals("", cp.getCertificateExtensions().get(4).getCustomExtensionName());
        assertEquals("", cp.getCertificateExtensions().get(4).getCustomExtensionValue());

        RelatedCryptoMaterialProperties key =
            bom.getComponents().get(1).getCryptoProperties().getRelatedCryptoMaterialProperties();
        assertEquals("SHA-256", key.getFingerprint().getAlgorithm());
        assertEquals("c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e4f5a6b7c8d9e0f1a2b3c4d5", key.getFingerprint().getValue());
    }

    @Test
    public void testIssue562Regression() throws Exception {
        final Bom bom = getXmlBom("regression/issue562.xml");
        assertEquals(2, bom.getMetadata().getToolChoice().getComponents().size());
        assertEquals(2, bom.getMetadata().getAuthors().size());
    }

    @Test
    public void testIssue815Regression() throws Exception {
        final Bom bom = getXmlBom("regression/issue815.xml");
        assertNotNull(bom.getMetadata().getToolChoice());
        assertEquals(1, bom.getMetadata().getToolChoice().getComponents().size());
        Component tool = bom.getMetadata().getToolChoice().getComponents().get(0);
        assertEquals("CycloneDX module for .NET", tool.getName());
        assertEquals("6.1.0.0", tool.getVersion());
        assertNotNull(tool.getAuthors());
        assertEquals(1, tool.getAuthors().size());
        assertEquals("CycloneDX", tool.getAuthors().get(0).getName());
        assertNotNull(tool.getExternalReferences());
        assertEquals(1, tool.getExternalReferences().size());
    }

    @Test
    public void testIssue492Regression() throws Exception {
        final Bom bom = getXmlBom("regression/issue492.xml");
        assertEquals(2, bom.getMetadata().getTools().size());
    }

    // ==================== CycloneDX 1.7 Citation Tests ====================

    @Test
    public void schema17_citations() throws Exception {
        final Bom bom = getXmlBom("1.7/valid-citations-1.7.xml");

        assertNotNull(bom.getCitations());
        assertEquals(4, bom.getCitations().size());

        // Citation 1: pointers + attributedTo
        Citation c1 = bom.getCitations().get(0);
        assertEquals("citation-1", c1.getBomRef());
        assertNotNull(c1.getPointers());
        assertEquals(1, c1.getPointers().size());
        assertEquals("/components/0/name", c1.getPointers().get(0));
        assertNotNull(c1.getTimestamp());
        assertEquals("person-1", c1.getAttributedTo());
        assertNotNull(c1.getNote());

        // Citation 4: expressions + attributedTo + process
        Citation c4 = bom.getCitations().get(3);
        assertEquals("citation-4", c4.getBomRef());
        assertNotNull(c4.getExpressions());
        assertEquals(1, c4.getExpressions().size());
        assertEquals("scan-tool-1", c4.getAttributedTo());
        assertEquals("task-license-scan", c4.getProcess());
    }

    // ==================== CycloneDX 1.7 External Component Tests ====================

    @Test
    public void schema17_component_external_with_versionRange() throws Exception {
        final Bom bom = getXmlBom("1.7/valid-component-external-with-versionRange.xml");

        assertNotNull(bom.getComponents());
        assertEquals(1, bom.getComponents().size());

        Component c = bom.getComponents().get(0);
        assertEquals("libcurl", c.getName());
        assertEquals(true, c.getIsExternal());
        assertEquals("vers:generic/>=8.7.1|<9.0.0", c.getVersionRange());
        assertNull(c.getVersion());
        assertEquals("libcurl ^8.7.1", c.getDescription());
    }

    @Test
    public void schema17_component_external_with_version() throws Exception {
        final Bom bom = getXmlBom("1.7/valid-component-external-with-version.xml");

        assertNotNull(bom.getComponents());
        assertEquals(1, bom.getComponents().size());

        Component c = bom.getComponents().get(0);
        assertEquals("Ubuntu", c.getName());
        assertEquals(true, c.getIsExternal());
        assertEquals("24H2", c.getVersion());
        assertNull(c.getVersionRange());
    }

    @Test
    public void schema17_component_external_without_version() throws Exception {
        final Bom bom = getXmlBom("1.7/valid-component-external-without-version.xml");

        assertNotNull(bom.getComponents());
        assertEquals(1, bom.getComponents().size());

        Component c = bom.getComponents().get(0);
        assertEquals("Windows 11 (64bit)", c.getName());
        assertEquals(true, c.getIsExternal());
        assertNull(c.getVersion());
        assertNull(c.getVersionRange());
    }

    @Test
    public void schema17_external_reference_properties() throws Exception {
        final Bom bom = getXmlBom("1.7/valid-external-reference-properties-1.7.xml");

        assertNotNull(bom.getComponents());
        assertEquals(1, bom.getComponents().size());

        Component c = bom.getComponents().get(0);
        assertNotNull(c.getExternalReferences());
        assertEquals(1, c.getExternalReferences().size());

        ExternalReference ref = c.getExternalReferences().get(0);
        assertEquals(ExternalReference.Type.COMPONENT_ANALYSIS_REPORT, ref.getType());
        assertNotNull(ref.getProperties());
        assertEquals(2, ref.getProperties().size());
        assertEquals("author", ref.getProperties().get(0).getName());
        assertEquals("John Doe", ref.getProperties().get(0).getValue());
    }

    @Test
    public void schema17_metadata_distribution() throws Exception {
        final Bom bom = getXmlBom("1.7/valid-metadata-distribution-1.7.xml");

        assertNotNull(bom.getMetadata());
        assertNotNull(bom.getMetadata().getDistributionConstraints());
        assertEquals(TlpClassification.RED, bom.getMetadata().getDistributionConstraints().getTlp());
    }

    // ==================== CycloneDX 1.7 Patent Tests ====================

    @Test
    public void schema17_patent() throws Exception {
        final Bom bom = getXmlBom("1.7/valid-patent-1.7.xml");

        // Definitions patents
        assertNotNull(bom.getDefinitions());
        assertNotNull(bom.getDefinitions().getPatents());
        assertEquals(4, bom.getDefinitions().getPatents().size());

        // First 3 are patents
        PatentItem item1 = bom.getDefinitions().getPatents().get(0);
        assertNotNull(item1.getPatent());
        assertNull(item1.getPatentFamily());
        Patent p1 = item1.getPatent();
        assertEquals("patent-1", p1.getBomRef());
        assertEquals("US1234567890", p1.getPatentNumber());
        assertEquals("US", p1.getJurisdiction());
        assertEquals("Efficient Data Processing Algorithm", p1.getTitle());
        assertNotNull(p1.getFilingDate());
        assertNotNull(p1.getGrantDate());
        assertEquals(Patent.PatentLegalStatus.IN_FORCE, p1.getPatentLegalStatus());
        assertNotNull(p1.getPatentAssignee());
        assertEquals(1, p1.getPatentAssignee().size());
        assertNotNull(p1.getExternalReferences());
        assertEquals(1, p1.getExternalReferences().size());
        assertEquals(ExternalReference.Type.PATENT, p1.getExternalReferences().get(0).getType());

        // Patent 2 has priority application
        Patent p2 = bom.getDefinitions().getPatents().get(1).getPatent();
        assertEquals("patent-2", p2.getBomRef());
        assertNotNull(p2.getPriorityApplication());
        assertEquals("US1234567890", p2.getPriorityApplication().getApplicationNumber());
        assertEquals("US", p2.getPriorityApplication().getJurisdiction());

        // Fourth is a patent family
        PatentItem item4 = bom.getDefinitions().getPatents().get(3);
        assertNull(item4.getPatent());
        assertNotNull(item4.getPatentFamily());
        PatentFamily pf = item4.getPatentFamily();
        assertEquals("patent-family-1", pf.getBomRef());
        assertEquals("PF-2023001", pf.getFamilyId());
        assertNotNull(pf.getMembers());
        assertEquals(2, pf.getMembers().size());
        assertTrue(pf.getMembers().contains("patent-1"));
        assertTrue(pf.getMembers().contains("patent-2"));
        assertNotNull(pf.getExternalReferences());
        assertEquals(ExternalReference.Type.PATENT_FAMILY, pf.getExternalReferences().get(0).getType());

        // Component patent assertions
        assertNotNull(bom.getComponents());
        Component comp = bom.getComponents().get(0);
        assertNotNull(comp.getPatentAssertions());
        assertEquals(2, comp.getPatentAssertions().size());
        PatentAssertion pa1 = comp.getPatentAssertions().get(0);
        assertEquals("patent-assertion-1", pa1.getBomRef());
        assertEquals(PatentAssertion.AssertionType.OWNERSHIP, pa1.getAssertionType());
        assertEquals(1, pa1.getPatentRefs().size());
        assertEquals("patent-1", pa1.getPatentRefs().get(0));

        // Service patent assertions
        assertNotNull(bom.getServices());
        assertNotNull(bom.getServices().get(0).getPatentAssertions());
        assertEquals(1, bom.getServices().get(0).getPatentAssertions().size());
        PatentAssertion pa3 = bom.getServices().get(0).getPatentAssertions().get(0);
        assertEquals(PatentAssertion.AssertionType.EXCLUSIVE_RIGHTS, pa3.getAssertionType());
    }

    @Test
    void parseShouldNotBeVulnerableToXxe() throws Exception {
        final byte[] bomBytes;
        try (final InputStream bomInputStream = getClass().getResourceAsStream("/security/xxe-protection.xml")) {
            assertThat(bomInputStream).isNotNull();
            bomBytes = bomInputStream.readAllBytes();
        }

        // No DTD is processed, so the entity is never declared, let alone resolved. Were it
        // resolved, the parse would instead fail on the file the entity points to
        assertThatExceptionOfType(ParseException.class)
                .isThrownBy(() -> new XmlParser().parse(bomBytes))
                .withMessageContaining("Undeclared general entity \"xxe\"");
    }

    @Test
    @DefaultLocale("en-US") // Validator exception message is localized.
    void validateShouldNotBeVulnerableToXxe() throws Exception {
        final byte[] bomBytes;
        try (final InputStream bomInputStream = getClass().getResourceAsStream("/security/xxe-protection.xml")) {
            assertThat(bomInputStream).isNotNull();
            bomBytes = bomInputStream.readAllBytes();
        }

        final List<ParseException> validationFailures = new XmlParser().validate(bomBytes);
        assertThat(validationFailures).extracting(Throwable::getMessage).allSatisfy(
                failureMessage -> assertThat(failureMessage)
                        .contains("not allowed due to restriction set by the accessExternalDTD property"));
    }

	@Test
	public void testMetadataToolComponentPedigreeWithSingleCommit() throws Exception {
		final String expectedUid = "abc123def456abc123def456abc123def456abc1";

		Commit commit = new Commit();
		commit.setUid(expectedUid);

		List<Commit> commits = parseToolComponentPedigreeCommits(Collections.singletonList(commit));

		assertEquals(1, commits.size());
		assertEquals(expectedUid, commits.get(0).getUid());
	}

	@Test
	public void testMetadataToolComponentPedigreeWithMultipleCommits() throws Exception {
		final String uid1 = "abc123def456abc123def456abc123def456abc1";
		final String uid2 = "def456abc123def456abc123def456abc123def4";

		Commit commit1 = new Commit();
		commit1.setUid(uid1);
		Commit commit2 = new Commit();
		commit2.setUid(uid2);

		List<Commit> commits = parseToolComponentPedigreeCommits(Arrays.asList(commit1, commit2));

		assertEquals(2, commits.size());
		assertEquals(uid1, commits.get(0).getUid());
		assertEquals(uid2, commits.get(1).getUid());
	}

	private List<Commit> parseToolComponentPedigreeCommits(List<Commit> commits) throws Exception {
		Pedigree pedigree = new Pedigree();
		pedigree.setCommits(commits);

		Component toolComponent = new Component();
		toolComponent.setType(Component.Type.APPLICATION);
		toolComponent.setName("my-build-tool");
		toolComponent.setPedigree(pedigree);

		ToolInformation toolInformation = new ToolInformation();
		toolInformation.setComponents(Collections.singletonList(toolComponent));

		Metadata metadata = new Metadata();
		metadata.setToolChoice(toolInformation);

		Bom inputBom = new Bom();
		inputBom.setMetadata(metadata);

		BomXmlGenerator generator = BomGeneratorFactory.createXml(Version.VERSION_16, inputBom);
		byte[] xml = generator.toXmlString().getBytes(StandardCharsets.UTF_8);

		return new XmlParser().parse(xml)
				.getMetadata()
				.getToolChoice()
				.getComponents().get(0)
				.getPedigree()
				.getCommits();
	}

    @Test
    void parseShouldDeserializePedigreePatchesInMetadata() throws Exception {
        final String xml = """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" version="1">
                  <metadata>
                    <tools>
                      <components>
                        <component type="application">
                          <name>tool</name>
                          <pedigree>
                            <patches>
                              <patch type="backport">
                                <resolves>
                                  <issue type="defect">
                                    <id>1</id>
                                    <references>
                                      <url>https://example.com/1a</url>
                                      <url>https://example.com/1b</url>
                                    </references>
                                  </issue>
                                  <issue type="security"><id>2</id></issue>
                                </resolves>
                              </patch>
                              <patch type="cherry-pick"/>
                            </patches>
                          </pedigree>
                        </component>
                      </components>
                    </tools>
                    <component type="application">
                      <name>app</name>
                      <pedigree>
                        <patches>
                          <patch type="monkey">
                            <resolves>
                              <issue type="enhancement">
                                <id>3</id>
                                <references>
                                  <url>https://example.com/3</url>
                                </references>
                              </issue>
                            </resolves>
                          </patch>
                        </patches>
                      </pedigree>
                    </component>
                  </metadata>
                </bom>
                """;

        final Metadata metadata = new XmlParser().parse(xml.getBytes(StandardCharsets.UTF_8)).getMetadata();

        final List<Patch> toolPatches = metadata.getToolChoice().getComponents().get(0).getPedigree().getPatches();
        assertThat(toolPatches)
                .extracting(Patch::getType)
                .containsExactly(Patch.Type.BACKPORT, Patch.Type.CHERRY_PICK);
        assertThat(toolPatches.get(0).getResolves())
                .extracting(Issue::getId)
                .containsExactly("1", "2");
        assertThat(toolPatches.get(0).getResolves().get(0).getReferences())
                .containsExactly("https://example.com/1a", "https://example.com/1b");
        final List<Patch> componentPatches = metadata.getComponent().getPedigree().getPatches();
        assertThat(componentPatches)
                .extracting(Patch::getType)
                .containsExactly(Patch.Type.MONKEY);
        assertThat(componentPatches.get(0).getResolves())
                .extracting(Issue::getId)
                .containsExactly("3");
        assertThat(componentPatches.get(0).getResolves().get(0).getReferences())
                .containsExactly("https://example.com/3");
    }

    @Test
    void parseShouldReturnMutablePedigreeLists() throws Exception {
        final String xml = """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" version="1">
                  <metadata>
                    <component type="application">
                      <name>app</name>
                      <pedigree>
                        <commits>
                          <commit><uid>u1</uid></commit>
                        </commits>
                        <patches>
                          <patch type="backport"/>
                        </patches>
                      </pedigree>
                    </component>
                  </metadata>
                  <components>
                    <component type="library">
                      <name>lib</name>
                      <pedigree>
                        <commits>
                          <commit><uid>u2</uid></commit>
                          <commit><uid>u3</uid></commit>
                        </commits>
                      </pedigree>
                    </component>
                  </components>
                </bom>
                """;

        final Bom bom = new XmlParser().parse(xml.getBytes(StandardCharsets.UTF_8));
        final Pedigree metadataPedigree = bom.getMetadata().getComponent().getPedigree();
        final Pedigree componentPedigree = bom.getComponents().get(0).getPedigree();

        metadataPedigree.getCommits().add(new Commit());
        metadataPedigree.getPatches().add(new Patch());
        componentPedigree.getCommits().add(new Commit());

        assertThat(metadataPedigree.getCommits()).hasSize(2);
        assertThat(metadataPedigree.getPatches()).hasSize(2);
        assertThat(componentPedigree.getCommits()).hasSize(3);
    }

    @Test
    void parseShouldDeserializeFormulationInputsAndOutputs() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" version="1">
                  <formulation>
                    <formula>
                      <workflows>
                        <workflow bom-ref="wf">
                          <uid>wf</uid>
                          <taskTypes><taskType>build</taskType></taskTypes>
                          <inputs>
                            <input>
                              <parameters>
                                <parameter><name>p1</name></parameter>
                                <parameter><name>p2</name></parameter>
                              </parameters>
                            </input>
                            <input>
                              <resource><ref>r</ref></resource>
                              <properties>
                                <property name="a">1</property>
                                <property name="b">2</property>
                              </properties>
                            </input>
                            <input>
                              <environmentVars>
                                <environmentVar name="A">1</environmentVar>
                                <value>x</value>
                                <environmentVar name="B">2</environmentVar>
                              </environmentVars>
                            </input>
                          </inputs>
                          <outputs>
                            <output>
                              <resource><ref>r</ref></resource>
                              <type>artifact</type>
                              <properties>
                                <property name="c">3</property>
                                <property name="d">4</property>
                              </properties>
                            </output>
                          </outputs>
                        </workflow>
                      </workflows>
                    </formula>
                  </formulation>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_16)).isEmpty();

        final Workflow workflow = parser.parse(xml).getFormulation().get(0).getWorkflows().get(0);
        final List<InputType> inputs = workflow.getInputs();
        assertThat(inputs.get(0).getParameters())
                .extracting(InputType.Parameter::getName)
                .containsExactly("p1", "p2");
        assertThat(inputs.get(1).getProperties())
                .extracting(Property::getName)
                .containsExactly("a", "b");
        assertThat(inputs.get(2).getEnvironmentVars().getChoices())
                .extracting(choice -> choice instanceof Property property ? property.getName() + "=" + property.getValue() : choice)
                .containsExactly("A=1", "x", "B=2");
        final OutputType output = workflow.getOutputs().get(0);
        assertThat(output.getType()).isEqualTo(OutputType.OutputTypeEnum.ARTIFACT);
        assertThat(output.getProperties())
                .extracting(Property::getName)
                .containsExactly("c", "d");
    }

    @Test
    void parseShouldDeserializeMetadataComponentAndTools() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" version="1">
                  <metadata>
                    <tools>
                      <components>
                        <component type="application">
                          <name>tool</name>
                          <evidence>
                            <copyright>
                              <text>Acme</text>
                              <text>Other</text>
                            </copyright>
                          </evidence>
                        </component>
                      </components>
                      <services>
                        <service>
                          <name>s1</name>
                          <properties>
                            <property name="a">1</property>
                            <property name="b">2</property>
                          </properties>
                        </service>
                        <service><name>s2</name></service>
                      </services>
                    </tools>
                    <component type="application">
                      <name>app</name>
                      <evidence>
                        <occurrences>
                          <occurrence><location>lib/a.jar</location></occurrence>
                          <occurrence><location>lib/b.jar</location><line>42</line></occurrence>
                        </occurrences>
                        <copyright>
                          <text>Acme</text>
                          <text>Other</text>
                        </copyright>
                      </evidence>
                    </component>
                  </metadata>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_16)).isEmpty();

        final Metadata metadata = parser.parse(xml).getMetadata();
        assertThat(metadata.getComponent().getEvidence().getOccurrences())
                .extracting(Occurrence::getLocation, Occurrence::getLine)
                .containsExactly(tuple("lib/a.jar", null), tuple("lib/b.jar", 42));
        assertThat(metadata.getComponent().getEvidence().getCopyright())
                .extracting(Copyright::getText)
                .containsExactly("Acme", "Other");
        final ToolInformation tools = metadata.getToolChoice();
        assertThat(tools.getComponents().get(0).getEvidence().getCopyright())
                .extracting(Copyright::getText)
                .containsExactly("Acme", "Other");
        assertThat(tools.getServices())
                .extracting(Service::getName)
                .containsExactly("s1", "s2");
        assertThat(tools.getServices().get(0).getProperties())
                .extracting(Property::getName)
                .containsExactly("a", "b");
    }

    @Test
    void parseShouldDeserializeVulnerabilities() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" version="1">
                  <vulnerabilities>
                    <vulnerability>
                      <id>CVE-1</id>
                      <proofOfConcept>
                        <reproductionSteps>run it</reproductionSteps>
                      </proofOfConcept>
                      <credits>
                        <organizations>
                          <organization><name>o1</name></organization>
                          <organization><name>o2</name></organization>
                        </organizations>
                        <individuals>
                          <individual><name>i1</name></individual>
                          <individual><name>i2</name></individual>
                        </individuals>
                      </credits>
                      <tools>
                        <components>
                          <component type="application">
                            <name>scanner</name>
                            <evidence>
                              <copyright><text>Acme</text></copyright>
                            </evidence>
                          </component>
                        </components>
                        <services>
                          <service><name>s1</name></service>
                          <service><name>s2</name></service>
                        </services>
                      </tools>
                    </vulnerability>
                  </vulnerabilities>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_16)).isEmpty();

        final List<Vulnerability> vulnerabilities = parser.parse(xml).getVulnerabilities();
        assertThat(vulnerabilities).hasSize(1);
        final Vulnerability vulnerability = vulnerabilities.get(0);
        assertThat(vulnerability.getProofOfConcept().getReproductionSteps()).isEqualTo("run it");
        assertThat(vulnerability.getCredits().getOrganizations())
                .extracting(OrganizationalEntity::getName)
                .containsExactly("o1", "o2");
        assertThat(vulnerability.getCredits().getIndividuals())
                .extracting(OrganizationalContact::getName)
                .containsExactly("i1", "i2");
        assertThat(vulnerability.getToolChoice().getComponents().get(0).getEvidence().getCopyright())
                .extracting(Copyright::getText)
                .containsExactly("Acme");
        assertThat(vulnerability.getToolChoice().getServices())
                .extracting(Service::getName)
                .containsExactly("s1", "s2");
    }

    @Test
    void parseShouldDeserializeReleaseNotesIssueReferences() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" version="1">
                  <components>
                    <component type="library">
                      <name>lib</name>
                      <components>
                        <component type="library">
                          <name>nested</name>
                          <releaseNotes>
                            <type>minor</type>
                            <resolves>
                              <issue type="enhancement">
                                <id>3</id>
                                <references>
                                  <url>https://example.com/3a</url>
                                  <url>https://example.com/3b</url>
                                </references>
                              </issue>
                            </resolves>
                          </releaseNotes>
                        </component>
                      </components>
                      <releaseNotes>
                        <type>major</type>
                        <resolves>
                          <issue type="defect">
                            <id>1</id>
                            <references>
                              <url>https://example.com/1a</url>
                              <url>https://example.com/1b</url>
                            </references>
                          </issue>
                          <issue type="security">
                            <id>2</id>
                            <references>
                              <url>https://example.com/2</url>
                            </references>
                          </issue>
                        </resolves>
                      </releaseNotes>
                    </component>
                  </components>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_16)).isEmpty();

        final Component component = parser.parse(xml).getComponents().get(0);
        final List<ReleaseNotes.Resolves> resolves = component.getReleaseNotes().getResolves();
        assertThat(resolves)
                .extracting(ReleaseNotes.Resolves::getType)
                .containsExactly(ReleaseNotes.Resolves.Type.DEFECT, ReleaseNotes.Resolves.Type.SECURITY);
        assertThat(resolves.get(0).getReferences())
                .containsExactly("https://example.com/1a", "https://example.com/1b");
        assertThat(resolves.get(1).getReferences())
                .containsExactly("https://example.com/2");
        assertThat(component.getComponents().get(0).getReleaseNotes().getResolves().get(0).getReferences())
                .containsExactly("https://example.com/3a", "https://example.com/3b");
    }

    @Test
    void parseShouldDeserializeCustomLifecycleWithoutDescription() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" version="1">
                  <metadata>
                    <lifecycles>
                      <lifecycle><phase>build</phase></lifecycle>
                      <lifecycle><name>staging</name></lifecycle>
                      <lifecycle><name>prod</name><description>Production</description></lifecycle>
                    </lifecycles>
                  </metadata>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_16)).isEmpty();

        assertThat(parser.parse(xml).getMetadata().getLifecycles().getLifecycleChoice())
                .extracting(LifecycleChoice::getPhase, LifecycleChoice::getName, LifecycleChoice::getDescription)
                .containsExactly(
                        tuple(LifecycleChoice.Phase.BUILD, null, null),
                        tuple(null, "staging", null),
                        tuple(null, "prod", "Production"));
    }

    @Test
    void parseShouldNotInventMetadataTimestamp() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" version="1">
                  <metadata>
                    <component type="application"><name>app</name></component>
                  </metadata>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_16)).isEmpty();

        assertThat(parser.parse(xml).getMetadata().getTimestamp()).isNull();
    }

    @Test
    void parseShouldDeserializeLicenseChoicesInDocumentOrder() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.7" version="1">
                  <components>
                    <component type="library">
                      <name>lib</name>
                      <licenses>
                        <expression>Apache-2.0</expression>
                        <license><id>MIT</id></license>
                        <expression-detailed expression="MIT OR Apache-2.0">
                          <details license-identifier="MIT"><url>https://example.com/mit</url></details>
                        </expression-detailed>
                        <expression>BSD-3-Clause</expression>
                      </licenses>
                      <evidence>
                        <licenses>
                          <expression>Apache-2.0</expression>
                          <license><id>MIT</id></license>
                        </licenses>
                      </evidence>
                    </component>
                  </components>
                  <services>
                    <service>
                      <name>svc</name>
                      <licenses>
                        <expression-detailed expression="MIT OR Apache-2.0">
                          <details license-identifier="MIT"><url>https://example.com/mit</url></details>
                        </expression-detailed>
                        <expression>BSD-3-Clause</expression>
                      </licenses>
                    </service>
                  </services>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_17)).isEmpty();

        final Bom bom = parser.parse(xml);
        final Component component = bom.getComponents().get(0);
        assertThat(component.getLicenses().getItems())
                .extracting(LicenseItem::getType)
                .containsExactly(
                        LicenseItemType.EXPRESSION,
                        LicenseItemType.LICENSE,
                        LicenseItemType.EXPRESSION_DETAILED,
                        LicenseItemType.EXPRESSION);
        assertThat(component.getEvidence().getLicenses().getItems())
                .extracting(LicenseItem::getType)
                .containsExactly(LicenseItemType.EXPRESSION, LicenseItemType.LICENSE);
        assertThat(bom.getServices().get(0).getLicenses().getItems())
                .extracting(LicenseItem::getType)
                .containsExactly(LicenseItemType.EXPRESSION_DETAILED, LicenseItemType.EXPRESSION);
    }

    @ParameterizedTest
    @ValueSource(strings = {"<tools />", "<tools></tools>"})
    void parseShouldAcceptEmptyMetadataTools(String tools) throws Exception {
        final byte[] xml = """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.3" version="1">
                  <metadata>
                    %s
                  </metadata>
                </bom>
                """.formatted(tools).getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_13)).isEmpty();

        final Metadata metadata = parser.parse(xml).getMetadata();
        assertThat(metadata.getTools()).isNullOrEmpty();
        assertThat(metadata.getToolChoice()).isNull();
    }

    @Test
    void parseShouldDeserializeVulnerability10Extension() throws Exception {
        final Bom bom = getXmlBom("bom-1.1-vulnerability-1.0.xml");

        final var vulnerability = (Vulnerability10) bom.getComponents().get(0)
                .getExtensions().get(Extension.ExtensionType.VULNERABILITIES.getTypeName())
                .getExtensions().get(0);
        assertThat(vulnerability.getRef()).isEqualTo("pkg:maven/com.fasterxml.jackson.core/jackson-databind@2.9.9");
        assertThat(vulnerability.getId()).isEqualTo("CVE-2018-7489");
        assertThat(vulnerability.getSource().getName()).isEqualTo("NVD");
        assertThat(vulnerability.getSource().getUrl()).hasToString("https://nvd.nist.gov/vuln/detail/CVE-2018-7489");
        assertThat(vulnerability.getRatings()).singleElement().satisfies(rating -> {
            assertThat(rating.getScore().getBase()).isEqualTo(9.8);
            assertThat(rating.getScore().getImpact()).isEqualTo(5.9);
            assertThat(rating.getScore().getExploitability()).isEqualTo(3.0);
            assertThat(rating.getSeverity()).isEqualTo(Vulnerability10.Severity.CRITICAL);
        });
        assertThat(vulnerability.getCwes()).extracting(Vulnerability10.Cwe::getText).containsExactly(184, 502);
        assertThat(vulnerability.getDescription()).startsWith("FasterXML jackson-databind before 2.7.9.3");
        assertThat(vulnerability.getRecommendations())
                .extracting(Vulnerability10.Recommendation::getText).containsExactly("Upgrade");
        assertThat(vulnerability.getAdvisories()).extracting(Vulnerability10.Advisory::getText).containsExactly(
                "https://github.com/FasterXML/jackson-databind/issues/1931",
                "http://www.securityfocus.com/bid/103203",
                "http://www.securitytracker.com/id/1040693",
                "http://www.securitytracker.com/id/1041890");
    }

    @Test
    void parseShouldSkipUnknownElements() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" xmlns:x="urn:example" version="1">
                  <components>
                    <component type="library">
                      <name>lib</name>
                      <version>1.0</version>
                      <x:unknown><name>unknown</name><version>unknown</version></x:unknown>
                    </component>
                  </components>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_16)).isEmpty();
        assertThat(parser.parse(xml).getComponents())
                .extracting("name", "version")
                .containsExactly(tuple("lib", "1.0"));
    }

    @Test
    @SuppressWarnings("deprecation")
    void parseShouldDeserializeMultipleVulnerability10Ratings() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.1"
                     xmlns:v="http://cyclonedx.org/schema/ext/vulnerability/1.0"
                     version="1">
                  <components>
                    <component type="library" bom-ref="lib">
                      <name>lib</name>
                      <version>1</version>
                      <v:vulnerabilities>
                        <v:vulnerability ref="lib">
                          <v:id>CVE-1</v:id>
                          <v:ratings>
                            <v:rating>
                              <v:severity>Low</v:severity>
                            </v:rating>
                            <v:rating>
                              <v:score>
                                <v:base>6.1</v:base>
                                <v:impact>4</v:impact>
                                <v:exploitability>1.6</v:exploitability>
                              </v:score>
                              <v:method>CVSSv3</v:method>
                              <v:vector>CVSS:3.1/AV:N/AC:H/PR:N/UI:R/S:C/C:N/I:H/A:N</v:vector>
                            </v:rating>
                          </v:ratings>
                        </v:vulnerability>
                      </v:vulnerabilities>
                    </component>
                  </components>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_11)).isEmpty();

        final var vulnerability = (Vulnerability10) parser.parse(xml).getComponents().get(0)
                .getExtensions().get(Extension.ExtensionType.VULNERABILITIES.getTypeName())
                .getExtensions().get(0);
        assertThat(vulnerability.getRatings())
                .extracting(Rating::getSeverity, Rating::getMethod, Rating::getVector)
                .containsExactly(
                        tuple(Vulnerability10.Severity.LOW, null, null),
                        tuple(null, Vulnerability10.ScoreSource.CVSSv3, "CVSS:3.1/AV:N/AC:H/PR:N/UI:R/S:C/C:N/I:H/A:N"));
        assertThat(vulnerability.getRatings().get(1).getScore().getBase()).isEqualTo(6.1);
    }

    @Test
    void parseShouldDeserializeComponentLists() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" version="1">
                  <components>
                    <component type="library">
                      <authors>
                        <author><name>a</name></author>
                        <author><name>b</name></author>
                      </authors>
                      <name>lib</name>
                      <properties>
                        <property name="a">1</property>
                        <property name="b">2</property>
                      </properties>
                      <tags>
                        <tag>a</tag>
                        <tag>b</tag>
                      </tags>
                    </component>
                  </components>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_16)).isEmpty();

        final Component component = parser.parse(xml).getComponents().get(0);
        assertThat(component.getAuthors()).extracting(OrganizationalContact::getName).containsExactly("a", "b");
        assertThat(component.getProperties())
                .extracting(Property::getName, Property::getValue)
                .containsExactly(tuple("a", "1"), tuple("b", "2"));
        assertThat(component.getTags().getTags()).containsExactly("a", "b");
    }

    @Test
    void parseShouldDeserializeListsOfNestedComponents() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" version="1">
                  <components>
                    <component type="library">
                      <name>parent</name>
                      <components>
                        <component type="library">
                          <authors><author><name>a</name></author></authors>
                          <name>single</name>
                          <properties><property name="a">1</property></properties>
                          <tags><tag>a</tag></tags>
                        </component>
                        <component type="library">
                          <authors>
                            <author><name>a</name></author>
                            <author><name>b</name></author>
                          </authors>
                          <name>multiple</name>
                          <properties>
                            <property name="a">1</property>
                            <property name="b">2</property>
                          </properties>
                          <tags>
                            <tag>a</tag>
                            <tag>b</tag>
                          </tags>
                        </component>
                      </components>
                    </component>
                  </components>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_16)).isEmpty();

        final List<Component> components = parser.parse(xml).getComponents().get(0).getComponents();

        final Component single = components.get(0);
        assertThat(single.getAuthors()).extracting(OrganizationalContact::getName).containsExactly("a");
        assertThat(single.getProperties())
                .extracting(Property::getName, Property::getValue)
                .containsExactly(tuple("a", "1"));
        assertThat(single.getTags().getTags()).containsExactly("a");

        final Component multiple = components.get(1);
        assertThat(multiple.getAuthors()).extracting(OrganizationalContact::getName).containsExactly("a", "b");
        assertThat(multiple.getProperties())
                .extracting(Property::getName, Property::getValue)
                .containsExactly(tuple("a", "1"), tuple("b", "2"));
        assertThat(multiple.getTags().getTags()).containsExactly("a", "b");
    }

    @Test
    void parseShouldDeserializeLicensingLists() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" version="1">
                  <components>
                    <component type="library">
                      <name>lib</name>
                      <licenses>
                        <license>
                          <name>single</name>
                          <licensing>
                            <altIds><altId>a</altId></altIds>
                            <licenseTypes><licenseType>academic</licenseType></licenseTypes>
                          </licensing>
                        </license>
                        <license>
                          <name>multiple</name>
                          <licensing>
                            <altIds>
                              <altId>a</altId>
                              <altId>b</altId>
                            </altIds>
                            <licenseTypes>
                              <licenseType>academic</licenseType>
                              <licenseType>appliance</licenseType>
                            </licenseTypes>
                          </licensing>
                        </license>
                      </licenses>
                    </component>
                  </components>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_16)).isEmpty();

        final List<License> licenses = parser.parse(xml).getComponents().get(0).getLicenses().getLicenses();

        final Licensing single = licenses.get(0).getLicensing();
        assertThat(single.getAltIds()).containsExactly("a");
        assertThat(single.getLicenseTypes()).containsExactly(Licensing.LicensingType.ACADEMIC);

        final Licensing multiple = licenses.get(1).getLicensing();
        assertThat(multiple.getAltIds()).containsExactly("a", "b");
        assertThat(multiple.getLicenseTypes())
                .containsExactly(Licensing.LicensingType.ACADEMIC, Licensing.LicensingType.APPLIANCE);
    }

    @Test
    void parseShouldDeserializeMetadataLifecycles() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" version="1">
                  <metadata>
                    <lifecycles>
                      <lifecycle><phase>build</phase></lifecycle>
                      <lifecycle><name>a</name><description>b</description></lifecycle>
                    </lifecycles>
                  </metadata>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_16)).isEmpty();

        final Metadata metadata = parser.parse(xml).getMetadata();
        assertThat(metadata.getLifecycles().getLifecycleChoice())
                .extracting(LifecycleChoice::getPhase, LifecycleChoice::getName, LifecycleChoice::getDescription)
                .containsExactly(tuple(LifecycleChoice.Phase.BUILD, null, null), tuple(null, "a", "b"));
    }

    @Test
    void parseShouldDeserializeReleaseNotesLists() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" version="1">
                  <components>
                    <component type="library">
                      <name>lib</name>
                      <releaseNotes>
                        <type>major</type>
                        <aliases>
                          <alias>a</alias>
                          <alias>b</alias>
                        </aliases>
                        <notes>
                          <note><locale>en</locale><text>a</text></note>
                          <note><locale>de</locale><text>b</text></note>
                        </notes>
                      </releaseNotes>
                    </component>
                  </components>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_16)).isEmpty();

        final ReleaseNotes releaseNotes = parser.parse(xml).getComponents().get(0).getReleaseNotes();
        assertThat(releaseNotes.getAliases()).containsExactly("a", "b");
        assertThat(releaseNotes.getNotes())
                .extracting(ReleaseNotes.Notes::getLocale, notes -> notes.getText().getText())
                .containsExactly(tuple("en", "a"), tuple("de", "b"));
    }

    @Test
    void parseShouldDeserializeServiceEndpoints() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" version="1">
                  <services>
                    <service>
                      <name>svc</name>
                      <endpoints>
                        <endpoint>https://a.example.com</endpoint>
                        <endpoint>https://b.example.com</endpoint>
                      </endpoints>
                    </service>
                  </services>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_16)).isEmpty();

        final Service service = parser.parse(xml).getServices().get(0);
        assertThat(service.getEndpoints()).containsExactly("https://a.example.com", "https://b.example.com");
    }

    @Test
    void parseShouldDeserializeVulnerabilityAffects() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" version="1">
                  <vulnerabilities>
                    <vulnerability>
                      <affects>
                        <target><ref>a</ref></target>
                        <target>
                          <ref>b</ref>
                          <versions>
                            <version><version>1.0</version></version>
                            <version><version>2.0</version></version>
                          </versions>
                        </target>
                      </affects>
                    </vulnerability>
                  </vulnerabilities>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_16)).isEmpty();

        final List<Vulnerability.Affect> affects = parser.parse(xml).getVulnerabilities().get(0).getAffects();
        assertThat(affects).extracting(Vulnerability.Affect::getRef).containsExactly("a", "b");
        assertThat(affects.get(1).getVersions())
                .extracting(Vulnerability.Version::getVersion)
                .containsExactly("1.0", "2.0");
    }

    @Test
    void parseShouldDeserializeLicenseExpressions() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" version="1">
                  <components>
                    <component type="library">
                      <name>a</name>
                      <licenses>
                        <expression> MIT OR Apache-2.0 </expression>
                      </licenses>
                    </component>
                    <component type="library">
                      <name>b</name>
                      <licenses>
                        <expression acknowledgement="concluded" bom-ref="expr">MIT</expression>
                      </licenses>
                    </component>
                  </components>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_16)).isEmpty();

        assertThat(parser.parse(xml).getComponents())
                .extracting(component -> component.getLicenses().getItems().get(0).getExpression())
                .extracting(Expression::getValue, Expression::getAcknowledgement, Expression::getBomRef)
                .containsExactly(
                        tuple("MIT OR Apache-2.0", null, null),
                        tuple("MIT", Acknowledgement.CONCLUDED, "expr"));
    }

    @Test
    void parseShouldDeserializeOrganizationalEntities() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" version="1">
                  <components>
                    <component type="library">
                      <supplier bom-ref="supplier">
                        <name>Acme</name>
                        <address><country>DE</country><locality>Berlin</locality></address>
                        <url>https://a.example.com</url>
                        <url>https://b.example.com</url>
                        <contact><name>a</name></contact>
                        <contact><name>b</name><email>b@example.com</email></contact>
                      </supplier>
                      <manufacturer>
                        <name>Initech</name>
                        <url>https://c.example.com</url>
                        <contact><name>c</name></contact>
                      </manufacturer>
                      <name>lib</name>
                    </component>
                  </components>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_16)).isEmpty();

        final Component component = parser.parse(xml).getComponents().get(0);

        final OrganizationalEntity supplier = component.getSupplier();
        assertThat(supplier.getBomRef()).isEqualTo("supplier");
        assertThat(supplier.getName()).isEqualTo("Acme");
        assertThat(supplier.getAddress().getCountry()).isEqualTo("DE");
        assertThat(supplier.getAddress().getLocality()).isEqualTo("Berlin");
        assertThat(supplier.getUrls()).containsExactly("https://a.example.com", "https://b.example.com");
        assertThat(supplier.getContacts())
                .extracting(OrganizationalContact::getName, OrganizationalContact::getEmail)
                .containsExactly(tuple("a", null), tuple("b", "b@example.com"));

        final OrganizationalEntity manufacturer = component.getManufacturer();
        assertThat(manufacturer.getName()).isEqualTo("Initech");
        assertThat(manufacturer.getUrls()).containsExactly("https://c.example.com");
        assertThat(manufacturer.getContacts()).extracting(OrganizationalContact::getName).containsExactly("c");
    }

    @Test
    void parseShouldDeserializePatentOrganizationalChoices() throws Exception {
        final Bom bom = getXmlBom("1.7/valid-patent-1.7.xml");

        assertThat(bom.getComponents().get(0).getPatentAssertions())
                .extracting(assertion -> assertion.getAsserter().getOrganization().getBomRef())
                .containsExactly("org-acme-inc", "org-acme-inc");

        final OrganizationalChoice serviceAsserter = bom.getServices().get(0).getPatentAssertions().get(0).getAsserter();
        assertThat(serviceAsserter.getIndividual()).isNull();
        assertThat(serviceAsserter.getOrganization().getName()).isEqualTo("Partner Company");
        assertThat(serviceAsserter.getOrganization().getContacts())
                .extracting(OrganizationalContact::getName, OrganizationalContact::getPhone)
                .containsExactly(tuple("Sam Smith", "800-555-1212"));

        final List<PatentItem> patents = bom.getDefinitions().getPatents();
        assertThat(patents.get(0).getPatent().getPatentAssignee()).singleElement().satisfies(assignee -> {
            assertThat(assignee.getIndividual()).isNull();
            assertThat(assignee.getOrganization().getName()).isEqualTo("Tech Innovators Inc.");
            assertThat(assignee.getOrganization().getUrls()).containsExactly("https://techinnovators.com");
        });
        assertThat(patents.get(2).getPatent().getPatentAssignee()).singleElement().satisfies(assignee -> {
            assertThat(assignee.getOrganization()).isNull();
            assertThat(assignee.getIndividual().getName()).isEqualTo("Jane Smith");
            assertThat(assignee.getIndividual().getEmail()).isEqualTo("jane.smith@techinnovators.com");
        });
    }

    @Test
    void parseShouldDeserializePatentAssertions() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.7" version="1">
                  <components>
                    <component type="library">
                      <name>lib</name>
                      <patentAssertions>
                        <patentAssertion bom-ref="assertion">
                          <assertionType>ownership</assertionType>
                          <patentRefs>
                            <bom-ref>patent-1</bom-ref>
                            <bom-ref>patent-2</bom-ref>
                          </patentRefs>
                          <asserter>
                            <contact><name>Jane Smith</name><email>jane@example.com</email></contact>
                          </asserter>
                          <notes>Some notes.</notes>
                        </patentAssertion>
                      </patentAssertions>
                    </component>
                  </components>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_17)).isEmpty();

        final PatentAssertion assertion = parser.parse(xml).getComponents().get(0).getPatentAssertions().get(0);
        assertThat(assertion.getBomRef()).isEqualTo("assertion");
        assertThat(assertion.getAssertionType()).isEqualTo(PatentAssertion.AssertionType.OWNERSHIP);
        assertThat(assertion.getPatentRefs()).containsExactly("patent-1", "patent-2");
        assertThat(assertion.getNotes()).isEqualTo("Some notes.");

        final OrganizationalChoice asserter = assertion.getAsserter();
        assertThat(asserter.getOrganization()).isNull();
        assertThat(asserter.getIndividual().getName()).isEqualTo("Jane Smith");
        assertThat(asserter.getIndividual().getEmail()).isEqualTo("jane@example.com");
    }

    @Test
    void parseShouldDeserializeModelCardDatasets() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" version="1">
                  <components>
                    <component type="machine-learning-model">
                      <name>model</name>
                      <modelCard>
                        <modelParameters>
                          <datasets>
                            <ref>dataset-a</ref>
                            <dataset>
                              <type>dataset</type>
                              <name>Training Data</name>
                            </dataset>
                          </datasets>
                        </modelParameters>
                      </modelCard>
                    </component>
                  </components>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_16)).isEmpty();

        final List<DatasetChoice> datasets = parser.parse(xml).getComponents().get(0)
                .getModelCard().getModelParameters().getDatasets();
        assertThat(datasets)
                .extracting(DatasetChoice::getRef, dataset -> dataset.getComponentData() == null ? null : dataset.getComponentData().getName())
                .containsExactly(tuple("dataset-a", null), tuple(null, "Training Data"));
    }

    @Test
    void parseShouldDeserializeFormulationResourceReferences() throws Exception {
        final Workflow workflow = getXmlBom("1.6/valid-formulation-1.6.xml").getFormulation().get(0).getWorkflows().get(0);

        assertThat(workflow.getTasks().get(0).getInputs().get(0).getResource().getRef()).isEqualTo("component-a");
        assertThat(workflow.getTrigger().getEvent().getSource().getRef()).isEqualTo("component-g");
        assertThat(workflow.getTrigger().getEvent().getTarget().getRef()).isEqualTo("component-h");
        assertThat(workflow.getTrigger().getInputs().get(0).getSource().getExternalReference()).isNull();
    }

    @Test
    void parseShouldDeserializeEvidenceIdentities() throws Exception {
        final byte[] xml = /* language=XML */ """
                <?xml version="1.0"?>
                <bom xmlns="http://cyclonedx.org/schema/bom/1.6" version="1">
                  <components>
                    <component type="library">
                      <name>lib</name>
                      <evidence>
                        <identity>
                          <field>purl</field>
                          <confidence>1</confidence>
                          <concludedValue>pkg:maven/acme/lib@1.0</concludedValue>
                          <methods>
                            <method><technique>filename</technique><confidence>0.5</confidence><value>lib-1.0.jar</value></method>
                            <method><technique>hash-comparison</technique><confidence>1</confidence><value>abc</value></method>
                          </methods>
                          <tools>
                            <tool ref="tool-a"/>
                            <tool ref="tool-b"/>
                          </tools>
                        </identity>
                        <identity>
                          <field>name</field>
                          <confidence>0.5</confidence>
                        </identity>
                      </evidence>
                    </component>
                  </components>
                </bom>
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new XmlParser();
        assertThat(parser.validate(xml, Version.VERSION_16)).isEmpty();

        final List<Identity> identities = parser.parse(xml).getComponents().get(0).getEvidence().getIdentities();
        assertThat(identities)
                .extracting(Identity::getField, Identity::getConfidence, Identity::getConcludedValue)
                .containsExactly(
                        tuple(Identity.Field.PURL, 1.0, "pkg:maven/acme/lib@1.0"),
                        tuple(Identity.Field.NAME, 0.5, null));
        assertThat(identities.get(0).getMethods())
                .extracting(Method::getTechnique, Method::getValue)
                .containsExactly(
                        tuple(Method.Technique.FILENAME, "lib-1.0.jar"),
                        tuple(Method.Technique.HASH_COMPARISON, "abc"));
        assertThat(identities.get(0).getTools()).extracting(BomReference::getRef).containsExactly("tool-a", "tool-b");
    }
}
