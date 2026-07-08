package io.hevo.connector;

import io.hevo.catalog.core.namespace.Namespace;
import io.hevo.connector.cdk.factory.PollTaskFactory;
import io.hevo.connector.cdk.saas.SaasConnector;
import io.hevo.connector.cdk.saas.http.SaasHttpRequest;
import io.hevo.connector.cdk.saas.http.interceptor.MultiHeaderInterceptor;
import io.hevo.connector.cdk.saas.http.interceptor.RequestInterceptor;
import io.hevo.connector.cdk.saas.http.interceptor.auth.HeaderAuthInterceptor;
import io.hevo.connector.cdk.saas.http.retry.SaasRetryPolicy;
import io.hevo.connector.exceptions.ConnectorException;
import io.hevo.connector.hooks.PlatformHooks;
import io.hevo.connector.model.ConnectorContext;
import io.hevo.connector.model.ConnectorInitContext;
import io.hevo.connector.model.ExecutionResult;
import io.hevo.connector.model.PollTaskNode;
import io.hevo.connector.processor.ConnectorProcessor;
import io.hevo.datapath.common.config.enums.CategoryType;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main connector class for Connector.
 *
 * <p>This connector fetches data from the Connector API and publishes it to Hevo.
 *
 * <p>Template placeholders:
 *
 * <ul>
 *   <li>{@code Connector} → ConnectorName (PascalCase)
 *   <li>{@code connector} → connector_id (snake_case)
 *   <li>{@code CONNECTOR} → CONNECTOR_ID (UPPER_SNAKE_CASE)
 * </ul>
 */
public class ConnectorConnector extends SaasConnector {

  private static final Logger LOG = LoggerFactory.getLogger(ConnectorConnector.class);

  // Configuration fields - customize based on connector requirements
  private String apiKey;
  private String baseUrl;

  public ConnectorConnector() throws ConnectorException {
    super();
  }

  @Override
  public List<String> getSchemaFiles() {
    return List.of("schema.yml");
  }

  @Override
  public void init(ConnectorInitContext context) {
    // Extract configuration from context
    // Customize these fields based on your connector's source_configuration.yaml
    this.apiKey = context.getString("api_key");
    this.baseUrl = context.getString("base_url");

    LOG.info("Initialized ConnectorConnector with baseUrl: {}", baseUrl);
  }

  @Override
  public ExecutionResult fetchDataFromSource(
      ConnectorContext connectorContext, ConnectorProcessor connectorProcessor) {
    return null;
  }

  @Override
  protected List<RequestInterceptor> getInterceptors() {
    // Configure authentication and headers
    // Customize based on API requirements
    return List.of(
        HeaderAuthInterceptor.of("X-Api-Key", apiKey),
        MultiHeaderInterceptor.of(
            Map.of(
                "Content-Type", "application/json",
                "Accept", "application/json")));
  }

  @Override
  protected SaasRetryPolicy getRetryPolicy() {
    // Configure retry policy for rate limiting
    // Customize based on API rate limits
    return SaasRetryPolicy.forRateLimit(Duration.ofSeconds(60), 3);
  }

  @Override
  public List<PollTaskNode> generateTasks(
      CategoryType categoryType, PlatformHooks platformHooks, Set<Namespace> activeObjects) {

    PollTaskFactory<ConnectorObjectType> factory =
        new ConnectorPollTaskFactory(saasHttpClient, baseUrl, platformHooks, categoryType);

    return activeObjects.stream()
        .map(Namespace::k0)
        .map(ConnectorObjectType::fromObjectNameOptional)
        .flatMap(Optional::stream)
        .filter(factory::hasPollTask)
        .flatMap(
            objectType ->
                factory
                    .createPollTask(objectType)
                    .map(task -> new PollTaskNode(objectType.getObjectName(), task))
                    .stream())
        .toList();
  }

  /**
   * Tests the connection to the API.
   *
   * <p>This method is called during connector setup to verify credentials and connectivity.
   * Customize the endpoint and validation logic based on the API.
   */
  public void testConnection() throws ConnectorException {
    LOG.info("Testing connection to Connector API...");

    try {
      SaasHttpRequest request =
          SaasHttpRequest.builder()
              .get()
              .url(baseUrl + "/health") // Customize endpoint for connection test
              .build();

      saasHttpClient.execute(request).throwForStatus();
      LOG.info("Connection test successful");
    } catch (Exception e) {
      LOG.error("Connection test failed", e);
      throw new ConnectorException("Failed to connect to Connector API: " + e.getMessage(), e);
    }
  }
}
