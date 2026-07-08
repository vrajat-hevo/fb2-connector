package io.hevo.connector;

import io.hevo.catalog.core.namespace.Namespace;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;

/**
 * Enumeration of object types supported by the Connector.
 *
 * <p>Each object type maps to an API endpoint and a database table namespace.
 *
 * <p>Template placeholders:
 *
 * <ul>
 *   <li>{@code Connector} → ConnectorName (PascalCase)
 *   <li>{@code connector} → connector_id (snake_case)
 *   <li>{@code CONNECTOR} → CONNECTOR_ID (UPPER_SNAKE_CASE)
 * </ul>
 */
public enum ConnectorObjectType {

  // Parent objects (have dedicated poll tasks)
  // Add your object types here, e.g.:
  // CUSTOMER("customer"),
  // ORDER("order"),
  // PRODUCT("product"),

  // Example object type - replace with actual objects
  SAMPLE_OBJECT("sample_object");

  // Child objects (fetched as part of parent)
  // Add child types here if needed, e.g.:
  // ORDER_ITEM("order_item"),

  private static final String DEFAULT_SCHEMA = null;

  /** Parent object types that have dedicated poll tasks. */
  public static final Set<ConnectorObjectType> PARENT_TYPES =
      Set.of(
          SAMPLE_OBJECT
          // Add parent types here
          );

  /** Child object types that are fetched as part of a parent poll task. */
  public static final Set<ConnectorObjectType> CHILD_TYPES =
      Set.of(
          // Add child types here, e.g.:
          // ORDER_ITEM
          );

  private final String objectName;

  ConnectorObjectType(String objectName) {
    this.objectName = objectName;
  }

  public String getObjectName() {
    return objectName;
  }

  /**
   * Creates a Namespace for this object type.
   *
   * @return the namespace for this object type
   */
  public Namespace namespace() {
    return new Namespace(objectName, DEFAULT_SCHEMA, null);
  }

  /**
   * Looks up an object type by its name.
   *
   * @param objectName the object name to look up
   * @return the matching object type, or null if not found
   */
  public static ConnectorObjectType fromObjectName(String objectName) {
    return fromObjectNameOptional(objectName).orElse(null);
  }

  /**
   * Looks up an object type by its name.
   *
   * @param objectName the object name to look up
   * @return an Optional containing the matching object type, or empty if not found
   */
  public static Optional<ConnectorObjectType> fromObjectNameOptional(String objectName) {
    return Arrays.stream(values()).filter(type -> type.objectName.equals(objectName)).findFirst();
  }

  /**
   * Checks if this object type is a parent (has a dedicated poll task).
   *
   * @return true if this is a parent object type
   */
  public boolean isParentType() {
    return PARENT_TYPES.contains(this);
  }

  /**
   * Checks if this object type is a child (fetched as part of a parent).
   *
   * @return true if this is a child object type
   */
  public boolean isChildType() {
    return CHILD_TYPES.contains(this);
  }
}
