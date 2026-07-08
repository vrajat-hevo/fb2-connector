package io.hevo.connector.utils;

import io.hevo.connector.cdk.saas.SaasConnector;
import io.hevo.connector.cdk.saas.http.SaasHttpClient;
import io.hevo.connector.model.ObjectSchema;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

/**
 * Utility class for common test operations across all connector tests. Provides reusable helper
 * methods for test data processing and output formatting.
 */
public final class ConnectorTestUtils {

  // Private constructor to prevent instantiation
  private ConnectorTestUtils() {
    throw new UnsupportedOperationException("Utility class cannot be instantiated");
  }

  /**
   * Extracts SaasHttpClient from a SaasConnector using reflection.
   *
   * <p>This is a test-only utility to avoid exposing internal state in production API. The
   * saasHttpClient field is protected in SaasConnector, and we use reflection to access it for
   * integration testing purposes.
   *
   * @param connector The SaasConnector instance to extract the HTTP client from
   * @return The SaasHttpClient instance
   * @throws RuntimeException if reflection fails (field not found or access denied)
   */
  public static SaasHttpClient extractHttpClient(SaasConnector connector) {
    try {
      Field field = SaasConnector.class.getDeclaredField("saasHttpClient");
      field.setAccessible(true);
      return (SaasHttpClient) field.get(connector);
    } catch (NoSuchFieldException e) {
      throw new RuntimeException(
          "Failed to find saasHttpClient field in SaasConnector. "
              + "The field name may have changed in the framework.",
          e);
    } catch (IllegalAccessException e) {
      throw new RuntimeException("Failed to access saasHttpClient field via reflection", e);
    }
  }

  /**
   * Prints records from Map format (used by PollTasks) in JSON format for manual verification.
   *
   * @param records List of Map records captured from PollTask
   * @param schema ObjectSchema containing field definitions
   */
  public static void printRecordsAsJson(List<Map<String, Object>> records, ObjectSchema schema) {
    String objectName = schema.objectDetail().tableName().toUpperCase();
    System.out.println("\n=== " + objectName + " RETURNED (JSON FORMAT) ===");

    for (int i = 0; i < records.size(); i++) {
      Map<String, Object> record = records.get(i);
      System.out.println("Record " + (i + 1) + ":");
      System.out.println("{");

      int fieldIndex = 0;
      int totalFields = record.size();
      for (Map.Entry<String, Object> entry : record.entrySet()) {
        String fieldName = entry.getKey();
        Object value = entry.getValue();
        String valueStr;

        if (value == null) {
          valueStr = "null";
        } else if (value instanceof String) {
          valueStr = "\"" + value + "\"";
        } else if (value instanceof Boolean || value instanceof Number) {
          valueStr = String.valueOf(value);
        } else {
          valueStr = "\"" + value.toString() + "\"";
        }

        System.out.print("  \"" + fieldName + "\": " + valueStr);
        if (fieldIndex < totalFields - 1) {
          System.out.println(",");
        } else {
          System.out.println();
        }
        fieldIndex++;
      }
      System.out.println("}");
      if (i < records.size() - 1) {
        System.out.println(",");
      }
      System.out.println();
    }
  }
}
