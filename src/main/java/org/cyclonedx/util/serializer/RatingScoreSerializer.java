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
package org.cyclonedx.util.serializer;

import java.io.IOException;
import java.math.BigDecimal;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import com.fasterxml.jackson.dataformat.xml.ser.ToXmlGenerator;

public class RatingScoreSerializer extends StdSerializer<Double>
{
  public RatingScoreSerializer() {
    super(Double.class);
  }

  @Override
  public void serialize(final Double score, final JsonGenerator generator, final SerializerProvider provider)
      throws IOException
  {
    if (generator instanceof ToXmlGenerator && Double.isFinite(score)) {
      // XML Schema's decimal type does not permit exponent notation.
      generator.writeNumber(BigDecimal.valueOf(score).toPlainString());
    } else {
      generator.writeNumber(score.doubleValue());
    }
  }
}
