package org.cyclonedx.model.component.crypto.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum CommonExtensionName
{
  @JsonProperty("basicConstraints")
  BASIC_CONSTRAINTS("basicConstraints", "Specifies whether a certificate can be used as a CA certificate or not."),
  @JsonProperty("keyUsage")
  KEY_USAGE("keyUsage", "Specifies the allowed uses of the public key in the certificate."),
  @JsonProperty("extendedKeyUsage")
  EXTENDED_KEY_USAGE("extendedKeyUsage", "Specifies additional purposes for which the public key can be used."),
  @JsonProperty("subjectAlternativeName")
  SUBJECT_ALTERNATIVE_NAME("subjectAlternativeName",
      "Allows inclusion of additional names to identify the entity associated with the certificate."),
  @JsonProperty("authorityKeyIdentifier")
  AUTHORITY_KEY_IDENTIFIER("authorityKeyIdentifier", "Identifies the public key of the CA that issued the certificate."),
  @JsonProperty("subjectKeyIdentifier")
  SUBJECT_KEY_IDENTIFIER("subjectKeyIdentifier",
      "Identifies the public key associated with the entity the certificate was issued to."),
  @JsonProperty("authorityInformationAccess")
  AUTHORITY_INFORMATION_ACCESS("authorityInformationAccess", "Contains CA issuers and OCSP information."),
  @JsonProperty("certificatePolicies")
  CERTIFICATE_POLICIES("certificatePolicies",
      "Defines the policies under which the certificate was issued and can be used."),
  @JsonProperty("crlDistributionPoints")
  CRL_DISTRIBUTION_POINTS("crlDistributionPoints",
      "Contains one or more URLs where a Certificate Revocation List (CRL) can be obtained."),
  @JsonProperty("signedCertificateTimestamp")
  SIGNED_CERTIFICATE_TIMESTAMP("signedCertificateTimestamp",
      "Shows that the certificate has been publicly logged, which helps prevent the issuance of rogue certificates by a CA. Log ID, timestamp and signature as proof.");

  private final String name;
  private final String description;

  CommonExtensionName(String name, String description) {
    this.name = name;
    this.description = description;
  }

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }
}
