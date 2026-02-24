/*
 * Copyright 2026 SwitchPost Authors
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
 */

package run.switchpost.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.core.type.TypeReference;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import java.util.Map;
import run.switchpost.errors.ApiException;
import run.switchpost.internal.JsonMapper;
import run.switchpost.models.TenantSettings;

/** Step definitions for Settings management feature. */
public class SettingsSteps {

  private final ScenarioContext ctx;

  public SettingsSteps(ScenarioContext ctx) {
    this.ctx = ctx;
  }

  // --- When steps ---

  @When("I get the tenant settings")
  public void getTenantSettings() {
    try {
      ctx.settings = ctx.client.settings().get();
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @Then("I save the current settings")
  public void saveCurrentSettings() {
    assertThat(ctx.settings).isNotNull();
    ctx.savedSettings = ctx.settings;
  }

  @When("I update the tenant settings with the following properties:")
  public void updateTenantSettings(DataTable dataTable) {
    Map<String, String> props = dataTable.asMap();

    // Start from current settings to preserve unmodified fields
    TenantSettings current = ctx.settings;
    assertThat(current).isNotNull();

    long defaultMaxAttempts = current.defaultMaxAttempts();
    long defaultInitialDelayMs = current.defaultInitialDelayMs();
    List<String> webhookAllowedDomains = current.webhookAllowedDomains();
    boolean oauthAutoProvisioning = current.oauthAutoProvisioning();
    long apiRateLimitPerMinute = current.apiRateLimitPerMinute();
    long apiRateLimitBurstSize = current.apiRateLimitBurstSize();
    long maxBatchSize = current.maxBatchSize();
    long defaultPriority = current.defaultPriority();
    Long defaultResultTtlSeconds = current.defaultResultTtlSeconds();

    if (props.containsKey("default_max_attempts"))
      defaultMaxAttempts = Long.parseLong(props.get("default_max_attempts"));
    if (props.containsKey("default_initial_delay_ms"))
      defaultInitialDelayMs = Long.parseLong(props.get("default_initial_delay_ms"));
    if (props.containsKey("webhook_allowed_domains")) {
      try {
        webhookAllowedDomains =
            JsonMapper.instance()
                .readValue(
                    props.get("webhook_allowed_domains"), new TypeReference<List<String>>() {});
      } catch (Exception e) {
        throw new RuntimeException("Failed to parse webhook_allowed_domains", e);
      }
    }
    if (props.containsKey("oauth_auto_provisioning"))
      oauthAutoProvisioning = Boolean.parseBoolean(props.get("oauth_auto_provisioning"));
    if (props.containsKey("api_rate_limit_per_minute"))
      apiRateLimitPerMinute = Long.parseLong(props.get("api_rate_limit_per_minute"));
    if (props.containsKey("api_rate_limit_burst_size"))
      apiRateLimitBurstSize = Long.parseLong(props.get("api_rate_limit_burst_size"));
    if (props.containsKey("max_batch_size"))
      maxBatchSize = Long.parseLong(props.get("max_batch_size"));
    if (props.containsKey("default_priority"))
      defaultPriority = Long.parseLong(props.get("default_priority"));
    if (props.containsKey("default_result_ttl_seconds"))
      defaultResultTtlSeconds = Long.parseLong(props.get("default_result_ttl_seconds"));

    TenantSettings updated =
        new TenantSettings(
            defaultMaxAttempts,
            defaultInitialDelayMs,
            webhookAllowedDomains,
            oauthAutoProvisioning,
            apiRateLimitPerMinute,
            apiRateLimitBurstSize,
            maxBatchSize,
            defaultPriority,
            defaultResultTtlSeconds);

    try {
      ctx.settings = ctx.client.settings().update(updated);
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I restore the original tenant settings")
  public void restoreOriginalSettings() {
    assertThat(ctx.savedSettings).isNotNull();
    try {
      ctx.settings = ctx.client.settings().update(ctx.savedSettings);
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I update the tenant settings with the saved settings")
  public void updateWithSavedSettings() {
    assertThat(ctx.savedSettings).isNotNull();
    try {
      ctx.settings = ctx.client.settings().update(ctx.savedSettings);
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  // --- Then steps ---

  @Then("the settings should have a {string} integer")
  public void settingsShouldHaveInteger(String field) {
    assertThat(ctx.settings).isNotNull();
    switch (field) {
      case "default_max_attempts" ->
          assertThat(ctx.settings.defaultMaxAttempts()).isGreaterThanOrEqualTo(0);
      case "default_initial_delay_ms" ->
          assertThat(ctx.settings.defaultInitialDelayMs()).isGreaterThanOrEqualTo(0);
      case "api_rate_limit_per_minute" ->
          assertThat(ctx.settings.apiRateLimitPerMinute()).isGreaterThanOrEqualTo(0);
      case "api_rate_limit_burst_size" ->
          assertThat(ctx.settings.apiRateLimitBurstSize()).isGreaterThanOrEqualTo(0);
      case "max_batch_size" -> assertThat(ctx.settings.maxBatchSize()).isGreaterThanOrEqualTo(0);
      case "default_priority" ->
          assertThat(ctx.settings.defaultPriority()).isGreaterThanOrEqualTo(0);
      default -> throw new IllegalArgumentException("Unknown settings field: " + field);
    }
  }

  @Then("the settings should have an {string} integer")
  public void settingsShouldHaveAnInteger(String field) {
    settingsShouldHaveInteger(field);
  }

  @Then("the settings should have a {string} value")
  public void settingsShouldHaveValue(String field) {
    assertThat(ctx.settings).isNotNull();
    if ("webhook_allowed_domains".equals(field)) {
      assertThat(ctx.settings.webhookAllowedDomains()).isNotNull();
    }
  }

  @Then("the settings should have an {string} boolean")
  public void settingsShouldHaveBoolean(String field) {
    assertThat(ctx.settings).isNotNull();
    // oauth_auto_provisioning is always present as a boolean
  }

  @Then("the settings default_max_attempts should be {long}")
  public void settingsDefaultMaxAttemptsShouldBe(long expected) {
    assertThat(ctx.settings).isNotNull();
    assertThat(ctx.settings.defaultMaxAttempts()).isEqualTo(expected);
  }

  @Then("the settings default_initial_delay_ms should be {long}")
  public void settingsDefaultInitialDelayMsShouldBe(long expected) {
    assertThat(ctx.settings).isNotNull();
    assertThat(ctx.settings.defaultInitialDelayMs()).isEqualTo(expected);
  }

  @Then("the settings api_rate_limit_per_minute should be {long}")
  public void settingsApiRateLimitPerMinuteShouldBe(long expected) {
    assertThat(ctx.settings).isNotNull();
    assertThat(ctx.settings.apiRateLimitPerMinute()).isEqualTo(expected);
  }

  @Then("the settings api_rate_limit_burst_size should be {long}")
  public void settingsApiRateLimitBurstSizeShouldBe(long expected) {
    assertThat(ctx.settings).isNotNull();
    assertThat(ctx.settings.apiRateLimitBurstSize()).isEqualTo(expected);
  }

  @Then("the settings max_batch_size should be {long}")
  public void settingsMaxBatchSizeShouldBe(long expected) {
    assertThat(ctx.settings).isNotNull();
    assertThat(ctx.settings.maxBatchSize()).isEqualTo(expected);
  }

  @Then("the settings default_priority should be {long}")
  public void settingsDefaultPriorityShouldBe(long expected) {
    assertThat(ctx.settings).isNotNull();
    assertThat(ctx.settings.defaultPriority()).isEqualTo(expected);
  }

  @Then("the settings oauth_auto_provisioning should be false")
  public void settingsOauthAutoProvisioningShouldBeFalse() {
    assertThat(ctx.settings).isNotNull();
    assertThat(ctx.settings.oauthAutoProvisioning()).isFalse();
  }

  @Then("the settings webhook_allowed_domains should contain {string}")
  public void settingsWebhookAllowedDomainsShouldContain(String domain) {
    assertThat(ctx.settings).isNotNull();
    assertThat(ctx.settings.webhookAllowedDomains()).contains(domain);
  }

  @Then("the settings default_result_ttl_seconds should be {long}")
  public void settingsDefaultResultTtlSecondsShouldBe(long expected) {
    assertThat(ctx.settings).isNotNull();
    assertThat(ctx.settings.defaultResultTtlSeconds()).isEqualTo(expected);
  }

  @Then("the settings should match the saved settings")
  public void settingsShouldMatchSaved() {
    assertThat(ctx.settings).isNotNull();
    assertThat(ctx.savedSettings).isNotNull();
    assertThat(ctx.settings.defaultMaxAttempts()).isEqualTo(ctx.savedSettings.defaultMaxAttempts());
    assertThat(ctx.settings.defaultInitialDelayMs())
        .isEqualTo(ctx.savedSettings.defaultInitialDelayMs());
    assertThat(ctx.settings.oauthAutoProvisioning())
        .isEqualTo(ctx.savedSettings.oauthAutoProvisioning());
    assertThat(ctx.settings.apiRateLimitPerMinute())
        .isEqualTo(ctx.savedSettings.apiRateLimitPerMinute());
    assertThat(ctx.settings.apiRateLimitBurstSize())
        .isEqualTo(ctx.savedSettings.apiRateLimitBurstSize());
    assertThat(ctx.settings.maxBatchSize()).isEqualTo(ctx.savedSettings.maxBatchSize());
    assertThat(ctx.settings.defaultPriority()).isEqualTo(ctx.savedSettings.defaultPriority());
  }
}
