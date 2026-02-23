package run.switchpost.models;

/** Parameters for submitting a task run. */
public final class SubmitRunParams {

  private final Object payload;
  private final String webhookUrl;

  private SubmitRunParams(Builder builder) {
    this.payload = builder.payload;
    this.webhookUrl = builder.webhookUrl;
  }

  /** JSON payload for the run. */
  public Object payload() {
    return payload;
  }

  /** Optional webhook URL to notify on completion. */
  public String webhookUrl() {
    return webhookUrl;
  }

  /** Create a new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builder for {@link SubmitRunParams}. */
  public static final class Builder {

    private Object payload;
    private String webhookUrl;

    private Builder() {}

    public Builder payload(Object payload) {
      this.payload = payload;
      return this;
    }

    public Builder webhookUrl(String webhookUrl) {
      this.webhookUrl = webhookUrl;
      return this;
    }

    public SubmitRunParams build() {
      return new SubmitRunParams(this);
    }
  }
}
