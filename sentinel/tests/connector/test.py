class TestConnector:
    """
    Test Connector source.
    """

    def test_connector_lifecycle(self, fixture_integration: Integration) -> None:
        """
        Tests complete connector lifecycle.
        - Historical.
        - Adds data.
        - runs incremental.
        - verifies data.
        """
