package org.cyclonedx.util.serializer;

import java.io.IOException;
import java.util.List;

import javax.xml.namespace.QName;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import com.fasterxml.jackson.dataformat.xml.ser.ToXmlGenerator;
import org.cyclonedx.model.component.crypto.CertificateExtension;

/**
 * Serializes CertificateProperties.certificateExtensions.
 * - JSON: "certificateExtensions": [...]
 * - XML: certificateExtensions-certificateExtension
 * The XML item name is set here because the deprecated "certificateExtension" field uses the same
 * element name, a naming conflict that standard Jackson annotations cannot resolve (see AuthorsSerializer).
 *
 * @since 13.6.0
 */
public class CertificateExtensionsSerializer extends StdSerializer<List<CertificateExtension>>
{
  @SuppressWarnings("unchecked")
  public CertificateExtensionsSerializer() {
    super((Class<List<CertificateExtension>>) (Class<?>) List.class);
  }

  @Override
  public void serialize(
      final List<CertificateExtension> extensions, final JsonGenerator gen, final SerializerProvider provider)
      throws IOException
  {
    if (extensions == null || extensions.isEmpty()) {
      return;
    }
    gen.writeStartArray();
    for (CertificateExtension extension : extensions) {
      if (extension == null) {
        continue;
      }
      if (gen instanceof ToXmlGenerator) {
        ((ToXmlGenerator) gen).setNextName(new QName("certificateExtension"));
      }
      provider.defaultSerializeValue(extension, gen);
    }
    gen.writeEndArray();
  }

  @Override
  public boolean isEmpty(final SerializerProvider provider, final List<CertificateExtension> value) {
    return value == null || value.isEmpty();
  }
}
