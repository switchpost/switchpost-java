package run.switchpost.models;

/** Parameters for updating a trigger. All fields are optional. */
public final class UpdateTriggerParams {

  private final String name;
  private final String schedule;
  private final String timezone;
  private final String sourceTaskId;
  private final String onStatus;
  private final Boolean enabled;
  private final Boolean forwardResult;
  private final Object defaultPayload;

  private UpdateTriggerParams(Builder builder) {
    this.name = builder.name;
    this.schedule = builder.schedule;
    this.timezone = builder.timezone;
    this.sourceTaskId = builder.sourceTaskId;
    this.onStatus = builder.onStatus;
    this.enabled = builder.enabled;
    this.forwardResult = builder.forwardResult;
    this.defaultPayload = builder.defaultPayload;
  }

  public String name() {
    return name;
  }

  public String schedule() {
    return schedule;
  }

  public String timezone() {
    return timezone;
  }

  public String sourceTaskId() {
    return sourceTaskId;
  }

  public String onStatus() {
    return onStatus;
  }

  public Boolean enabled() {
    return enabled;
  }

  public Boolean forwardResult() {
    return forwardResult;
  }

  public Object defaultPayload() {
    return defaultPayload;
  }

  /** Create a new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builder for {@link UpdateTriggerParams}. */
  public static final class Builder {

    private String name;
    private String schedule;
    private String timezone;
    private String sourceTaskId;
    private String onStatus;
    private Boolean enabled;
    private Boolean forwardResult;
    private Object defaultPayload;

    private Builder() {}

    public Builder name(String name) {
      this.name = name;
      return this;
    }

    public Builder schedule(String schedule) {
      this.schedule = schedule;
      return this;
    }

    public Builder timezone(String timezone) {
      this.timezone = timezone;
      return this;
    }

    public Builder sourceTaskId(String sourceTaskId) {
      this.sourceTaskId = sourceTaskId;
      return this;
    }

    public Builder onStatus(String onStatus) {
      this.onStatus = onStatus;
      return this;
    }

    public Builder enabled(boolean enabled) {
      this.enabled = enabled;
      return this;
    }

    public Builder forwardResult(boolean forwardResult) {
      this.forwardResult = forwardResult;
      return this;
    }

    public Builder defaultPayload(Object defaultPayload) {
      this.defaultPayload = defaultPayload;
      return this;
    }

    public UpdateTriggerParams build() {
      return new UpdateTriggerParams(this);
    }
  }
}
