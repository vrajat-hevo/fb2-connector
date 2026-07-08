# Expected Data Files

Place expected data CSV files here for data validation tests.

## Naming Convention

Files must be named: `expectedData_{table_name}.csv`

Examples:
- `expectedData_employee.csv`
- `expectedData_account_user.csv`
- `expectedData_time_off_request.csv`

## File Format

- **No header row** - just data rows
- **Quote all values** - use double quotes around each field
- **Match schema field order** - columns must match the position in your schema

## Example

For a table with fields: id (position 0), name (position 1), email (position 2)

```csv
"1","John Doe","john@example.com"
"2","Jane Smith","jane@example.com"
```

## Notes

- Enable data assertions by setting `disable_data_assertions: false` in connector-acceptance-tests.yaml
- These files are optional - tests will pass without them if assertions are disabled
