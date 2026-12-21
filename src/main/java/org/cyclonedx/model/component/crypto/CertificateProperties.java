package org.cyclonedx.model.component.crypto;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import org.cyclonedx.Version;
import org.cyclonedx.model.Hash;
import org.cyclonedx.model.VersionFilter;
import org.cyclonedx.util.serializer.CertificateExtensionsSerializer;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
    "serialNumber",
    "subjectName",
    "issuerName",
    "notValidBefore",
    "notValidAfter",
    "signatureAlgorithmRef",
    "subjectPublicKeyRef",
    "certificateFormat",
    "certificateExtension",
    "certificateFileExtension",
    "fingerprint",
    "certificateState",
    "creationDate",
    "activationDate",
    "deactivationDate",
    "revocationDate",
    "destructionDate",
    "certificateExtensions",
    "relatedCryptographicAssets"
    })
public class CertificateProperties
{
  @VersionFilter(Version.VERSION_17)
  private String serialNumber;

  private String subjectName;

  private String issuerName;

  private String notValidBefore;

  private String notValidAfter;

  private String  signatureAlgorithmRef;

  private String subjectPublicKeyRef;

  private String certificateFormat;

  private String certificateExtension;

  @VersionFilter(Version.VERSION_17)
  private String certificateFileExtension;

  @VersionFilter(Version.VERSION_17)
  private Hash fingerprint;

  @VersionFilter(Version.VERSION_17)
  @JacksonXmlElementWrapper(useWrapping = false)
  private List<CertificateState> certificateState;

  @VersionFilter(Version.VERSION_17)
  private String creationDate;

  @VersionFilter(Version.VERSION_17)
  private String activationDate;

  @VersionFilter(Version.VERSION_17)
  private String deactivationDate;

  @VersionFilter(Version.VERSION_17)
  private String revocationDate;

  @VersionFilter(Version.VERSION_17)
  private String destructionDate;

  @VersionFilter(Version.VERSION_17)
  @JsonSerialize(using = CertificateExtensionsSerializer.class)
  private List<CertificateExtension> certificateExtensions;

  @VersionFilter(Version.VERSION_17)
  private List<RelatedCryptographicAsset> relatedCryptographicAssets;

  public String getSerialNumber() {
    return serialNumber;
  }

  public void setSerialNumber(final String serialNumber) {
    this.serialNumber = serialNumber;
  }

  public String getSubjectName() {
    return subjectName;
  }

  public void setSubjectName(final String subjectName) {
    this.subjectName = subjectName;
  }

  public String getIssuerName() {
    return issuerName;
  }

  public void setIssuerName(final String issuerName) {
    this.issuerName = issuerName;
  }

  public String getNotValidBefore() {
    return notValidBefore;
  }

  public void setNotValidBefore(final String notValidBefore) {
    this.notValidBefore = notValidBefore;
  }

  public String getNotValidAfter() {
    return notValidAfter;
  }

  public void setNotValidAfter(final String notValidAfter) {
    this.notValidAfter = notValidAfter;
  }

  public String getSignatureAlgorithmRef() {
    return signatureAlgorithmRef;
  }

  public void setSignatureAlgorithmRef(final String signatureAlgorithmRef) {
    this.signatureAlgorithmRef = signatureAlgorithmRef;
  }

  public String getSubjectPublicKeyRef() {
    return subjectPublicKeyRef;
  }

  public void setSubjectPublicKeyRef(final String subjectPublicKeyRef) {
    this.subjectPublicKeyRef = subjectPublicKeyRef;
  }

  public String getCertificateFormat() {
    return certificateFormat;
  }

  public void setCertificateFormat(final String certificateFormat) {
    this.certificateFormat = certificateFormat;
  }

  public String getCertificateExtension() {
    return certificateExtension;
  }

  public void setCertificateExtension(final String certificateExtension) {
    this.certificateExtension = certificateExtension;
  }

  public String getCertificateFileExtension() {
    return certificateFileExtension;
  }

