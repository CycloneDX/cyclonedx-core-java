package org.cyclonedx.model.component.crypto;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.cyclonedx.model.component.crypto.enums.CommonExtensionName;

/**
 * A certificate extension. Set either {@code commonExtensionName} and {@code commonExtensionValue} (a common
 * extension) or {@code customExtensionName} and optionally {@code customExtensionValue} (a custom extension).
 *
 * @since 13.6.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
// NON_NULL, not NON_EMPTY: empty commonExtensionValue and customExtensionName are kept because they are required.
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"commonExtensionName", "commonExtensionValue", "customExtensionName", "customExtensionValue"})
public class CertificateExtension
{
  private CommonExtensionName commonExtensionName;

  private String commonExtensionValue;

  private String customExtensionName;

  private String customExtensionValue;

  public CommonExtensionName getCommonExtensionName() {
    return commonExtensionName;
  }

  public void setCommonExtensionName(final CommonExtensionName commonExtensionName) {
    this.commonExtensionName = commonExtensionName;
  }

  public String getCommonExtensionValue() {
    return commonExtensionValue;
  }

  public void setCommonExtensionValue(final String commonExtensionValue) {
    this.commonExtensionValue = commonExtensionValue;
  }

  public String getCustomExtensionName() {
    return customExtensionName;
  }

  public void setCustomExtensionName(final String customExtensionName) {
    this.customExtensionName = customExtensionName;
  }

  public String getCustomExtensionValue() {
    return customExtensionValue;
  }

  public void setCustomExtensionValue(final String customExtensionValue) {
    this.customExtensionValue = customExtensionValue;
  }

  @Override
  public boolean equals(final Object object) {
    if (this == object) {
      return true;
    }
    if (!(object instanceof CertificateExtension)) {
      return false;
    }
    CertificateExtension that = (CertificateExtension) object;
    return commonExtensionName == that.commonExtensionName &&
        Objects.equals(commonExtensionValue, that.commonExtensionValue) &&
        Objects.equals(customExtensionName, that.customExtensionName) &&
        Objects.equals(customExtensionValue, that.customExtensionValue);
  }

  @Override
  public int hashCode() {
    return Objects.hash(commonExtensionName, commonExtensionValue, customExtensionName, customExtensionValue);
  }
}
