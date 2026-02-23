package run.switchpost.models;

/** Parameters for creating a webhook. */
public final class CreateWebhookParams {

  private final String url;
  private final String secret;

  private CreateWebhookParams(Builder builder) {
    if (builder.url == null || builder.url.isBlank()) {
      throw new IllegalArgumentException("url is required");
    }
    this.url = builder.url;
    this.secret = builder.secret;
  }

  /** HTTPS endpoint URL for webhook delivery. */
  public String url() {
    return url;
  }

  /** Optional HMAC secret for webhook payload signing. */
  public String secret() {
    return secret;
  }

  /** Create a new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builder for {@link CreateWebhookParams}. */
  public static final class Builder {

    private String url;
    private String secret;

    private Builder() {}

    public Builder url(String url) {
      this.url = url;
      return this;
    }

    public Builder secret(String secret) {
      this.secret = secret;
      return this;
    }

    public CreateWebhookParams build() {
      return new CreateWebhookParams(this);
    }
  }
}
