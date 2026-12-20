package org.cyclonedx.model.component.crypto.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum CertificateLifecycleState
{
  @JsonProperty("pre-activation")
  PRE_ACTIVATION("pre-activation",
      "The certificate has been issued by the issuing certificate authority (CA) but has not been authorized for use."),
  @JsonProperty("active")
  ACTIVE("active",
      "The certificate may be used to cryptographically protect information, cryptographically process previously protected information, or both."),
  @JsonProperty("suspended")
  SUSPENDED("suspended", "The use of a certificate may be suspended for several possible reasons."),
  @JsonProperty("deactivated")
  DEACTIVATED("deactivated",
      "Certificates in the deactivated state shall not be used to apply cryptographic protection but, in some cases, may be used to process cryptographically protected information."),
  @JsonProperty("revoked")
  REVOKED("revoked",
      "A revoked certificate is a digital certificate that has been invalidated by the issuing certificate authority (CA) before its scheduled expiration date."),
  @JsonProperty("destroyed")
  DESTROYED("destroyed", "The certificate has been destroyed.");

  private final String name;
  private final String description;

  CertificateLifecycleState(String name, String description) {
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
