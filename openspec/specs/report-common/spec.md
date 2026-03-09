# report-common Specification

## Purpose

Provides shared Handlebars template helper classes that navigate the JUDO PSM metamodel and compute naming conventions, type mappings, and filtering logic used by both the Java and JRXML template modules during code generation.

## Architecture

All helper classes reside in `hu.blackbelt.judo.psm.generator.report.jasper`, extend `StaticMethodValueResolver` from `judo-generator-commons`, and are annotated with `@TemplateHelper`. This makes their static methods callable from `.hbs` templates. `StoredVariableHelper` is additionally annotated with `@ContextAccessor` and uses `ThreadLocal` to provide template parameters to all helpers.

Key class relationships:
- `JavaReportHelper` depends on `StoredVariableHelper` (for `apiPrefix`/`reportPrefix`), `JavaNamespaceHelper` (for naming), and `UUIDType5` (for deterministic UUIDs)
- `ModelHelper` depends on `ObjectTypeHelper` (for type filtering) and `JavaReportHelper` (for package names)
- `ObjectTypeHelper` depends on `AttributeHelper` and `RelationHelper` for attribute/relation classification
- `JavaNamespaceHelper` and `ObjectTypeHelper` use Guava `LoadingCache` for performance

## Requirements

### Requirement: Context binding for template parameters

`StoredVariableHelper` SHALL bind template parameters (`apiPrefix`, `reportPrefix`, `reportFqNameFilter`, `locales`) to a `ThreadLocal` context so they are accessible from any helper method during template execution.

#### Scenario: Binding and retrieving apiPrefix
- **GIVEN** a template parameter map containing `apiPrefix` = `com.example.api`
- **WHEN** `StoredVariableHelper.bindContext(map)` is called
- **THEN** `StoredVariableHelper.getApiPrefixLocal()` returns `com.example.api`

#### Scenario: Locale-based generation flag
- **GIVEN** a template parameter map containing `locales` = `hu,en`
- **WHEN** `StoredVariableHelper.bindContext(map)` is called
- **THEN** `StoredVariableHelper.shouldGenerateLocalizationProperties()` returns `true`

#### Scenario: No locales configured
- **GIVEN** a template parameter map without a `locales` key
- **WHEN** `StoredVariableHelper.bindContext(map)` is called
- **THEN** `StoredVariableHelper.shouldGenerateLocalizationProperties()` returns `false`

### Requirement: Filter TransferObjectTypes for report generation

`ModelHelper.allReportTransferObjectType(Model)` SHALL return only `TransferObjectType` instances that are eligible for report generation, excluding actor types, query customizers, metadata types, access points, get-range input types, and entities.

#### Scenario: Filtering out non-report types
- **GIVEN** a PSM model containing actor types, query customizers, and regular transfer objects
- **WHEN** `ModelHelper.allReportTransferObjectType(model)` is called
- **THEN** the result contains only non-actor, non-customizer, non-metadata transfer object types

#### Scenario: Applying regex filter
- **GIVEN** `reportFqNameFilter` is set to `MyModel::reports::.*`
- **WHEN** `ModelHelper.isMatchWithFilter(transferObject)` is called for a type with FQ name `MyModel::reports::OrderReport`
- **THEN** it returns `true`

#### Scenario: No regex filter configured
- **GIVEN** `reportFqNameFilter` is not set (null or empty)
- **WHEN** `ModelHelper.isMatchWithFilter(transferObject)` is called
- **THEN** it returns `true` for all transfer objects

### Requirement: Java naming conventions

`JavaNamespaceHelper` and `JavaReportHelper` SHALL compute valid Java package names, class names, and fully-qualified names from PSM `NamedElement` instances.

#### Scenario: Package name from namespace hierarchy
- **GIVEN** a `TransferObjectType` at path `Model::services::orders::OrderInfo`
- **WHEN** `JavaReportHelper.namedElementReportPackageName(element)` is called
- **THEN** it returns a package name derived from `reportPrefix` + the namespace hierarchy

#### Scenario: Safe name generation
- **GIVEN** a `NamedElement` whose name is a Java reserved word
- **WHEN** `JavaNamespaceHelper.safeName(name)` is called
- **THEN** it returns a modified name that is a valid Java identifier

### Requirement: Attribute classification

`AttributeHelper` SHALL classify `TransferAttribute` instances by their annotation patterns to determine if they are parametrized, derived, optional, or have default values.

#### Scenario: Identifying optional attributes
- **GIVEN** a `TransferAttribute` with `required` = `false`
- **WHEN** `AttributeHelper.isOptionalAttribute(attribute)` is called
- **THEN** it returns `true`

#### Scenario: Identifying derived attributes
- **GIVEN** a `TransferAttribute` with a derived annotation
- **WHEN** `AttributeHelper.isDerivedAttribute(attribute)` is called
- **THEN** it returns `true`

### Requirement: Relation classification

`RelationHelper` SHALL classify `TransferObjectRelation` instances as collection or single-valued, and as derived or non-derived.

#### Scenario: Collection relation
- **GIVEN** a `TransferObjectRelation` with cardinality upper bound > 1
- **WHEN** `RelationHelper.isCollectionRelation(relation)` is called
- **THEN** it returns `true`

### Requirement: Deterministic UUID generation

`UUIDType5` SHALL generate Type 5 (SHA-1 based) UUIDs from a namespace and name string, producing identical UUIDs for identical inputs across runs.

#### Scenario: Reproducible UUID
- **GIVEN** a namespace UUID and name string `"OrderInfo"`
- **WHEN** `UUIDType5.nameUUIDFromNamespaceAndString(namespace, "OrderInfo")` is called twice
- **THEN** both calls return the same UUID

### Requirement: Primitive type mapping

`JavaReportHelper.primitiveDataTypeDefinition(Primitive)` SHALL map PSM primitive types to their Java type equivalents (e.g., `StringType` → `String`, `NumericType` → `java.math.BigDecimal`).

#### Scenario: String primitive mapping
- **GIVEN** a PSM `StringType` primitive
- **WHEN** `JavaReportHelper.primitiveDataTypeDefinition(primitive)` is called
- **THEN** it returns `"String"`
