package org.cyclonedx.model.component.crypto;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.cyclonedx.model.component.crypto.enums.CertificateLifecycleState;

/**
 * A certificate lifecycle state. Set either {@code state} (a pre-defined state) or {@code name} and optionally
 * {@code description} (a custom state). Either form may have a {@code reason}.
 *
 * @since 13.6.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
// NON_NULL, not NON_EMPTY: an empty name is kept because it is required in the custom state form.
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"state", "name", "description", "reason"})
public class CertificateState
{
  private CertificateLifecycleState state;

  private String name;

  private String description;

  private String reason;

  public CertificateLifecycleState getState() {
    return state;
  }

  public void setState(final CertificateLifecycleState state) {
    this.state = state;
  }

  public String getName() {
    return name;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(final String description) {
    this.description = description;
  }

  public String getReason() {
    return reason;
  }

  public void setReason(final String reason) {
    this.reason = reason;
  }

  @Override
  public boolean equals(final Object object) {
    if (this == object) {
      return true;
    }
    if (!(object instanceof CertificateState)) {
      return false;
    }
    CertificateState that = (CertificateState) object;
    return state == that.state && Objects.equals(name, that.name) &&
        Objects.equals(description, that.description) && Objects.equals(reason, that.reason);
  }

  @Override
  public int hashCode() {
    return Objects.hash(state, name, description, reason);
  }
}
