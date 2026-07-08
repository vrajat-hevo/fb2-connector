package io.hevo.connector;

import io.hevo.connector.cdk.factory.PollTaskFactory;
import io.hevo.connector.cdk.saas.http.SaasHttpClient;
import io.hevo.connector.hooks.PlatformHooks;
import io.hevo.datapath.common.config.enums.CategoryType;
import java.util.Optional;

/**
 * Factory for creating poll tasks based on object type.
 *
 * <p>This factory creates the appropriate {@link PollTask} implementation for each {@link
 * ConnectorObjectType}. Parent object types get dedicated poll tasks, while child object types
 * return empty (they are fetched as part of their parent).
 *
 * <p>Template placeholders:
 *
 * <ul>
 *   <li>{@code Connector} → ConnectorName (PascalCase)
 *   <li>{@code connector} → connector_id (snake_case)
 *   <li>{@code CONNECTOR} → CONNECTOR_ID (UPPER_SNAKE_CASE)
 * </ul>
 */
public class ConnectorPollTaskFactory implements PollTaskFactory<ConnectorObjectType> {

  private final SaasHttpClient httpClient;
  private final String baseUrl;
  private final PlatformHooks platformHooks;
  private final CategoryType categoryType;

  /**
   * Creates a new factory instance.
   *
   * @param httpClient the HTTP client for making API requests
   * @param baseUrl the base URL of the API
   * @param platformHooks the platform hooks for publishing records
   * @param categoryType the sync category type
   */
  public ConnectorPollTaskFactory(
      SaasHttpClient httpClient,
      String baseUrl,
      PlatformHooks platformHooks,
      CategoryType categoryType) {
    this.httpClient = httpClient;
    this.baseUrl = baseUrl;
    this.platformHooks = platformHooks;
    this.categoryType = categoryType;
  }

  @Override
  public Optional<? extends PollTask> createPollTask(ConnectorObjectType objectType) {
    return Optional.ofNullable(
        switch (objectType) {
            // Add poll task mappings here, e.g.:
            // case CUSTOMER -> new CustomerPollTask(httpClient, baseUrl, platformHooks,
            // categoryType);
            // case ORDER -> new OrderPollTask(httpClient, baseUrl, platformHooks, categoryType);
            // case PRODUCT -> new ProductPollTask(httpClient, baseUrl, platformHooks,
            // categoryType);

            // Example - replace with actual implementations
          case SAMPLE_OBJECT -> null; // TODO: Create SampleObjectPollTask

            // Child objects return null - they are fetched by their parent poll task
            // case ORDER_ITEM -> null;
        });
  }

  @Override
  public boolean hasPollTask(ConnectorObjectType objectType) {
    return ConnectorObjectType.PARENT_TYPES.contains(objectType);
  }
}
