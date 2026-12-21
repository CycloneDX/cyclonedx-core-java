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
import org.cyclonedx.model.Bom;
import org.cyclonedx.model.BomReference;
import org.cyclonedx.model.Citation;
import org.cyclonedx.model.Commit;
import org.cyclonedx.model.Component;
import org.cyclonedx.model.Component.Type;
import org.cyclonedx.model.Dependency;
import org.cyclonedx.model.ExternalReference;
import org.cyclonedx.model.License;
import org.cyclonedx.model.LifecycleChoice;
import org.cyclonedx.model.LicenseChoice;
import org.cyclonedx.model.LicenseItem;
import org.cyclonedx.model.LicenseItem.LicenseItemType;
import org.cyclonedx.model.OrganizationalChoice;
import org.cyclonedx.model.OrganizationalContact;
import org.cyclonedx.model.OrganizationalEntity;
import org.cyclonedx.model.Patch;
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
import org.cyclonedx.model.formulation.Workflow;
import org.cyclonedx.model.license.Acknowledgement;
import org.cyclonedx.model.license.Expression;
import org.cyclonedx.model.license.ExpressionDetail;
import org.cyclonedx.model.license.ExpressionDetailed;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class JsonParserTest
    extends AbstractParserTest
{

    @Test
    public void testValid12Bom() throws Exception {
        final File file = new File(Objects.requireNonNull(this.getClass().getResource("/bom-1.2.json")).getFile());
        final JsonParser parser = new JsonParser();
        Bom bom = parser.parse(file);
        assertTrue(parser.isValid(file, Version.VERSION_12));
    }

    @Test
    public void testValidationErrorsIncludeInstanceLocation() throws Exception {
        final String bomJson = /* language=JSON */ """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.6",
                  "components": [
                    {
                      "type": "no-such-type",
                      "name": "acme-lib"
                    }
                  ]
                }
                """;
        final List<ParseException> exceptions =
                new JsonParser().validate(bomJson, Version.VERSION_16);
        assertThat(exceptions)
                .isNotEmpty()
                .anySatisfy(e -> assertThat(e.getMessage()).startsWith("/components/0/type: "));
    }

    @Test
    public void testValid12BomWithUtf8ByteOrderMarker() throws Exception {
        final File file = new File(Objects.requireNonNull(this.getClass().getResource("/bom-1.2-utf8bom.json")).getFile());
        final JsonParser parser = new JsonParser();
        assertNotNull(parser.parse(file));
        assertNotNull(getJsonBom("bom-1.2-utf8bom.json"));
        assertTrue(parser.isValid(file, Version.VERSION_12));
    }

    @Test
    public void testParsedObjects12Bom() throws Exception {
        final Bom bom = getJsonBom("bom-1.2.json");

        assertMetadata(bom, Version.VERSION_12);

        final List<Component> components = bom.getComponents();

        // Assertions for bom.components
        assertComponent(components.get(0), Component.Type.LIBRARY, "pkg:npm/acme/component@1.0.0");

        Component c3 = components.get(2);
        assertEquals(Component.Type.LIBRARY, c3.getType());
        assertEquals("pkg:maven/org.glassfish.hk2/osgi-resource-locator@1.0.1?type=jar", c3.getBomRef());
        assertEquals("GlassFish Community", c3.getPublisher());
        assertEquals("org.glassfish.hk2", c3.getGroup());
        assertEquals("osgi-resource-locator", c3.getName());
        assertEquals("1.0.1", c3.getVersion());
        assertEquals("(CDDL-1.0 OR GPL-2.0-with-classpath-exception)",
            c3.getLicenseChoice().getExpression().getValue());

        assertServices(bom, Version.VERSION_12);

        // Assertions for bom.dependencies
        assertEquals(2, bom.getDependencies().size());
        Dependency d1 = bom.getDependencies().get(0);
        assertNotNull(d1);
        assertEquals("pkg:npm/acme/component@1.0.0", d1.getRef());
        assertEquals(1, d1.getDependencies().size());
        Dependency d11 = d1.getDependencies().get(0);
        assertEquals("pkg:npm/acme/common@1.0.0", d11.getRef());
        assertNull(d11.getDependencies());
    }

    @Test
    public void testParsedObjects13Bom() throws Exception {
        final Bom bom = getJsonBom("bom-1.3.json");

        assertMetadata(bom, Version.VERSION_13);

        assertServices(bom, Version.VERSION_13);

        final List<Component> components = bom.getComponents();
        assertEquals(3, components.size());

        assertComponent(components.get(0), Component.Type.LIBRARY, "pkg:npm/acme/component@1.0.0");

        // Assertions for bom.dependencies
        assertEquals(2, bom.getDependencies().size());
        Dependency d1 = bom.getDependencies().get(0);
        assertNotNull(d1);
        assertEquals("pkg:npm/acme/component@1.0.0", d1.getRef());
        assertEquals(1, d1.getDependencies().size());
        Dependency d11 = d1.getDependencies().get(0);
        assertEquals("pkg:npm/acme/common@1.0.0", d11.getRef());
        assertNull(d11.getDependencies());
        Dependency d2 = bom.getDependencies().get(1);
        assertEquals("pkg:npm/acme/component@2.0.0", d2.getRef());
        assertEquals(3, d2.getDependencies().size());
        Dependency d21 = d2.getDependencies().get(0);
        assertEquals("pkg:npm/acme/common@1.1.0", d21.getRef());
        Dependency d22 = d2.getDependencies().get(1);
        assertEquals("pkg:npm/acme/common@2.2.0", d22.getRef());
    }

    @Test
    public void testValidBomLink() throws Exception {
        final File file =
            new File(Objects.requireNonNull(this.getClass().getResource("/bom-1.4-bomlink.json")).getFile());
        final JsonParser parser = new JsonParser();
        Bom bom = parser.parse(file);
        assertTrue(parser.isValid(file, Version.VERSION_14));
        ExternalReference ref = bom.getComponents().get(0).getExternalReferences().get(0);
        assertEquals("bom", ref.getType().getTypeName());
        assertEquals("urn:cdx:f08a6ccd-4dce-4759-bd84-c626675d60a7/1", ref.getUrl());
    }

    @Test
    public void testParsedObjects14Bom() throws Exception {
        final Bom bom = getJsonBom("bom-1.4.json");

        assertCommonBomProperties(bom, Version.VERSION_14);

        assertMetadata(bom.getMetadata(), Version.VERSION_14);
        assertComponent(bom, Version.VERSION_14);
        assertServices(bom, Version.VERSION_14);
        assertCompositions(bom, Version.VERSION_14);
        assertVulnerabilities(bom, Version.VERSION_14);

        // Dependencies
        assertEquals(2, bom.getDependencies().size());
        Dependency d1 = bom.getDependencies().get(0);
        assertNotNull(d1);
        assertEquals("pkg:npm/acme/component@1.0.0", d1.getRef());

        //Assert Bom Properties
        assertNull(bom.getProperties());

        //Assert Annotations
        assertAnnotations(bom, Version.VERSION_14);

        //Assert Formulation
        assertFormulation(bom, Version.VERSION_14);
    }

    @Test
    public void testParsedObjects15Bom() throws Exception {
        final Bom bom = getJsonBom("bom-1.5.json");

        assertCommonBomProperties(bom, Version.VERSION_15);

        assertMetadata(bom.getMetadata(), Version.VERSION_15);
        assertComponent(bom, Version.VERSION_15);
        assertServices(bom, Version.VERSION_15);
        assertCompositions(bom, Version.VERSION_15);
        assertVulnerabilities(bom, Version.VERSION_15);

        //Assert Metadata License Choice
        assertEquals(2, bom.getMetadata().getLicenseChoice().getLicenses().size());
        assertEquals(2, bom.getMetadata().getLicenses().getLicenses().size());

        // Dependencies
        assertEquals(2, bom.getDependencies().size());
        Dependency d1 = bom.getDependencies().get(0);
        assertNotNull(d1);
        assertEquals("pkg:npm/acme/component@1.0.0", d1.getRef());

        //Assert Bom Properties
        assertEquals(bom.getProperties().size(), 1);

        //Assert Annotations
        assertAnnotations(bom, Version.VERSION_15);

        //Assert Formulation
        assertFormulation(bom, Version.VERSION_15);
    }

    @Test
    public void testParsedObjects15Bom_validTools() throws Exception {
        final Bom bom = getJsonBom("1.5/valid-metadata-tool-1.5.json");
        assertCommonBomProperties(bom, Version.VERSION_15);
        assertMetadata_validTools(bom.getMetadata());
    }

    @Test
    public void testIssue336Regression() throws Exception {
        final Bom bom = getJsonBom("regression/issue336.json");
        assertEquals("foo", bom.getMetadata().getComponent().getProperties().get(0).getName());
        assertEquals("bar", bom.getMetadata().getComponent().getProperties().get(0).getValue());
    }
    
    @Test
    public void testIssue338RegressionWithSingleTool() throws Exception {
        final Bom bom = getJsonBom("regression/issue338-single-tool.json");
        assertEquals("acme-tool-a", bom.getMetadata().getTools().get(0).getName());
    }

    @Test
    public void testIssue338RegressionWithMultipleTools() throws Exception {
        final Bom bom = getJsonBom("regression/issue338-multiple-tools.json");
        assertEquals("acme-tool-a", bom.getMetadata().getTools().get(0).getName());
        assertEquals("acme-tool-b", bom.getMetadata().getTools().get(1).getName());
    }

    @Test
    public void testIssue343Regression() throws Exception {
        final Bom bom = getJsonBom("regression/issue343-empty-hashes.json");
        assertEquals(0, bom.getComponents().get(0).getHashes().size());
    }

    @Test
    public void testIssue507Regression() throws Exception {
        final Bom bom = getJsonBom("regression/issue507.json");
        assertThat(bom.getComponents()).hasSize(1);
        assertThat(bom.getComponents().get(0).getLicenses()).isNotNull();
        assertThat(bom.getComponents().get(0).getLicenses().getLicenses()).hasSize(1);
        assertThat(bom.getComponents().get(0).getLicenses().getLicenses().get(0).getLicensing()).isNotNull();
        assertThat(bom.getComponents().get(0).getLicenses().getLicenses().get(0).getLicensing().getPurchaser()).isNotNull();
        assertThat(bom.getComponents().get(0).getLicenses().getLicenses().get(0).getLicensing().getPurchaser().getOrganization()).isNotNull();
        assertThat(bom.getComponents().get(0).getLicenses().getLicenses().get(0).getLicensing().getPurchaser().getOrganization().getContacts()).hasSize(1);
    }

    @Test
    public void schema16_license_id_acknowledgement() throws Exception {
        final Bom bom = getJsonBom("1.6/valid-license-id-1.6.json");

        assertNotNull(bom.getComponents());
        LicenseChoice lc = bom.getComponents().get(0).getLicenses();
        assertNotNull(lc.getLicenses());
        assertEquals(1, lc.getLicenses().size());

        License license = lc.getLicenses().get(0);
        assertEquals("Apache-2.0", license.getId());
        assertEquals("my-license", license.getBomRef());
        assertEquals(Acknowledgement.DECLARED, license.getAcknowledgement());
    }

    @Test
    public void schema16_license_expression_acknowledgement() throws Exception {
        final Bom bom = getJsonBom("1.6/valid-license-expression-1.6.json");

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
        final Bom bom = getJsonBom("1.7/valid-license-choice-1.7.json");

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
        final Bom bom = getJsonBom("1.7/valid-license-expression-with-text-1.7.json");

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
        final Bom bom = getJsonBom("1.7/valid-license-expression-with-licensing-1.7.json");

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
        final Bom bom = getJsonBom("1.7/valid-license-declared-concluded-mix-1.7.json");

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
        final Bom bom = getJsonBom("1.7/valid-license-choice-1.7.json");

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
        final Bom bom = getJsonBom("1.6/valid-machine-learning-considerations-env-1.6.json");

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
    public void schema16_ml() throws Exception {
        final Bom bom = getJsonBom("1.6/valid-machine-learning-1.6.json");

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
        final Bom bom = getJsonBom("1.6/valid-component-identifiers-1.6.json");

        assertIdentifiers(bom);
    }

    @Test
    public void schema16_tags() throws Exception {
        final Bom bom = getJsonBom("1.6/valid-tags-1.6.json");
        assertTags(bom);
    }

    @Test
    public void schema16_manufacture() throws Exception {
        final Bom bom = getJsonBom("1.6/valid-metadata-manufacture-1.6.json");

        assertNotNull(bom.getMetadata());
        OrganizationalEntity manufacture = bom.getMetadata().getManufacture();
        assertNotNull(manufacture);
        assertManufacturerMetadata(manufacture, Version.VERSION_16, true);
    }

    @Test
    public void schema16_manufacturer() throws Exception {
        final Bom bom = getJsonBom("1.6/valid-metadata-manufacturer-1.6.json");

        assertNotNull(bom.getMetadata());
        OrganizationalEntity manufacturer = bom.getMetadata().getManufacturer();
        assertNotNull(manufacturer);
        assertManufacturerMetadata(manufacturer, Version.VERSION_16, false);
    }

    @Test
    public void schema16_evidence() throws Exception {
        final Bom bom = getJsonBom("1.6/valid-evidence-1.6.json");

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
        final Bom bom = getJsonBom("1.7/valid-cryptography-enums-1.7.json");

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
    public void schema17_cbom_certificate_lifecycle() throws Exception {
        final Bom bom = getJsonBom("1.7/valid-cryptography-certificate-lifecycle-1.7.json");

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
        final Bom bom = getJsonBom("regression/issue562.json");
        assertEquals(2, bom.getMetadata().getToolChoice().getComponents().size());
        assertEquals(2, bom.getMetadata().getAuthors().size());
    }

    @Test
    public void testIssue815Regression() throws Exception {
        final Bom bom = getJsonBom("regression/issue815.json");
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
        final Bom bom = getJsonBom("regression/issue492.json");
        assertEquals(2, bom.getMetadata().getTools().size());
    }

    // ==================== CycloneDX 1.7 Citation Tests ====================

    @Test
    public void schema17_citations() throws Exception {
        final Bom bom = getJsonBom("1.7/valid-citations-1.7.json");

        assertNotNull(bom.getCitations());
        assertEquals(5, bom.getCitations().size());

        // Citation 1: pointers + attributedTo
        Citation c1 = bom.getCitations().get(0);
        assertEquals("citation-1", c1.getBomRef());
        assertNotNull(c1.getPointers());
        assertEquals(1, c1.getPointers().size());
        assertEquals("/components/0/name", c1.getPointers().get(0));
        assertNotNull(c1.getTimestamp());
        assertEquals("person-1", c1.getAttributedTo());
        assertNull(c1.getProcess());
        assertNotNull(c1.getNote());

        // Citation 2: pointers + process
        Citation c2 = bom.getCitations().get(1);
        assertEquals("citation-2", c2.getBomRef());
        assertNotNull(c2.getPointers());
        assertEquals("task-license-scan", c2.getProcess());
        assertNull(c2.getAttributedTo());

        // Citation 3: expressions + process
        Citation c3 = bom.getCitations().get(2);
        assertEquals("citation-3", c3.getBomRef());
        assertNotNull(c3.getExpressions());
        assertEquals(1, c3.getExpressions().size());
        assertNull(c3.getPointers());

        // Citation 4: expressions + attributedTo + process
        Citation c4 = bom.getCitations().get(3);
        assertEquals("citation-4", c4.getBomRef());
        assertNotNull(c4.getExpressions());
        assertEquals("scan-tool-1", c4.getAttributedTo());
        assertEquals("task-license-scan", c4.getProcess());
    }

    // ==================== CycloneDX 1.7 External Component Tests ====================

    @Test
    public void schema17_component_external_with_versionRange() throws Exception {
        final Bom bom = getJsonBom("1.7/valid-component-external-with-versionRange.json");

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
        final Bom bom = getJsonBom("1.7/valid-component-external-with-version.json");

        assertNotNull(bom.getComponents());
        assertEquals(1, bom.getComponents().size());

        Component c = bom.getComponents().get(0);
        assertEquals("Ubuntu", c.getName());
        assertEquals(true, c.getIsExternal());
        assertEquals("24.04", c.getVersion());
        assertNull(c.getVersionRange());
    }

    @Test
    public void schema17_component_external_without_version() throws Exception {
        final Bom bom = getJsonBom("1.7/valid-component-external-without-version.json");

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
        final Bom bom = getJsonBom("1.7/valid-external-reference-properties-1.7.json");

        assertNotNull(bom.getComponents());
        assertEquals(1, bom.getComponents().size());

        Component c = bom.getComponents().get(0);
        assertNotNull(c.getExternalReferences());
        assertEquals(1, c.getExternalReferences().size());

        ExternalReference ref = c.getExternalReferences().get(0);
        assertEquals(ExternalReference.Type.COMPONENT_ANALYSIS_REPORT, ref.getType());
        assertEquals("http://example.com/extref/component-analysis-report", ref.getUrl());
        assertNotNull(ref.getProperties());
        assertEquals(2, ref.getProperties().size());
        assertEquals("author", ref.getProperties().get(0).getName());
        assertEquals("John Doe", ref.getProperties().get(0).getValue());
        assertEquals("timestamp", ref.getProperties().get(1).getName());
    }

    @Test
    public void schema17_metadata_distribution() throws Exception {
        final Bom bom = getJsonBom("1.7/valid-metadata-distribution-1.7.json");

        assertNotNull(bom.getMetadata());
        assertNotNull(bom.getMetadata().getDistributionConstraints());
        assertEquals(TlpClassification.RED, bom.getMetadata().getDistributionConstraints().getTlp());
    }

    // ==================== CycloneDX 1.7 Patent Tests ====================

    @Test
    public void schema17_patent() throws Exception {
        final Bom bom = getJsonBom("1.7/valid-patent-1.7.json");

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

        PatentAssertion pa2 = comp.getPatentAssertions().get(1);
        assertEquals(PatentAssertion.AssertionType.LICENSE, pa2.getAssertionType());

        // Service patent assertions
        assertNotNull(bom.getServices());
        assertNotNull(bom.getServices().get(0).getPatentAssertions());
        assertEquals(1, bom.getServices().get(0).getPatentAssertions().size());
        PatentAssertion pa3 = bom.getServices().get(0).getPatentAssertions().get(0);
        assertEquals(PatentAssertion.AssertionType.EXCLUSIVE_RIGHTS, pa3.getAssertionType());
    }

    @Test
    void parseShouldReturnMutablePedigreeLists() throws Exception {
        final String json = /* language=JSON */ """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.6",
                  "version": 1,
                  "components": [
                    {
                      "type": "library",
                      "name": "lib",
                      "pedigree": {
                        "commits": [{"uid": "u1"}],
                        "patches": [{"type": "backport"}]
                      }
                    }
                  ]
                }
                """;

        final Pedigree pedigree = new JsonParser().parse(json.getBytes(StandardCharsets.UTF_8))
                .getComponents().get(0).getPedigree();

        pedigree.getCommits().add(new Commit());
        pedigree.getPatches().add(new Patch());

        assertThat(pedigree.getCommits()).hasSize(2);
        assertThat(pedigree.getPatches()).hasSize(2);
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"oops\"", "{\"uid\": \"u1\"}"})
    void parseShouldRejectNonArrayPedigreeCommits(String commits) {
        final String json = /* language=JSON */ """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.6",
                  "version": 1,
                  "components": [
                    {
                      "type": "library",
                      "name": "lib",
                      "pedigree": {
                        "commits": %s
                      }
                    }
                  ]
                }
                """.formatted(commits);

        assertThatExceptionOfType(ParseException.class)
                .isThrownBy(() -> new JsonParser().parse(json.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void parseShouldDeserializePedigreeComponents() throws Exception {
        final byte[] json = /* language=JSON */ """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.6",
                  "version": 1,
                  "components": [
                    {
                      "type": "library",
                      "name": "lib",
                      "pedigree": {
                        "ancestors": [
                          {"type": "library", "name": "a"},
                          {"type": "library", "name": "b"}
                        ],
                        "descendants": [
                          {"type": "library", "name": "c"}
                        ],
                        "variants": []
                      }
                    }
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new JsonParser();
        assertThat(parser.validate(json, Version.VERSION_16)).isEmpty();

        final Pedigree pedigree = parser.parse(json).getComponents().get(0).getPedigree();
        assertThat(pedigree.getAncestors().getComponents()).extracting(Component::getName).containsExactly("a", "b");
        assertThat(pedigree.getDescendants().getComponents()).extracting(Component::getName).containsExactly("c");
        assertThat(pedigree.getVariants().getComponents()).isEmpty();
    }

    @Test
    void parseShouldDeserializeVulnerabilityProofOfConcept() throws Exception {
        final byte[] json = /* language=JSON */ """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.6",
                  "version": 1,
                  "vulnerabilities": [
                    {
                      "id": "CVE-1",
                      "proofOfConcept": {
                        "reproductionSteps": "run it"
                      }
                    }
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new JsonParser();
        assertThat(parser.validate(json, Version.VERSION_16)).isEmpty();

        assertThat(parser.parse(json).getVulnerabilities().get(0).getProofOfConcept().getReproductionSteps())
                .isEqualTo("run it");
    }

    @Test
    void parseShouldDeserializeCustomLifecycleWithoutDescription() throws Exception {
        final byte[] json = /* language=JSON */ """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.6",
                  "version": 1,
                  "metadata": {
                    "lifecycles": [
                      {"phase": "build"},
                      {"name": "staging"},
                      {"name": "prod", "description": "Production"}
                    ]
                  }
                }
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new JsonParser();
        assertThat(parser.validate(json, Version.VERSION_16)).isEmpty();

        assertThat(parser.parse(json).getMetadata().getLifecycles().getLifecycleChoice())
                .extracting(LifecycleChoice::getPhase, LifecycleChoice::getName, LifecycleChoice::getDescription)
                .containsExactly(
                        tuple(LifecycleChoice.Phase.BUILD, null, null),
                        tuple(null, "staging", null),
                        tuple(null, "prod", "Production"));
    }

    @Test
    void parseShouldNotInventMetadataTimestamp() throws Exception {
        final byte[] json = /* language=JSON */ """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.6",
                  "version": 1,
                  "metadata": {
                    "component": {"type": "application", "name": "app"}
                  }
                }
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new JsonParser();
        assertThat(parser.validate(json, Version.VERSION_16)).isEmpty();

        assertThat(parser.parse(json).getMetadata().getTimestamp()).isNull();
    }

    @Test
    void parseShouldDeserializeServiceAndEvidenceLicenseChoices() throws Exception {
        final byte[] json = /* language=JSON */ """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.7",
                  "version": 1,
                  "components": [
                    {
                      "type": "library",
                      "name": "lib",
                      "evidence": {
                        "licenses": [
                          {"license": {"id": "MIT"}},
                          {"expression": "Apache-2.0"},
                          {
                            "expression": "MIT OR Apache-2.0",
                            "expressionDetails": [{"licenseIdentifier": "MIT", "url": "https://example.com/mit"}]
                          }
                        ]
                      }
                    }
                  ],
                  "services": [
                    {
                      "name": "svc",
                      "licenses": [
                        {"expression": "MIT"},
                        {"expression": "Apache-2.0"}
                      ]
                    }
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new JsonParser();
        assertThat(parser.validate(json, Version.VERSION_17)).isEmpty();

        final Bom bom = parser.parse(json);
        assertThat(bom.getComponents().get(0).getEvidence().getLicenses().getItems())
                .extracting(LicenseItem::getType)
                .containsExactly(LicenseItemType.LICENSE, LicenseItemType.EXPRESSION, LicenseItemType.EXPRESSION_DETAILED);
        assertThat(bom.getServices().get(0).getLicenses().getItems())
                .extracting(item -> item.getExpression().getValue())
                .containsExactly("MIT", "Apache-2.0");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "\"metadata\": {\"timestamp\": \"oops\"}",
            "\"vulnerabilities\": [{\"created\": \"oops\"}]",
            "\"vulnerabilities\": [{\"published\": \"oops\"}]",
            "\"vulnerabilities\": [{\"updated\": \"oops\"}]",
            "\"vulnerabilities\": [{\"rejected\": \"oops\"}]",
            "\"vulnerabilities\": [{\"analysis\": {\"firstIssued\": \"oops\"}}]",
            "\"vulnerabilities\": [{\"analysis\": {\"lastUpdated\": \"oops\"}}]"
    })
    void parseShouldRejectInvalidTimestamps(String content) {
        final String json = """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.6",
                  "version": 1,
                  %s
                }
                """.formatted(content);

        assertThatExceptionOfType(ParseException.class)
                .isThrownBy(() -> new JsonParser().parse(json.getBytes(StandardCharsets.UTF_8)));
    }

    @ParameterizedTest
    @CsvSource({
            "2025-07-30T11:18:17.121301+00:00, 2025-07-30T11:18:17.121Z",
            "2025-07-30T11:18:17.123456789Z,   2025-07-30T11:18:17.123Z",
            "2025-07-30T11:18:17.1Z,           2025-07-30T11:18:17.100Z",
            "2025-07-30T13:18:17+02:00,        2025-07-30T11:18:17Z",
            "2025-07-30T11:18:17,              2025-07-30T11:18:17Z"
    })
    void parseShouldDeserializeMetadataTimestamp(String timestamp, String expectedInstant) throws Exception {
        final String json = """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.6",
                  "version": 1,
                  "metadata": {"timestamp": "%s"}
                }
                """.formatted(timestamp);

        assertThat(new JsonParser().parse(json.getBytes(StandardCharsets.UTF_8)).getMetadata().getTimestamp())
                .isEqualTo(Date.from(Instant.parse(expectedInstant)));
    }

    @Test
    void parseShouldDeserializeLicenseExpressions() throws Exception {
        final byte[] json = /* language=JSON */ """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.6",
                  "version": 1,
                  "components": [
                    {
                      "type": "library",
                      "name": "a",
                      "licenses": [{"expression": " MIT OR Apache-2.0 "}]
                    },
                    {
                      "type": "library",
                      "name": "b",
                      "licenses": [{"expression": "MIT", "acknowledgement": "concluded", "bom-ref": "expr"}]
                    }
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new JsonParser();
        assertThat(parser.validate(json, Version.VERSION_16)).isEmpty();

        assertThat(parser.parse(json).getComponents())
                .extracting(component -> component.getLicenses().getItems().get(0).getExpression())
                .extracting(Expression::getValue, Expression::getAcknowledgement, Expression::getBomRef)
                .containsExactly(
                        tuple("MIT OR Apache-2.0", null, null),
                        tuple("MIT", Acknowledgement.CONCLUDED, "expr"));
    }

    @Test
    void parseShouldDeserializeNullLicenseExpression() throws Exception {
        final byte[] json = /* language=JSON */ """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.6",
                  "version": 1,
                  "components": [
                    {
                      "type": "library",
                      "name": "lib",
                      "licenses": [{"expression": null}]
                    }
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8);

        assertThat(new JsonParser().parse(json).getComponents().get(0).getLicenses().getItems())
                .singleElement().extracting(item -> item.getExpression().getValue()).isNull();
    }

    @Test
    void parseShouldDeserializeNullEthicalConsiderationName() throws Exception {
        final byte[] json = /* language=JSON */ """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.6",
                  "version": 1,
                  "components": [
                    {
                      "type": "machine-learning-model",
                      "name": "model",
                      "modelCard": {"considerations": {"ethicalConsiderations": [{"name": null}]}}
                    }
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8);

        assertThat(new JsonParser().parse(json).getComponents().get(0).getModelCard().getConsiderations()
                .getEthicalConsiderations()).singleElement().extracting("name").isNull();
    }

    @Test
    void parseShouldSkipUnknownObjectFields() throws Exception {
        final byte[] json = /* language=JSON */ """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.6",
                  "version": 1,
                  "components": [
                    {
                      "type": "library",
                      "x-unknown": {"name": "unknown", "version": "unknown"},
                      "name": "lib",
                      "version": "1.0"
                    }
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8);

        assertThat(new JsonParser().parse(json).getComponents())
                .extracting("name", "version")
                .containsExactly(tuple("lib", "1.0"));
    }

    @Test
    void parseShouldDeserializeOrganizationalEntities() throws Exception {
        final byte[] json = /* language=JSON */ """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.6",
                  "version": 1,
                  "components": [
                    {
                      "type": "library",
                      "name": "lib",
                      "supplier": {
                        "bom-ref": "supplier",
                        "name": "Acme",
                        "address": {"country": "DE", "locality": "Berlin"},
                        "url": ["https://a.example.com", "https://b.example.com"],
                        "contact": [{"name": "a"}, {"name": "b", "email": "b@example.com"}]
                      }
                    }
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new JsonParser();
        assertThat(parser.validate(json, Version.VERSION_16)).isEmpty();

        final OrganizationalEntity supplier = parser.parse(json).getComponents().get(0).getSupplier();
        assertThat(supplier.getBomRef()).isEqualTo("supplier");
        assertThat(supplier.getName()).isEqualTo("Acme");
        assertThat(supplier.getAddress().getCountry()).isEqualTo("DE");
        assertThat(supplier.getAddress().getLocality()).isEqualTo("Berlin");
        assertThat(supplier.getUrls()).containsExactly("https://a.example.com", "https://b.example.com");
        assertThat(supplier.getContacts())
                .extracting(OrganizationalContact::getName, OrganizationalContact::getEmail)
                .containsExactly(tuple("a", null), tuple("b", "b@example.com"));
    }

    @Test
    void parseShouldDeserializePatentOrganizationalChoices() throws Exception {
        final Bom bom = getJsonBom("1.7/valid-patent-1.7.json");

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
        final byte[] json = /* language=JSON */ """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.7",
                  "version": 1,
                  "components": [
                    {
                      "type": "library",
                      "name": "lib",
                      "patentAssertions": [
                        {
                          "bom-ref": "assertion",
                          "assertionType": "ownership",
                          "patentRefs": ["patent-1", "patent-2"],
                          "asserter": {"name": "Jane Smith", "email": "jane@example.com"},
                          "notes": "Some notes."
                        },
                        {
                          "assertionType": "license",
                          "asserter": {"bom-ref": "org-acme", "url": ["https://acme.example"], "contact": [{"name": "Jane Doe"}]}
                        }
                      ]
                    }
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new JsonParser();
        assertThat(parser.validate(json, Version.VERSION_17)).isEmpty();

        final List<PatentAssertion> assertions = parser.parse(json).getComponents().get(0).getPatentAssertions();
        final PatentAssertion assertion = assertions.get(0);
        assertThat(assertion.getBomRef()).isEqualTo("assertion");
        assertThat(assertion.getAssertionType()).isEqualTo(PatentAssertion.AssertionType.OWNERSHIP);
        assertThat(assertion.getPatentRefs()).containsExactly("patent-1", "patent-2");
        assertThat(assertion.getNotes()).isEqualTo("Some notes.");

        final OrganizationalChoice asserter = assertion.getAsserter();
        assertThat(asserter.getOrganization()).isNull();
        assertThat(asserter.getIndividual().getName()).isEqualTo("Jane Smith");
        assertThat(asserter.getIndividual().getEmail()).isEqualTo("jane@example.com");

        final OrganizationalChoice namelessAsserter = assertions.get(1).getAsserter();
        assertThat(namelessAsserter.getIndividual()).isNull();
        assertThat(namelessAsserter.getOrganization().getBomRef()).isEqualTo("org-acme");
        assertThat(namelessAsserter.getOrganization().getUrls()).containsExactly("https://acme.example");
        assertThat(namelessAsserter.getOrganization().getContacts())
                .extracting(OrganizationalContact::getName).containsExactly("Jane Doe");
    }

    @Test
    void parseShouldDeserializeModelCardDatasets() throws Exception {
        final byte[] json = /* language=JSON */ """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.6",
                  "version": 1,
                  "components": [
                    {
                      "type": "machine-learning-model",
                      "name": "model",
                      "modelCard": {
                        "modelParameters": {
                          "datasets": [
                            {"ref": "dataset-a"},
                            {"type": "dataset", "name": "Training Data"}
                          ]
                        }
                      }
                    }
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new JsonParser();
        assertThat(parser.validate(json, Version.VERSION_16)).isEmpty();

        final List<DatasetChoice> datasets = parser.parse(json).getComponents().get(0)
                .getModelCard().getModelParameters().getDatasets();
        assertThat(datasets)
                .extracting(DatasetChoice::getRef, dataset -> dataset.getComponentData() == null ? null : dataset.getComponentData().getName())
                .containsExactly(tuple("dataset-a", null), tuple(null, "Training Data"));
    }

    @Test
    void parseShouldRejectScalarModelCardDatasets() {
        final byte[] json = /* language=JSON */ """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.6",
                  "version": 1,
                  "components": [
                    {
                      "type": "machine-learning-model",
                      "name": "model",
                      "modelCard": {
                        "modelParameters": {
                          "datasets": ["dataset-a"]
                        }
                      }
                    }
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8);

        assertThatExceptionOfType(ParseException.class).isThrownBy(() -> new JsonParser().parse(json));
    }

    @Test
    void parseShouldDeserializeFormulationResourceReferences() throws Exception {
        final Workflow workflow = getJsonBom("1.6/valid-formulation-1.6.json").getFormulation().get(0).getWorkflows().get(0);

        assertThat(workflow.getTasks().get(0).getInputs().get(0).getResource().getRef()).isEqualTo("component-a");
        assertThat(workflow.getTrigger().getEvent().getSource().getRef()).isEqualTo("component-g");
        assertThat(workflow.getTrigger().getEvent().getTarget().getRef()).isEqualTo("component-h");
        assertThat(workflow.getTrigger().getInputs().get(0).getSource().getExternalReference()).isNull();
    }

    @Test
    void parseShouldDeserializeEvidenceIdentities() throws Exception {
        final byte[] json = /* language=JSON */ """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.6",
                  "version": 1,
                  "components": [
                    {
                      "type": "library",
                      "name": "lib",
                      "evidence": {
                        "identity": [
                          {
                            "field": "purl",
                            "confidence": 1,
                            "concludedValue": "pkg:maven/acme/lib@1.0",
                            "methods": [
                              {"technique": "filename", "confidence": 0.5, "value": "lib-1.0.jar"},
                              {"technique": "hash-comparison", "confidence": 1, "value": "abc"}
                            ],
                            "tools": ["tool-a", "tool-b"]
                          },
                          {
                            "field": "name",
                            "confidence": 0.5
                          }
                        ]
                      }
                    }
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new JsonParser();
        assertThat(parser.validate(json, Version.VERSION_16)).isEmpty();

        final List<Identity> identities = parser.parse(json).getComponents().get(0).getEvidence().getIdentities();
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

    @Test
    void parseShouldDeserializeSingleEvidenceIdentityOfSpec15() throws Exception {
        final byte[] json = /* language=JSON */ """
                {
                  "bomFormat": "CycloneDX",
                  "specVersion": "1.5",
                  "version": 1,
                  "components": [
                    {
                      "type": "library",
                      "name": "lib",
                      "evidence": {
                        "identity": {"field": "purl", "confidence": 1}
                      }
                    }
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8);

        final var parser = new JsonParser();
        assertThat(parser.validate(json, Version.VERSION_15)).isEmpty();

        assertThat(parser.parse(json).getComponents().get(0).getEvidence().getIdentities())
                .extracting(Identity::getField, Identity::getConfidence)
                .containsExactly(tuple(Identity.Field.PURL, 1.0));
    }
}
