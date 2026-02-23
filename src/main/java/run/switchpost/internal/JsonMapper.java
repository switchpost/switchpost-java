package run.switchpost.internal;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/** Provides a singleton {@link ObjectMapper} configured for the SwitchPost API wire format. */
public final class JsonMapper {

  private static final ObjectMapper INSTANCE = createMapper();

  private JsonMapper() {}

  /** Returns the shared, thread-safe ObjectMapper instance. */
  public static ObjectMapper instance() {
    return INSTANCE;
  }

  private static ObjectMapper createMapper() {
    return new ObjectMapper()
        .registerModule(new JavaTimeModule())
        .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
        .setSerializationInclusion(JsonInclude.Include.NON_NULL)
        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
  }
}