  public void setCertificateFileExtension(final String certificateFileExtension) {
    this.certificateFileExtension = certificateFileExtension;
  }

  public Hash getFingerprint() {
    return fingerprint;
  }

  public void setFingerprint(final Hash fingerprint) {
    this.fingerprint = fingerprint;
  }

  public List<CertificateState> getCertificateState() {
    return certificateState;
  }

  public void setCertificateState(final List<CertificateState> certificateState) {
    this.certificateState = certificateState;
  }

  public String getCreationDate() {
    return creationDate;
  }

  public void setCreationDate(final String creationDate) {
    this.creationDate = creationDate;
  }

  public String getActivationDate() {
    return activationDate;
  }

  public void setActivationDate(final String activationDate) {
    this.activationDate = activationDate;
  }

  public String getDeactivationDate() {
    return deactivationDate;
  }

  public void setDeactivationDate(final String deactivationDate) {
    this.deactivationDate = deactivationDate;
  }

  public String getRevocationDate() {
    return revocationDate;
  }

  public void setRevocationDate(final String revocationDate) {
    this.revocationDate = revocationDate;
  }

  public String getDestructionDate() {
    return destructionDate;
  }

  public void setDestructionDate(final String destructionDate) {
    this.destructionDate = destructionDate;
  }

  public List<CertificateExtension> getCertificateExtensions() {
    return certificateExtensions;
  }

  public void setCertificateExtensions(final List<CertificateExtension> certificateExtensions) {
    this.certificateExtensions = certificateExtensions;
  }

  @JacksonXmlElementWrapper(localName = "relatedCryptographicAssets")
  @JacksonXmlProperty(localName = "relatedCryptographicAsset")
  public List<RelatedCryptographicAsset> getRelatedCryptographicAssets() {
    return relatedCryptographicAssets;
  }

  public void setRelatedCryptographicAssets(final List<RelatedCryptographicAsset> relatedCryptographicAssets) {
    this.relatedCryptographicAssets = relatedCryptographicAssets;
  }

  @Override
  public boolean equals(final Object object) {
    if (this == object) {
      return true;
    }
    if (!(object instanceof CertificateProperties)) {
      return false;
    }
    CertificateProperties that = (CertificateProperties) object;
    return Objects.equals(serialNumber, that.serialNumber) &&
        Objects.equals(subjectName, that.subjectName) &&
        Objects.equals(issuerName, that.issuerName) &&
        Objects.equals(notValidBefore, that.notValidBefore) &&
        Objects.equals(notValidAfter, that.notValidAfter) &&
        Objects.equals(signatureAlgorithmRef, that.signatureAlgorithmRef) &&
        Objects.equals(subjectPublicKeyRef, that.subjectPublicKeyRef) &&
        Objects.equals(certificateFormat, that.certificateFormat) &&
        Objects.equals(certificateExtension, that.certificateExtension) &&
        Objects.equals(certificateFileExtension, that.certificateFileExtension) &&
        Objects.equals(fingerprint, that.fingerprint) &&
        Objects.equals(certificateState, that.certificateState) &&
        Objects.equals(creationDate, that.creationDate) &&
        Objects.equals(activationDate, that.activationDate) &&
        Objects.equals(deactivationDate, that.deactivationDate) &&
        Objects.equals(revocationDate, that.revocationDate) &&
        Objects.equals(destructionDate, that.destructionDate) &&
        Objects.equals(certificateExtensions, that.certificateExtensions) &&
        Objects.equals(relatedCryptographicAssets, that.relatedCryptographicAssets);
  }

  @Override
  public int hashCode() {
    return Objects.hash(serialNumber, subjectName, issuerName, notValidBefore, notValidAfter, signatureAlgorithmRef,
        subjectPublicKeyRef, certificateFormat, certificateExtension, certificateFileExtension, fingerprint,
        certificateState, creationDate, activationDate, deactivationDate, revocationDate, destructionDate,
        certificateExtensions, relatedCryptographicAssets);
  }
}
